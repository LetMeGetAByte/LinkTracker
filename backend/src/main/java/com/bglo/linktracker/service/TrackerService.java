package com.bglo.linktracker.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.UsersRepo;

import lombok.RequiredArgsConstructor;

import com.bglo.linktracker.repository.ClicksRepo;

import com.bglo.linktracker.entity.Slug;
import com.bglo.exception.SlugNotFound;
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

    // ASCII offsets for different types: 0 -> 48 (0), 1 -> 65 (A), 2 -> 97 (a)
    private final int[] TYPE_OFFSETS = {48, 65, 97};

    @Value("${app.slug-length}")
    private int slugLength;

    @Transactional
    public Slug registerSlug(String url, String username) {
        String slugString = generateSlugString(slugLength);

        // Recurse if slug already exists
        // Extremely unlikely but prevents collisions
        if (slugsRepo.existsBySlug(slugString)) {
            return registerSlug(url, username);
        }

        Long userId = usersRepo.findByUsername(username).get().getId();
        Slug slug = new Slug(slugString, url, userId);

        return slugsRepo.save(slug);
    }

    @Transactional
    public Slug getSlug(
        String slugString,
        RawClickContext rawClickContext,
        boolean recordClick
    ) throws SlugNotFound {
        Slug slug = slugsRepo.findBySlug(slugString).orElseThrow(SlugNotFound::new);

        if (recordClick) {
            Click click = new Click(slug.getId());
    
            geoLocationService.populate(click, rawClickContext);
            requestTelemetryService.populate(click, rawClickContext);
            // TODO: Impl js telemetry extraction
    
            clicksRepo.save(click);
        }
        
        return slug;
    }

    @Transactional
    @PreAuthorize("#slug.getCreatedBy().equals(#username)")
    public void deleteSlug(Slug slug, String username) {
        slugsRepo.delete(slug);
    }

    @Transactional
    public Slug updateSlug(String oldSlug, String newSlug, String username) {
        Slug slug = slugsRepo.findBySlugAndCreatedBy(
            oldSlug,
            usersRepo.findByUsername(username).get().getId()
        ).get();

        slug.setSlug(newSlug);
        return slugsRepo.save(slug);
    }

    // Returns string of random numbers and letters
    private String generateSlugString(int length) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder sb = new StringBuilder(length);

        // add offset to initial offset to get the ASCII values for numbers or letters
        for (int i = 0; i < length; i++) {
            int type_offset = random.nextInt(TYPE_OFFSETS.length);
            int char_offset = random.nextInt(type_offset == 0 ? 10 : 26);
            sb.append((char) (TYPE_OFFSETS[type_offset] + char_offset));
        }

        return sb.toString();
    }
}
