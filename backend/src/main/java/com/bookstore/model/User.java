package com.bookstore.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true)
    private String email;
    private String name;
    private String passwordHash; // store bcrypt (we'll keep plain for demo; in prod use bcrypt)
    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getEmail(){return email;} public void setEmail(String e){email=e;}
    public String getName(){return name;} public void setName(String n){name=n;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String p){passwordHash=p;}
}
