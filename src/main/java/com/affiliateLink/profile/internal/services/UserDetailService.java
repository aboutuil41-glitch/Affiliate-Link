package com.affiliateLink.profile.internal.services;

import com.affiliateLink.profile.internal.Enum.Role;
import com.affiliateLink.profile.internal.entities.Advertiser;
import com.affiliateLink.profile.internal.entities.Profile;
import com.affiliateLink.profile.internal.repositories.ProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserDetailService implements UserDetailsService {

    private final ProfileRepository profileRepository;
    private final String adminEmail;
    private final String adminHash;

    public UserDetailService(ProfileRepository profileRepository,
                             PasswordEncoder passwordEncoder,
                             @Value("${app.admin.email}") String adminEmail,
                             @Value("${app.admin.password}") String adminPassword) {
        this.profileRepository = profileRepository;
        this.adminEmail = adminEmail;
        this.adminHash = adminPassword.isBlank() ? null : passwordEncoder.encode(adminPassword);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        if (adminHash != null && email.equalsIgnoreCase(adminEmail)) {
            return User.withUsername(adminEmail)
                    .password(adminHash)
                    .roles(Role.ADMIN.name())
                    .build();
        }

        Profile p = profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Not found"));

        Role role = (p instanceof Advertiser) ? Role.ADVERTISER : Role.PUBLISHER;

        return User.withUsername(p.getEmail())
                .password(p.getPassword())
                .roles(role.name())
                .disabled(p.getStatus() != Profile.Status.ACTIVE)
                .build();
    }
}