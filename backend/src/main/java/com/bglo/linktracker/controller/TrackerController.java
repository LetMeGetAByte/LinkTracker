package com.bglo.linktracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bglo.linktracker.dto.request.TrackRequest;
import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.service.TrackerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tracker")
@RequiredArgsConstructor
public class TrackerController {

    private final TrackerService trackerService;

    @PostMapping("/track")
    @ResponseStatus(HttpStatus.CREATED)
    public String track(@RequestBody TrackRequest body, Authentication authentication) {
        return trackerService.registerSlug(
            body.url(), authentication.getName()
        ).getSlug();
    }
    
    @DeleteMapping("/delete/{slugString}")
    @ResponseStatus(HttpStatus.OK)
    public void delete(@PathVariable String slugString, Authentication authentication) {
        Slug slug = trackerService.getSlug(slugString, null, false);
        trackerService.deleteSlug(slug, authentication.getName());
    }
}
