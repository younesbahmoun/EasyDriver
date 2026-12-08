package org.example.easydriver.security;

import lombok.RequiredArgsConstructor;

import org.example.easydriver.entity.User;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.repository.UserRepository;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
