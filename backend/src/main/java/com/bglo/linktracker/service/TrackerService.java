package com.bglo.linktracker.service;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.ClicksRepo;
import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.entity.Click;
import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor
public class TrackerService {
    //create slugs and record who made it
    //get a link from a slug and record all data about whos clicking and sending, delete slugs, update a slug itself to make it a new value

    private final SlugsRepo mySlugRepo;
    private final ClicksRepo myClickRepo;

    private static final String WHITELIST =
            "abcdefghijklmnopqrstuvwxyz"
                    + "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                    + "0123456789";

    private String generateSlug(int n) {
        return ThreadLocalRandom.current()
                .ints(n, 0, WHITELIST.length())
                .mapToObj(i -> String.valueOf(WHITELIST.charAt(i)))
                .collect(Collectors.joining());
    }

    public Slug registerSlug(int creatorId, String url) {
        String mySlug = generateSlug(6);
        Slug myRealSlug = new Slug(0, mySlug, url, creatorId, Instant.now());
        return mySlugRepo.save(myRealSlug);
    }

    public String slugToLink(int slugId, int clickerId, String clickerIp) {
        Slug mySlug = mySlugRepo.getById(slugId);
        Click myClick = new Click(0, slugId, clickerIp, Instant.now());
        myClickRepo.save(myClick);
        return mySlug.getUrl();
    }

    public void deleteSlug(int slugId) {
        mySlugRepo.delete(mySlugRepo.getById(slugId));
    }

    public Slug updateSlug(int slugId) {
        String newSlug = generateSlug(6);
        Slug mySlug = mySlugRepo.getById(slugId);
        mySlug.setSlug(newSlug);
        return mySlug;
    }
}
