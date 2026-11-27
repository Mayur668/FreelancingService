/*
package com.example.order.security;

import com.example.order.client.UserClient;
import com.example.order.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    //private final UserRepository userRepository;
    private final UserClient userClient;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        //UserEntity user = userRepository.findByUsername(username)
          //      .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        UserResponse user=userClient.findByUsername(username);
        //.orElseThrow(()-> new UsernameNotFoundException("User not found"));

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }
}*/
