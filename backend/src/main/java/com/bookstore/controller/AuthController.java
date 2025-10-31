package com.bookstore.controller;

import com.bookstore.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins="*")
public class AuthController {
    @Autowired private AuthService auth;

    @PostMapping("/signup")
    public Map signup(@RequestBody Map body) {
        String name = (String)body.get("name");
        String email = (String)body.get("email");
        String pass = (String)body.get("password");
        String token = auth.signup(name, email, pass);
        if (token == null) return Map.of("ok", false, "error", "email exists");
        return Map.of("ok", true, "token", token);
    }

    @PostMapping("/login")
    public Map login(@RequestBody Map body) {
        String email = (String)body.get("email");
        String pass = (String)body.get("password");
        String token = auth.login(email, pass);
        if (token == null) return Map.of("ok", false, "error", "invalid");
        return Map.of("ok", true, "token", token);
    }
}
