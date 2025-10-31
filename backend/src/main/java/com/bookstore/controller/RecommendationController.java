package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@CrossOrigin(origins="*")
public class RecommendationController {
    @Autowired private RecommendationService rec;
    @GetMapping("/book/{id}")
    public List<Book> recForBook(@PathVariable Long id) {
        return rec.recommendByBookId(id, 6);
    }
}
