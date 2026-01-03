package com.bookstore.service;

import com.bookstore.entity.Profile;
import com.bookstore.entity.UserRole;
import com.bookstore.entity.enums.AppRole;
import com.bookstore.repository.ProfileRepository;
import com.bookstore.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Authentication service
 * Note: This is a simplified implementation. In production, you should:
 * 1. Integrate with Supabase Auth for user management
 * 2. Or implement a proper User entity with password storage
 * 3. Handle user creation in auth.users table (Supabase handles this via triggers)
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    private final ProfileRepository profileRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public Profile register(String email, String password, String fullName) {
        // Check if user already exists
        if (profileRepository.findByEmail(email).isPresent()) {
            throw new IllegalStateException("User with this email already exists");
        }

        // Note: In Supabase, user creation happens in auth.users table via signup
        // The trigger handle_new_user() creates the profile automatically
        // For this Java implementation, you would need to:
        // 1. Create user in auth.users table with encrypted password
        // 2. Let the trigger create the profile, or create it manually
        
        // This is a placeholder - actual implementation depends on your auth setup
        Profile profile = new Profile();
        profile.setId(UUID.randomUUID()); // Should come from auth.users.id
        profile.setEmail(email);
        profile.setFullName(fullName);
        
        Profile savedProfile = profileRepository.save(profile);

        // Assign default USER role
        UserRole userRole = new UserRole();
        userRole.setUserId(savedProfile.getId());
        userRole.setRole(AppRole.USER);
        userRoleRepository.save(userRole);

        return savedProfile;
    }

    public Optional<Profile> findByEmail(String email) {
        return profileRepository.findByEmail(email);
    }

    public Optional<Profile> findById(UUID id) {
        return profileRepository.findById(id);
    }
}

