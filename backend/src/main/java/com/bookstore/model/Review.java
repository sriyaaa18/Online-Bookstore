package com.bookstore.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="reviews")
public class Review {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long bookId;
    private String title;
    @Column(length=10000)
    private String content;
    private Instant createdAt = Instant.now();
    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long u){userId=u;}
    public Long getBookId(){return bookId;} public void setBookId(Long b){bookId=b;}
    public String getTitle(){return title;} public void setTitle(String t){title=t;}
    public String getContent(){return content;} public void setContent(String c){content=c;}
}
