package com.bglo.linktracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.bglo.exception.SlugNotFound;
import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Click;
import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.entity.User;
import com.bglo.linktracker.repository.ClicksRepo;
import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.UsersRepo;

@SpringBootTest
class TrackerServiceIntegrationTests {

    @Autowired TrackerService trackerService;
    @Autowired UsersRepo usersRepo;
    @Autowired SlugsRepo slugsRepo;
    @Autowired ClicksRepo clicksRepo;

    @MockitoBean GeoLocationService geoLocationService;

    @BeforeEach
    void cleanDatabase() {
        clicksRepo.deleteAll();
        slugsRepo.deleteAll();
        usersRepo.deleteAll();
    }

    @Test
    void registerUpdateResolveAndDeleteSlugPersistsEnrichedClicks() {
        User user = usersRepo.saveAndFlush(new User("tracker_user", "$2a$10$hashvalue"));

        Slug created = trackerService.registerSlug("https://example.com/docs", user.getUsername());
        assertThat(created.getId()).isPositive();
        assertThat(created.getSlug()).matches("^[0-9A-Za-z]{8}$");
        assertThat(created.getCreatedBy()).isEqualTo(user.getId());
        assertThat(slugsRepo.findBySlug(created.getSlug())).isPresent();

        Slug renamed = trackerService.updateSlug(created.getSlug(), "custom99", user.getUsername());
        assertThat(renamed.getId()).isEqualTo(created.getId());
        assertThat(slugsRepo.findBySlug("custom99")).isPresent();
        assertThat(slugsRepo.findBySlug(created.getSlug())).isEmpty();

        // Lookup without recording a click
        Slug lookedUp = trackerService.getSlug("custom99", null, false);
        assertThat(lookedUp.getUrl()).isEqualTo("https://example.com/docs");
        assertThat(clicksRepo.findBySlugIdOrderByClickedAtDesc(renamed.getId())).isEmpty();

        when(geoLocationService.populate(any(Click.class), any(RawClickContext.class))).thenAnswer(inv -> {
            Click click = inv.getArgument(0);
            return click
                .setCountry("United States")
                .setRegion("NY")
                .setCity("New York")
                .setZip("10001")
                .setIpTimezone("America/New_York")
                .setIsp("Example ISP")
                .setOrg("Example Org")
                .setMobile(false)
                .setProxy(false)
                .setHosting(false);
        });

        String ua = "Mozilla/5.0 (X11; Ubuntu; Linux x86_64; rv:133.0) Gecko/20100101 Firefox/133.0";
        RawClickContext ctx = new RawClickContext(
            "203.0.113.42",
            ua,
            "https://news.ycombinator.com/item?id=123",
            "en-US,en;q=0.9",
            Map.of("User-Agent", ua)
        );

        Slug resolved = trackerService.getSlug("custom99", ctx, true);
        assertThat(resolved.getUrl()).isEqualTo("https://example.com/docs");

        List<Click> clicks = clicksRepo.findBySlugIdOrderByClickedAtDesc(renamed.getId());
        assertThat(clicks).hasSize(1);

        Click savedClick = clicks.getFirst();
        assertThat(savedClick.getSlugId()).isEqualTo(renamed.getId());
        assertThat(savedClick.getIp()).isEqualTo("203.0.113.42");
        assertThat(savedClick.getCountry()).isEqualTo("United States");
        assertThat(savedClick.getCity()).isEqualTo("New York");
        assertThat(savedClick.getBrowser()).isEqualTo("Firefox");
        assertThat(savedClick.getOs()).isEqualTo("Ubuntu");
        assertThat(savedClick.getDeviceClass()).isEqualTo("Desktop");
        assertThat(savedClick.getRefererDomain()).isEqualTo("news.ycombinator.com");
        assertThat(savedClick.getLang()).isEqualTo("en-US");
        assertThat(savedClick.isBot()).isFalse();
        assertThat(savedClick.getVisitorHash()).hasSize(32);
        assertThat(savedClick.getClickedAt()).isNotNull();

        trackerService.deleteSlug(resolved, user.getUsername());
        assertThat(slugsRepo.findBySlug("custom99")).isEmpty();
        assertThatThrownBy(() -> trackerService.getSlug("custom99", null, false))
            .isInstanceOf(SlugNotFound.class);
    }
}
