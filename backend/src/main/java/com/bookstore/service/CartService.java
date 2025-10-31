package com.bookstore.service;

import com.bookstore.model.CartItem;
import com.bookstore.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CartService {
    @Autowired private CartRepository cartRepo;

    public List<CartItem> getCart(Long userId){ return cartRepo.findByUserId(userId); }
    public CartItem addToCart(CartItem item){ return cartRepo.save(item); }
    public void remove(Long id){ cartRepo.deleteById(id); }
    public void clearUserCart(Long userId){ cartRepo.findByUserId(userId).forEach(i -> cartRepo.delete(i)); }
}
