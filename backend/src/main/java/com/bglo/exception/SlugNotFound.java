package com.bglo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class SlugNotFound extends RuntimeException {

    public SlugNotFound() {
        super("Slug not found.");
    }
}
