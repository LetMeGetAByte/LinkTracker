package com.bglo.linktracker.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bglo.linktracker.entity.User;
import com.bglo.linktracker.repository.UserRepository;

// Implementing UserDetailsService is how we tell Spring Security to find users
// in OUR table. It calls loadUserByUsername() during login.
@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public void register(String rawUsername, String password){
        String username = normalize(rawUsername);

        // Accented letters and emoji take several bytes, so 72 characters can
		// still be more than BCrypt's 72 bytes
        if(password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password is too long");
        }

        if(users.existsByUsername(username)) {
            throw new UsernameTakenException();
        }

        try {
            // encode() adds a random salt and hashes. We only save the result.
            users.save(new User(username, passwordEncoder.encode(password)));
        } catch (DataIntegrityViolationException e) {
            // Two people registered this username at the same instant and the
			// database's unique constraint caught the second one
            throw new UsernameTakenException();
        }
    }

    // We only look the user up. Spring Security compares the password to the hash.
    @Override
    public UserDetails loadUserByUsername(String rawUsername) {
        User user = users.findByUsername(normalize(rawUsername)).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Spring has its own User class, so we write its full name here
        return (org.springframework.security.core.userdetails.User.withUsername(user.getUsername()).password(user.getPassword()).roles("USER")).build();
    }

    // Treat Bob and bob as the same account (names are stored in lowercase)
    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
    public static class UsernameTakenException extends RuntimeException {
    
        
    }
}
