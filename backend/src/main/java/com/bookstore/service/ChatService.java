package com.bookstore.service;

import com.bookstore.openai.OpenAIClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ChatService {
    @Autowired private OpenAIClient openAI;

    public String chat(String message) {
        List<Map<String,String>> msgs = new ArrayList<>();
        msgs.add(Map.of("role","system","content","You are BookBuddy, a friendly assistant helping users find books, recommend and summarize."));
        msgs.add(Map.of("role","user","content", message));
        return openAI.chatCompletionPlainText(msgs, "gpt-3.5-turbo", 300);
    }
}
