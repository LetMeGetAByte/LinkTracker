package com.bglo.linktracker.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tracker")
public class TrackerController {

    @PostMapping("/track")
    public String track() {
        return "REQ: POST URL, RESP: Tracking slug";
    }

    @DeleteMapping("/delete/{slug}")
    public String delete() {
        return "REQ: DELETE slug, RESP: status";
    }
}
