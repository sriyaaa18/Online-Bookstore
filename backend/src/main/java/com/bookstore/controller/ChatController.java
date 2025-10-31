package com.bookstore.controller;

import com.bookstore.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins="*")
public class ChatController {
    @Autowired private ChatService cs;

    @PostMapping
    public Map chat(@RequestBody Map body) {
        String message = (String)body.getOrDefault("message","");
        String resp = cs.chat(message);
        return Map.of("reply", resp);
    }
}
