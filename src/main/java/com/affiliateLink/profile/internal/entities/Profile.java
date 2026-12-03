package com.affiliateLink.profile.internal.entities;

import com.affiliateLink.common.exception.BusinessRuleException;
import com.affiliateLink.profile.internal.Enum.Role;
import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
@Table(name = "profiles")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String email;

    @Column(nullable = false)
    String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    Status status;

    @Column(nullable = false)
    LocalDate createdAt;

    public enum Status{
        PENDING,
        ACTIVE,
        SUSPENDED;

    public boolean checkStatus(Status target){
        return switch (this){
            case PENDING, SUSPENDED -> target == ACTIVE;
            case ACTIVE -> target == SUSPENDED;
        };
    }
    }

    public void changeStatus(Status newStatus) {
        if (!status.checkStatus(newStatus)) {
            throw new BusinessRuleException(
                    "Cannot change status from " + status + " to " + newStatus);
        }
        this.status = newStatus;
    }

    protected Profile() {}

    public Profile(String email, String password) {
        this.email = email;
        this.password = password;
        this.status = Status.PENDING;
        this.createdAt = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }
}
