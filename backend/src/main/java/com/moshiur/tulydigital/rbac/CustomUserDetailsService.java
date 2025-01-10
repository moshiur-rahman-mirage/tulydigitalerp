package com.moshiur.tulydigital.rbac;

import com.moshiur.tulydigital.model.Xusers;
import com.moshiur.tulydigital.repository.XusersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final XusersRepository repository;
    private final UserRoleRepository userRoleRepository;

    @Autowired
    public CustomUserDetailsService(XusersRepository repository, UserRoleRepository userRoleRepository) {
        this.repository = repository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String zemail) throws UsernameNotFoundException {
        // Fetch the user
        Xusers user = repository.findByZemail(zemail);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + zemail);
        }

        // Fetch user roles and permissions
        List<UserRole> userRoles = userRoleRepository.findByZemail(zemail);

        // Map roles and permissions to GrantedAuthority
        Set<GrantedAuthority> authorities = userRoles.stream()
                .flatMap(userRole -> {
                    Set<GrantedAuthority> roleAuthorities = new HashSet<>();
                    if (userRole.isAdd()) {
                        roleAuthorities.add(new SimpleGrantedAuthority("ADD_" + userRole.getRole()));
                    }
                    if (userRole.isUpdate()) {
                        roleAuthorities.add(new SimpleGrantedAuthority("UPDATE_" + userRole.getRole()));
                    }
                    if (userRole.isDelete()) {
                        roleAuthorities.add(new SimpleGrantedAuthority("DELETE_" + userRole.getRole()));
                    }
                    if (userRole.isGet()) {
                        roleAuthorities.add(new SimpleGrantedAuthority("GET_" + userRole.getRole()));
                    }
                    return roleAuthorities.stream();
                })
                .collect(Collectors.toSet());


        userRoles.forEach(userRole -> authorities.add(new SimpleGrantedAuthority("ROLE_" + userRole.getRole())));

        // Log the authorities for debugging
        authorities.forEach(authority -> System.out.println("Authority: " + authority.getAuthority()));

        // Return UserDetails object
        return new org.springframework.security.core.userdetails.User(
                user.getZemail(),
                user.getXpassword(),
                authorities
        );
    }
}