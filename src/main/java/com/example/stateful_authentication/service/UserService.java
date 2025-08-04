package com.example.stateful_authentication.service;

import com.example.stateful_authentication.entities.UserDto;
import com.example.stateful_authentication.entities.UserEntity;
import com.example.stateful_authentication.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements UserDetailsService
{
    
    private UserRepository userRepository;
    
    private PasswordEncoder passwordEncoder;
    
    private AuthenticationConfiguration configuration;

    private SecurityContextRepository repository;
    
    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationConfiguration configuration, SecurityContextRepository repository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.configuration = configuration;
        this.repository = repository;
    }
    
    public UserEntity saveUser(UserDto userDto) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(userDto.getUsername());
        userEntity.setPassword(passwordEncoder.encode(userDto.getPassword()));
        userEntity.setRole("ADMIN");
        userEntity.setEnabled(false);
        return userRepository.save(userEntity);
    }

    @Override
    public UserDetails loadUserByUsername(String username)
    {
        Optional<UserEntity> optionalUser = userRepository.findByUsername(username);
        if(optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        
        UserEntity user = optionalUser.get();
        UserDetails userDetail = User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(false)
                .build();
        return userDetail;
    }

    public void loginUser(UserDto userDto, HttpServletRequest request, HttpServletResponse response)
    {
        Optional<UserEntity> optionalUser = userRepository.findByUsername(userDto.getUsername());
        if(optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username: " + userDto.getUsername());
        }
        
        UserEntity user = optionalUser.get();

        try {
            // 1. Create authentication token from credentials
            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(user.getUsername(), userDto.getPassword());
            
            // 2. Authenticate the user
            Authentication auth = configuration.getAuthenticationManager().authenticate(token);

            // 3. On success, build a new SecurityContext and set the Authentication
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            
            // 3. Set the SecurityContext in the SecurityContextHolder
            SecurityContextHolder.setContext(context);
            
            // 5. Save the SecurityContext in the repository
            repository.saveContext(context, request, response);
            
        } catch(Exception e) {
            // 6. On failure, throw an exception
            throw new RuntimeException("Authentication failed for user: " + userDto.getUsername(), e);
        }
    }

    public void logoutUser(HttpServletRequest request, HttpServletResponse response)
    {
        // Clear the SecurityContextHolder
        SecurityContextHolder.clearContext();
        
        // Invalidate the session
        HttpSession session = request.getSession(false);
        if(session != null) {
            session.invalidate();
        }
    }

}
