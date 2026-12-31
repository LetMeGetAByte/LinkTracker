package com.bglo.linktracker.service;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.bglo.exception.SlugNotFound;
import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Slug;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class RootController {

    private final TrackerService trackerService;

    @GetMapping("/{slugString}")
    public ResponseEntity<Void> redirect(
        @PathVariable String slugString,
        HttpServletRequest httpServletRequest
    ) throws SlugNotFound {
        Slug slug = trackerService.getSlug(
            slugString,
            RawClickContext.from(httpServletRequest),
            true
        );
        return ResponseEntity
            .status(HttpStatus.SEE_OTHER)
            .header(HttpHeaders.CACHE_CONTROL, "no-store")
            .location(URI.create(slug.getUrl()))
            .build();
    }
}
