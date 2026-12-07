package com.affiliateLink.profile.internal.services;

import com.affiliateLink.common.exception.ForbiddenException;
import com.affiliateLink.common.exception.UnauthorizedException;
import com.affiliateLink.profile.internal.dto.LoginRequest;
import com.affiliateLink.profile.internal.dto.LoginResponse;
import com.affiliateLink.profile.internal.entities.Profile;
import com.affiliateLink.profile.internal.entities.RefreshToken;
import com.affiliateLink.profile.internal.repositories.ProfileRepository;
import com.affiliateLink.profile.internal.repositories.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserDetailService userDetailService;
    private final PasswordEncoder passwordEncoder;
    private final ProfileRepository profileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final long refreshExpirationDays;

    public AuthService(UserDetailService userDetailService,
                       PasswordEncoder passwordEncoder,
                       ProfileRepository profileRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       JwtService jwtService,
                       @Value("${app.jwt.refresh-expiration-days}") long refreshExpirationDays) {
        this.userDetailService = userDetailService;
        this.passwordEncoder = passwordEncoder;
        this.profileRepository = profileRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.refreshExpirationDays = refreshExpirationDays;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim();

        // 1. Check the email and the password
        UserDetails user = checkCredentials(email, request.password());

        // 2. Check the account is active
        if (!user.isEnabled()) {
            log.warn("Login refused: account not active");
            throw new ForbiddenException("Account is not active");
        }

        // 3. Create the two tokens
        String role = getRole(user);
        String subject = getSubject(role, email);

        String accessToken = jwtService.createAccessToken(subject, role);
        String refreshToken = createRefreshToken(subject, role, UUID.randomUUID().toString());

        log.info("Login successful for subject {}", subject);
        return new LoginResponse(accessToken, refreshToken, "Bearer",
                jwtService.getAccessExpirationSeconds());
    }

    private UserDetails checkCredentials(String email, String password) {
        UserDetails user;
        try {
            user = userDetailService.loadUserByUsername(email);
        } catch (UsernameNotFoundException e) {
            throw invalidCredentials();
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw invalidCredentials();
        }
        return user;
    }

    // Same error for a wrong email and a wrong password
    private UnauthorizedException invalidCredentials() {
        log.warn("Login failed: invalid credentials");
        return new UnauthorizedException("Invalid email or password");
    }

    private String getRole(UserDetails user) {
        String authority = user.getAuthorities().iterator().next().getAuthority();
        return authority.replace("ROLE_", "");
    }

    // The token holds the account id, never the email
    private String getSubject(String role, String email) {
        if (role.equals("ADMIN")) {
            return "admin";
        }
        Profile profile = profileRepository.findByEmail(email).orElseThrow();
        return String.valueOf(profile.getId());
    }

    // The family id groups the tokens of one session
    String createRefreshToken(String subject, String role, String familyId) {
        String rawToken = UUID.randomUUID().toString();

        RefreshToken token = new RefreshToken();
        token.setTokenHash(hash(rawToken));
        token.setFamilyId(familyId);
        token.setSubject(subject);
        token.setRole(role);
        token.setCreatedAt(LocalDateTime.now());
        token.setExpiresAt(LocalDateTime.now().plusDays(refreshExpirationDays));
        refreshTokenRepository.save(token);

        return rawToken;
    }

    static String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional
    public void logout(String rawToken) {
        // Unknown or already revoked token: we do nothing and answer the same way
        refreshTokenRepository.findByTokenHash(hash(rawToken)).ifPresent(token -> {
            refreshTokenRepository.revokeFamily(token.getFamilyId(), LocalDateTime.now());
            log.info("Logout for subject {}", token.getSubject());
        });
    }

    private boolean isAccountActive(String subject) {
        if (subject.equals("admin")) {
            return true;
        }
        return profileRepository.findById(Long.valueOf(subject))
                .map(p -> p.getStatus() == Profile.Status.ACTIVE)
                .orElse(false);
    }

    private UnauthorizedException invalidRefreshToken() {
        log.warn("Refresh refused: invalid refresh token");
        return new UnauthorizedException("Invalid refresh token");
    }
}