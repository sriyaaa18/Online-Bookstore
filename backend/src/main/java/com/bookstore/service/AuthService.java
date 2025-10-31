package com.bookstore.service;

import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import com.bookstore.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
    @Autowired private UserRepository userRepo;
    @Autowired private JwtUtil jwt;

    public String signup(String name, String email, String password) {
        if (userRepo.findByEmail(email).isPresent()) return null;
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPasswordHash(password);
        userRepo.save(u);
        return jwt.generateToken(email);
    }

    public String login(String email, String password) {
        Optional<User> ou = userRepo.findByEmail(email);
        if (ou.isEmpty()) return null;
        User u = ou.get();
        if (!u.getPasswordHash().equals(password)) return null;
        return jwt.generateToken(email);
    }

    public User getByEmail(String email) {
        return userRepo.findByEmail(email).orElse(null);
    }
}
