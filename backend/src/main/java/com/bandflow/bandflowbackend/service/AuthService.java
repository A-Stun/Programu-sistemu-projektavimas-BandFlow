package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.RegisterRequest;
import com.bandflow.bandflowbackend.model.User;
import com.bandflow.bandflowbackend.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username).orElse(null);
        if(user == null){
            return null;
        }
        if(!passwordEncoder.matches(password, user.getPassword())){
            return null;
        }
        return user;
    }

    @Transactional
    public void register(RegisterRequest request) {
        String username = request.getUsername().trim();

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long");
        }

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setName(request.getName().trim());
        user.setLocation(request.getLocation().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFavouriteGenres(new ArrayList<>());

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Registration conflicts with existing data");
        }
    }
}
