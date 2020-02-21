package com.library.security;

import com.library.entity.User;
import com.library.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Custom UserDetailsService implementation for Spring Security.
 * 
 * Loads user details from the database and converts them to
 * Spring Security UserDetails format.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service("customUserDetailsService")
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with username or email: " + usernameOrEmail));

        return UserPrincipal.create(user);
    }

    /**
     * Loads user by ID for JWT authentication.
     * 
     * @param id the user ID
     * @return UserDetails for the user
     * @throws UsernameNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) throws UsernameNotFoundException {
        User user = userRepository.findByIdWithRoles(id)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with id: " + id));

        return UserPrincipal.create(user);
    }

    /**
     * UserPrincipal wrapper for Spring Security.
     */
    public static class UserPrincipal implements UserDetails {

        private static final long serialVersionUID = 1L;

        private final Long id;
        private final String username;
        private final String email;
        private final String password;
        private final boolean enabled;
        private final boolean accountNonLocked;
        private final boolean accountNonExpired;
        private final boolean credentialsNonExpired;
        private final Collection<? extends GrantedAuthority> authorities;

        public UserPrincipal(Long id, String username, String email, String password,
                            boolean enabled, boolean accountNonLocked, boolean accountNonExpired,
                            boolean credentialsNonExpired, Collection<? extends GrantedAuthority> authorities) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.password = password;
            this.enabled = enabled;
            this.accountNonLocked = accountNonLocked;
            this.accountNonExpired = accountNonExpired;
            this.credentialsNonExpired = credentialsNonExpired;
            this.authorities = authorities;
        }

        /**
         * Creates a UserPrincipal from a User entity.
         */
        public static UserPrincipal create(User user) {
            Set<GrantedAuthority> authorities = new HashSet<>();
            
            // Add role-based authorities
            if (user.getRoles() != null) {
                user.getRoles().forEach(role -> {
                    authorities.add(new SimpleGrantedAuthority(role.getName()));
                    
                    // Add permission-based authorities
                    if (role.getPermissions() != null) {
                        role.getPermissions().forEach(permission -> 
                            authorities.add(new SimpleGrantedAuthority(permission.getName()))
                        );
                    }
                });
            }

            boolean accountNonLocked = !user.isAccountLocked();
            boolean accountNonExpired = user.isMembershipValid();
            boolean enabled = user.isAccountActive();

            return new UserPrincipal(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getPassword(),
                    enabled,
                    accountNonLocked,
                    accountNonExpired,
                    true, // credentialsNonExpired
                    authorities
            );
        }

        public Long getId() {
            return id;
        }

        public String getEmail() {
            return email;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return authorities;
        }

        @Override
        public String getPassword() {
            return password;
        }

        @Override
        public String getUsername() {
            return username;
        }

        @Override
        public boolean isAccountNonExpired() {
            return accountNonExpired;
        }

        @Override
        public boolean isAccountNonLocked() {
            return accountNonLocked;
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return credentialsNonExpired;
        }

        @Override
        public boolean isEnabled() {
            return enabled;
        }

        /**
         * Checks if the user has a specific role.
         */
        public boolean hasRole(String roleName) {
            return authorities.stream()
                    .anyMatch(auth -> auth.getAuthority().equals(roleName));
        }

        /**
         * Checks if the user has a specific permission.
         */
        public boolean hasPermission(String permission) {
            return authorities.stream()
                    .anyMatch(auth -> auth.getAuthority().equals(permission));
        }

        /**
         * Gets all role names.
         */
        public Set<String> getRoleNames() {
            return authorities.stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(auth -> auth.startsWith("ROLE_"))
                    .collect(Collectors.toSet());
        }
    }
}
