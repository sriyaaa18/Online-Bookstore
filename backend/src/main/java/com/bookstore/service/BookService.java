package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
@Service
public class BookService {
    @Autowired private BookRepository repo;
    public List<Book> list(int limit) {
        return repo.findAll().stream().limit(limit).toList();
    }
    public Optional<Book> get(Long id){ return repo.findById(id); }
    public List<Book> search(String q){ return repo.findByTitleContainingIgnoreCase(q); }
}
