package com.bglo.linktracker.entity;

import lombok.Data;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Data
@Entity
@Table(name = "slugs")
public class Slug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private String slug;
    private String url;
    private int created_by;

    @Column(name = "created_at", updatable = false, insertable = false)
    private Instant created_at;

    public Slug(String slugString, String url, int userId) {
        this.slug = slugString;
        this.url = url;
        this.created_by = userId;
    }
}
