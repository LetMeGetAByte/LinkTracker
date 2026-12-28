package com.bglo.linktracker.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tracker")
public class TrackerController {

    @PostMapping("/track")
    public String track() {
        return "REQ: POST URL (body), RESP: Tracking slug";
    }
    
    @DeleteMapping("/delete/{slug}")
    public String delete(@PathVariable String slug) {
        return String.format("REQ: DELETE slug: %s, RESP: status", slug);
    }

    @GetMapping("/{slug}")
    public String getUrlFromSlug(@PathVariable String slug) {
        return String.format("REQ: GET slug: %s, RESP: URL", slug);
    }
}
