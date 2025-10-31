package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
@Service
public class RecommendationService {
    @Autowired private BookRepository repo;

    public List<Book> recommendByBookId(Long bookId, int limit) {
        Optional<Book> ob = repo.findById(bookId);
        if(ob.isEmpty()) return repo.findAll().stream().limit(limit).toList();
        Book b = ob.get();
        String cat = b.getCategory();
        List<Book> sameCat = (cat!=null) ? repo.findByCategoryIgnoreCase(cat) : List.of();
        List<Book> out = new ArrayList<>();
        for(Book x: sameCat) if(!x.getId().equals(bookId)) out.add(x);
        if(out.size() >= limit) return out.subList(0, Math.min(limit,out.size()));
        // fallback: title contains words
        String[] words = (b.getTitle() != null ? b.getTitle().split("\\s+") : new String[0]);
        for(String w: words) {
            for(Book x: repo.findByTitleContainingIgnoreCase(w)) {
                if(!x.getId().equals(bookId) && !out.contains(x)) out.add(x);
                if(out.size() >= limit) break;
            }
            if(out.size() >= limit) break;
        }
        // fill with recent
        if(out.size() < limit) {
            for(Book x: repo.findAll()) {
                if(!x.getId().equals(bookId) && !out.contains(x)) out.add(x);
                if(out.size() >= limit) break;
            }
        }
        return out;
    }
}
