package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {
    @Autowired private BookService bookService;

    @GetMapping
    public List<Book> getBooks(@RequestParam(defaultValue = "20") int limit){
        return bookService.list(limit);
    }

    @GetMapping("/{id}")
    public Object getBook(@PathVariable Long id) {
        return bookService.get(id).orElse(Map.of("error", "not found"));
    }

    @GetMapping("/search")
    public List<Book> search(@RequestParam String q) {
        return bookService.search(q);
    }
}
