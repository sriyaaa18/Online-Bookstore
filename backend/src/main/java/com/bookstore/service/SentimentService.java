package com.bookstore.service;

import com.bookstore.model.Review;
import com.bookstore.openai.OpenAIClient;
import com.bookstore.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class SentimentService {
    @Autowired private ReviewRepository reviews;
    @Autowired private OpenAIClient openAI;

    public Map summarizeReviews(Long bookId) {
        List<Review> list = reviews.findByBookId(bookId);
        if(list.isEmpty()) return Map.of("summary","No reviews","sentiment","neutral","count",0);
        StringBuilder sb = new StringBuilder();
        for(Review r: list) {
            sb.append((r.getTitle()!=null? r.getTitle()+". ":"") + (r.getContent()!=null? r.getContent():"") + "\n---\n");
        }
        List<Map<String,String>> messages = new ArrayList<>();
        messages.add(Map.of("role","system","content","You are an assistant. Summarize reviews in 2 sentences and give overall sentiment: positive/neutral/negative. Provide pros and cons arrays in JSON."));
        messages.add(Map.of("role","user","content", "Reviews:\n" + sb.toString() + "\nReturn plain JSON with keys: summary, sentiment, pros, cons."));

        String raw = openAI.chatCompletionPlainText(messages,"gpt-3.5-turbo",300);
        return Map.of("raw", raw, "count", list.size());
    }
}
