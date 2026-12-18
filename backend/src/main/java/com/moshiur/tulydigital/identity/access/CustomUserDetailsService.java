package com.moshiur.tulydigital.identity.access;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.identity.domain.User;
import com.moshiur.tulydigital.identity.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepository repository; // Repository to fetch user details

    @Autowired
    public CustomUserDetailsService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String zemail) throws UsernameNotFoundException {
        // Step 1: Fetch the user from the database using the email (zemail)
        User user = repository.findByZemailAndZactive(zemail,"1");
        if (user == null) {
            // If the user is not found, throw an exception
            throw new UsernameNotFoundException("User not found with email: " + zemail);
        }

        // Step 2: Fetch the roles associated with the user


        // Step 3: Map roles and permissions to GrantedAuthority objects
        // GrantedAuthority represents an authority granted to an Authentication object
        Set<GrantedAuthority> authorities = new HashSet<>();

        // Add each role as a GrantedAuthority

        // Step 4: Log the authorities for debugging purposes
        log.debug("Loaded authorities for {}: {}", zemail, authorities);

        // Step 5: Create and return a UserDetails object
        // UserDetails is an interface that represents the core user information
        return new org.springframework.security.core.userdetails.User(
                user.getZemail(), // Username (email in this case)
                user.getXpassword(), // Password
                authorities // Granted authorities (roles)
        );
    }
}