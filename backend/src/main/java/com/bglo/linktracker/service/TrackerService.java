package com.bglo.linktracker.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.UsersRepo;
import com.bglo.linktracker.repository.ClicksRepo;

import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.entity.Click;

@Service
public class TrackerService {

    private final RestClient restClient;

    private final UsersRepo usersRepo;
    private final SlugsRepo slugsRepo;
    private final ClicksRepo clicksRepo;

    public TrackerService(
        RestClient restClient,
        UsersRepo usersRepo,
        SlugsRepo slugsRepo,
        ClicksRepo clicksRepo
    ) {
        this.restClient = restClient;
        this.usersRepo = usersRepo;
        this.slugsRepo = slugsRepo;
        this.clicksRepo = clicksRepo;
    }

    // ASCII values offset: 0 -> 48 (0), 1 -> 65 (A), 2 -> 97 (a)
    private final int[] OFFSETS = {48, 65, 97};

    @Value("${app.slug-length}")
    private int slugLength;

    // Returns random slug of numbers and letters
    private String generateSlug(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int ox = random.nextInt(OFFSETS.length);
        StringBuilder sb = new StringBuilder(length);

        // add offset to initial offset to get the ASCII values for numbers or letters
        for (int i = 0; i < length; i++) {
            sb.append((char) (OFFSETS[ox] + random.nextInt(ox == 0 ? 10 : 26)));
        }

        return sb.toString();
    }

    @Transactional
    public Slug registerSlug(String url, String username) {
        String slugString = generateSlug(slugLength);
        Long userId = usersRepo.findByUsername(username).get().getId();
        Slug slug = new Slug(slugString, url, userId);
        return slugsRepo.save(slug);
    }

    @Transactional
    public String getUrlFromSlug(String slugString, String clickerIp) {
        Slug slug = slugsRepo.findBySlug(slugString).get();
        Click click = new Click(slug.getId(), clickerIp);
        // TODO: Create an async method to handle click logging
        clicksRepo.save(click);
        return slug.getUrl();
    }

    @Transactional
    public void deleteSlug(String slug) {
        slugsRepo.delete(slugsRepo.findBySlug(slug).get());
    }

    @Transactional
    public Slug updateSlug(String oldSlug, String newSlug) {
        Slug slug = slugsRepo.findBySlug(oldSlug).get();
        slug.setSlug(newSlug);
        return slugsRepo.save(slug);
    }
}
