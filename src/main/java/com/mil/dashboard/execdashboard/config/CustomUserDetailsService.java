package com.mil.dashboard.execdashboard.config;

import com.mil.dashboard.execdashboard.entity.AppUser;
import com.mil.dashboard.execdashboard.repository.UserRepository;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.User;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new User(
                user.getUsername(),
                user.getPassword(),
                List.of(mapRoleToAuthority(user.getRole()))
        );
    }

    /**
     * Maps a stored role string to a Spring Security {@link GrantedAuthority}.
     * <ul>
     *   <li>If the value already starts with {@code ROLE_}, it is used as-is (supports DB storing {@code ROLE_ADMIN}).</li>
     *   <li>Otherwise {@code ROLE_} is prefixed (supports DB storing {@code ADMIN}, {@code CDF}, etc.).</li>
     *   <li>Blank/null falls back to {@code ROLE_STAFF_OFFICER} so legacy rows remain usable.</li>
     * </ul>
     * This avoids double-prefix bugs such as {@code ROLE_ROLE_ADMIN}.
     */
    static GrantedAuthority mapRoleToAuthority(String storedRole) {
        if (storedRole == null || storedRole.isBlank()) {
            return new SimpleGrantedAuthority("ROLE_STAFF_OFFICER");
        }
        String r = storedRole.trim();
        if (r.startsWith("ROLE_")) {
            return new SimpleGrantedAuthority(r);
        }
        return new SimpleGrantedAuthority("ROLE_" + r);
    }
}
