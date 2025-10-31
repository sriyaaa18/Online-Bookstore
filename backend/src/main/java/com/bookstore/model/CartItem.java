package com.bookstore.model;

import jakarta.persistence.*;

@Entity
@Table(name="cart_items")
public class CartItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long bookId;
    private Integer quantity;
    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long u){userId=u;}
    public Long getBookId(){return bookId;} public void setBookId(Long b){bookId=b;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer q){quantity=q;}
}
