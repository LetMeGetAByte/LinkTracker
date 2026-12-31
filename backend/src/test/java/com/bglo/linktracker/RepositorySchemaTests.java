package com.bglo.linktracker;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.bglo.linktracker.entity.Click;
import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.entity.Telemetry;
import com.bglo.linktracker.entity.User;
import com.bglo.linktracker.repository.ClicksRepo;
import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.TelemetryRepo;
import com.bglo.linktracker.repository.UsersRepo;

import jakarta.persistence.EntityManager;

@DataJpaTest
class RepositorySchemaTests {

    @Autowired UsersRepo usersRepo;
    @Autowired SlugsRepo slugsRepo;
    @Autowired ClicksRepo clicksRepo;
    @Autowired TelemetryRepo telemetryRepo;
    @Autowired EntityManager entityManager;

    @Test
    void usersMapsPasswordHashColumnAndQueries() {
        User saved = usersRepo.saveAndFlush(new User(0, "alice", "$2a$10$hashvalue"));

        assertThat(saved.getId()).isPositive();
        assertThat(usersRepo.existsByUsername("alice")).isTrue();
        assertThat(usersRepo.findByUsername("alice")).isPresent()
            .get()
            .extracting(User::getPassword)
            .isEqualTo("$2a$10$hashvalue");

        // Verify the underlying column name matches ddl.sql (password_hash)
        String rawHash = (String) entityManager
            .createNativeQuery("select password_hash from users where id = :id")
            .setParameter("id", saved.getId())
            .getSingleResult();
        assertThat(rawHash).isEqualTo("$2a$10$hashvalue");
    }

    @Test
    void slugsMapsColumnsDefaultsAndQueries() {
        User user = usersRepo.saveAndFlush(new User(0, "bob", "$2a$10$hashvalue"));
        Slug slug = slugsRepo.saveAndFlush(new Slug("abc12345", "https://example.com", user.getId()));

        assertThat(slug.getId()).isNotNull().isPositive();
        assertThat(slug.getCreatedBy()).isEqualTo(user.getId());
        assertThat(slug.getCreatedAt()).isNotNull();

        assertThat(slugsRepo.existsBySlug("abc12345")).isTrue();
        assertThat(slugsRepo.findBySlug("abc12345")).isPresent();
        assertThat(slugsRepo.findByCreatedBy(user.getId())).hasSize(1);
        assertThat(slugsRepo.findByCreatedByOrderByCreatedAtDesc(user.getId())).hasSize(1);

        Object[] row = (Object[]) entityManager
            .createNativeQuery("select slug, url, created_by, created_at from slugs where id = :id")
            .setParameter("id", slug.getId())
            .getSingleResult();
        assertThat(row[0]).isEqualTo("abc12345");
        assertThat(row[1]).isEqualTo("https://example.com");
        assertThat(((Number) row[2]).longValue()).isEqualTo(user.getId());
        assertThat(row[3]).isNotNull();
    }

