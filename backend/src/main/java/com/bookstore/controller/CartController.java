package com.bookstore.controller;

import com.bookstore.model.CartItem;
import com.bookstore.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins="*")
public class CartController {
    @Autowired private CartService cartService;

    @GetMapping("/{userId}")
    public List<CartItem> getCart(@PathVariable Long userId) {
        return cartService.getCart(userId);
    }

    @PostMapping("/add")
    public CartItem add(@RequestBody CartItem item) {
        return cartService.addToCart(item);
    }

    @DeleteMapping("/{id}")
    public void remove(@PathVariable Long id) { cartService.remove(id); }
}
