package com.bglo.linktracker.entity;

import java.time.Instant;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Entity
@Table(
    name = "slugs",
    indexes = @Index(name = "idx_slugs_created_by", columnList = "created_by")
)
@Accessors(chain = true)
@NoArgsConstructor
@RequiredArgsConstructor
public class Slug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    @NotBlank
    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @NonNull
    @NotBlank
    @Column(name = "url", nullable = false)
    private String url;

    @NonNull
    @NotNull
    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Generated
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private Instant createdAt;
}
