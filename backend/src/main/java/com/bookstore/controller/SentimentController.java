package com.bookstore.controller;

import com.bookstore.service.SentimentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins="*")
public class SentimentController {
    @Autowired private SentimentService ss;

    @GetMapping("/summarize/{bookId}")
    public Map summarize(@PathVariable Long bookId) {
        return ss.summarizeReviews(bookId);
    }
}
