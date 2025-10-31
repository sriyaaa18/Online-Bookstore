package com.bookstore.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="orders")
public class OrderEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Double amount;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String status; // CREATED, PAID, FAILED
    private Instant createdAt = Instant.now();
    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long u){userId=u;}
    public Double getAmount(){return amount;} public void setAmount(Double a){amount=a;}
    public String getRazorpayOrderId(){return razorpayOrderId;} public void setRazorpayOrderId(String r){razorpayOrderId=r;}
    public String getRazorpayPaymentId(){return razorpayPaymentId;} public void setRazorpayPaymentId(String p){razorpayPaymentId=p;}
    public String getStatus(){return status;} public void setStatus(String s){status=s;}
}
