package com.bookstore.security;

import com.bookstore.entity.Profile;
import com.bookstore.entity.UserRole;
import com.bookstore.repository.ProfileRepository;
import com.bookstore.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Custom UserDetailsService that loads users from the profiles table
 * Note: In production, you should integrate with Supabase Auth or implement
 * proper password storage in the database
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final ProfileRepository profileRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Profile profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        List<UserRole> userRoles = userRoleRepository.findByUserId(profile.getId());
        List<String> roles = userRoles.stream()
                .map(ur -> ur.getRole().name().toLowerCase())
                .collect(Collectors.toList());

        // If no roles assigned, default to USER
        if (roles.isEmpty()) {
            roles.add("user");
        }

        // Note: Password should be loaded from auth.users table or a separate User entity
        // For now, this is a placeholder - you'll need to implement proper password retrieval
        return UserPrincipal.create(profile, roles);
    }
}

