package com.bglo.linktracker.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.UsersRepo;

import lombok.RequiredArgsConstructor;

import com.bglo.linktracker.repository.ClicksRepo;

import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Click;

@Service
@RequiredArgsConstructor
public class TrackerService {

    private final UsersRepo usersRepo;
    private final SlugsRepo slugsRepo;
    private final ClicksRepo clicksRepo;

    private final GeoLocationService geoLocationService;
    private final RequestTelemetryService requestTelemetryService;

    // ASCII values offset: 0 -> 48 (0), 1 -> 65 (A), 2 -> 97 (a)
    private final int[] OFFSETS = {48, 65, 97};

    @Value("${app.slug-length}")
    private int slugLength;

    @Transactional
    public Slug registerSlug(String url, String username) {
        String slugString = generateSlugString(slugLength);
        Long userId = usersRepo.findByUsername(username).get().getId();
        Slug slug = new Slug(slugString, url, userId);
        return slugsRepo.save(slug);
    }

    @Transactional
    public String getUrlFromSlug(String slugString, RawClickContext rawClickContext) {
        Slug slug = slugsRepo.findBySlug(slugString).get();
        Click click = new Click(slug.getId());
        geoLocationService.populate(click, rawClickContext);
        requestTelemetryService.populate(click, rawClickContext);
        // TODO: Impl js telemetry extraction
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

    // Returns string of random numbers and letters
    private String generateSlugString(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int ox = random.nextInt(OFFSETS.length);
        StringBuilder sb = new StringBuilder(length);

        // add offset to initial offset to get the ASCII values for numbers or letters
        for (int i = 0; i < length; i++) {
            sb.append((char) (OFFSETS[ox] + random.nextInt(ox == 0 ? 10 : 26)));
        }

        return sb.toString();
    }
}