    @Test
    void clicksMapsAllColumnsAndAnalyticsQueries() {
        User user = usersRepo.saveAndFlush(new User(0, "carol", "$2a$10$hashvalue"));
        Slug slug = slugsRepo.saveAndFlush(new Slug("xyz98765", "https://example.org", user.getId()));

        byte[] visitorHash = "visitor-hmac-bytes".getBytes(StandardCharsets.UTF_8);

        Click humanClick = Click.builder()
            .slugId(slug.getId())
            .ip("203.0.113.10")
            .country("US")
            .region("NY")
            .city("New York")
            .zip("10001")
            .ipTimezone("America/New_York")
            .isp("Example ISP")
            .org("Example Org")
            .userAgent("Mozilla/5.0")
            .browser("Firefox")
            .os("Linux")
            .browserVersion("133.0")
            .osVersion("6.12")
            .referrerDomain("news.ycombinator.com")
            .referrerUrl("https://news.ycombinator.com/item?id=1")
            .lang("en-US")
            .deviceClass("desktop")
            .isBot(false)
            .visitorHash(visitorHash)
            .build();

        Click botClick = new Click(slug.getId(), "198.51.100.42");
        botClick.setBot(true);

        Click savedHuman = clicksRepo.saveAndFlush(humanClick);
        Click savedBot = clicksRepo.saveAndFlush(botClick);
        entityManager.clear();

        Click reloaded = clicksRepo.findById(savedHuman.getId()).orElseThrow();
        assertThat(reloaded.getSlugId()).isEqualTo(slug.getId());
        assertThat(reloaded.getIp()).isEqualTo("203.0.113.10");
        assertThat(reloaded.getCountry()).isEqualTo("US");
        assertThat(reloaded.getRegion()).isEqualTo("NY");
        assertThat(reloaded.getCity()).isEqualTo("New York");
        assertThat(reloaded.getZip()).isEqualTo("10001");
        assertThat(reloaded.getIpTimezone()).isEqualTo("America/New_York");
        assertThat(reloaded.getIsp()).isEqualTo("Example ISP");
        assertThat(reloaded.getOrg()).isEqualTo("Example Org");
        assertThat(reloaded.getUserAgent()).isEqualTo("Mozilla/5.0");
        assertThat(reloaded.getBrowser()).isEqualTo("Firefox");
        assertThat(reloaded.getOs()).isEqualTo("Linux");
        assertThat(reloaded.getBrowserVersion()).isEqualTo("133.0");
        assertThat(reloaded.getOsVersion()).isEqualTo("6.12");
        assertThat(reloaded.getReferrerDomain()).isEqualTo("news.ycombinator.com");
        assertThat(reloaded.getReferrerUrl()).isEqualTo("https://news.ycombinator.com/item?id=1");
        assertThat(reloaded.getLang()).isEqualTo("en-US");
        assertThat(reloaded.getDeviceClass()).isEqualTo("desktop");
        assertThat(reloaded.isBot()).isFalse();
        assertThat(reloaded.getVisitorHash()).isEqualTo(visitorHash);
        assertThat(reloaded.getClickedAt()).isNotNull();

        assertThat(clicksRepo.findBySlugIdOrderByClickedAtDesc(slug.getId())).hasSize(2);
        assertThat(clicksRepo.findBySlugIdAndClickedAtBetweenOrderByClickedAtDesc(
            slug.getId(),
            Instant.now().minusSeconds(60),
            Instant.now().plusSeconds(60)
        )).hasSize(2);
        assertThat(clicksRepo.countBySlugId(slug.getId())).isEqualTo(2);
        assertThat(clicksRepo.countBySlugIdAndClickedAtBetween(
            slug.getId(),
            Instant.now().minusSeconds(60),
            Instant.now().plusSeconds(60)
        )).isEqualTo(2);
        assertThat(clicksRepo.countBySlugIdAndIsBotFalse(slug.getId())).isEqualTo(1);
        assertThat(savedBot.getClickedAt()).isNotNull();
    }

    @Test
    void telemetryMapsJsonbByteaSmallintAndQueries() {
        User user = usersRepo.saveAndFlush(new User(0, "dave", "$2a$10$hashvalue"));
        Slug slug = slugsRepo.saveAndFlush(new Slug("tel12345", "https://example.net", user.getId()));
        Click click = clicksRepo.saveAndFlush(new Click(slug.getId(), "203.0.113.99"));

        byte[] fingerprint = "fp-sha256-bytes".getBytes(StandardCharsets.UTF_8);
        Telemetry telemetry = Telemetry.builder()
            .clickId(click.getId())
            .jsTimezone("America/New_York")
            .utcOffset((short) -300)
            .screenWidth((short) 1920)
            .screenHeight((short) 1080)
            .webdriverFlag(false)
            .hardwareHints(Map.of("cores", 8, "memoryGb", 16, "platform", "Linux"))
            .fingerprintHash(fingerprint)
            .build();

        telemetryRepo.saveAndFlush(telemetry);
        entityManager.clear();

        Telemetry reloaded = telemetryRepo.findById(click.getId()).orElseThrow();
        assertThat(reloaded.getClickId()).isEqualTo(click.getId());
        assertThat(reloaded.getJsTimezone()).isEqualTo("America/New_York");
        assertThat(reloaded.getUtcOffset()).isEqualTo((short) -300);
        assertThat(reloaded.getScreenWidth()).isEqualTo((short) 1920);
        assertThat(reloaded.getScreenHeight()).isEqualTo((short) 1080);
        assertThat(reloaded.getWebdriverFlag()).isFalse();
        assertThat(reloaded.getHardwareHints())
            .containsEntry("cores", 8)
            .containsEntry("memoryGb", 16)
            .containsEntry("platform", "Linux");
        assertThat(reloaded.getFingerprintHash()).isEqualTo(fingerprint);

        assertThat(telemetryRepo.findByFingerprintHash(fingerprint))
            .extracting(Telemetry::getClickId)
            .containsExactly(click.getId());
        assertThat(telemetryRepo.findByClickIdIn(List.of(click.getId())))
            .hasSize(1);
    }
}
