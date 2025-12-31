package com.example.aichatbot.Service;

import com.example.aichatbot.Component.JwtUtil;
import com.example.aichatbot.DTO.AuthResponse;
import com.example.aichatbot.DTO.LoginRequest;
import com.example.aichatbot.DTO.RegisterRequest;
import com.example.aichatbot.Entity.User;
import com.example.aichatbot.Repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.beans.Encoder;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil= jwtUtil;
    }

    public void register(RegisterRequest request ){
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
              throw new RuntimeException("Email Already exists");
        }
        if(userRepository.findByUsername(request.getUsername()).isPresent()){
            throw new RuntimeException("User Already exists");
        }

        User user=new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));


        userRepository.save(user);

    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        return new AuthResponse(token);
    }


}




