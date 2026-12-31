package com.bglo.linktracker.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "clicks")
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int slug_id;
    private String ip;

    @Column(name = "timestamp", updatable = false, insertable = false)
    private Instant timestamp;

    public Click(int slugId, String ip) {
        this.slug_id = slugId;
        this.ip = ip;
    }
}
