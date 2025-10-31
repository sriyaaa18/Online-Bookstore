package com.bookstore.model;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String author;
    private String bookformat;
    @Column(length = 100000)
    private String description;
    private String category;
    @Column(length = 2048)
    private String imageUrl;
    private String isbn;
    private String isbn13;
    private Integer pages;
    private Double averageRating;
    private Integer reviewsCount;
    private Integer totalRatings;

    // getters and setters...
    // (generate with your IDE)
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String t){title=t;}
    public String getAuthor(){return author;} public void setAuthor(String a){author=a;}
    public String getImageUrl(){return imageUrl;} public void setImageUrl(String i){imageUrl=i;}
    public String getCategory(){return category;} public void setCategory(String c){category=c;}
    public String getDescription(){return description;} public void setDescription(String d){description=d;}
    public Double getAverageRating(){return averageRating;} public void setAverageRating(Double r){averageRating=r;}
    public Integer getTotalRatings(){return totalRatings;} public void setTotalRatings(Integer t){totalRatings=t;}
    // add other getters/setters as needed
}
