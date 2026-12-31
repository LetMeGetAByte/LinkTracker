package com.bglo.linktracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.bglo.exception.SlugNotFound;
import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Click;
import com.bglo.linktracker.entity.Slug;
import com.bglo.linktracker.entity.User;
import com.bglo.linktracker.repository.ClicksRepo;
import com.bglo.linktracker.repository.SlugsRepo;
import com.bglo.linktracker.repository.UsersRepo;

@ExtendWith(MockitoExtension.class)
class TrackerServiceTests {

    @Mock UsersRepo usersRepo;
    @Mock SlugsRepo slugsRepo;
    @Mock ClicksRepo clicksRepo;
    @Mock GeoLocationService geoLocationService;
    @Mock RequestTelemetryService requestTelemetryService;

    private TrackerService trackerService;

    @BeforeEach
    void setUp() {
        trackerService = new TrackerService(
            usersRepo,
            slugsRepo,
            clicksRepo,
            geoLocationService,
            requestTelemetryService
        );
        ReflectionTestUtils.setField(trackerService, "slugLength", 8);
    }

    @Test
    void registerSlugGeneratesAlphanumericSlugOfConfiguredLengthAndSaves() {
        User alice = new User("alice", "$2a$10$hash");
        alice.setId(7L);
        when(usersRepo.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(slugsRepo.save(any(Slug.class))).thenAnswer(inv -> inv.getArgument(0));

        Slug saved = trackerService.registerSlug("https://example.com/landing", "alice");

        ArgumentCaptor<Slug> captor = ArgumentCaptor.forClass(Slug.class);
        verify(slugsRepo).save(captor.capture());

        assertThat(saved).isSameAs(captor.getValue());
        assertThat(saved.getSlug()).matches("^[0-9A-Za-z]{8}$");
        assertThat(saved.getUrl()).isEqualTo("https://example.com/landing");
        assertThat(saved.getCreatedBy()).isEqualTo(7L);
    }

    @Test
    void registerSlugThrowsWhenUserDoesNotExist() {
        when(usersRepo.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trackerService.registerSlug("https://example.com", "ghost"))
            .isInstanceOf(NoSuchElementException.class);
        verifyNoInteractions(slugsRepo, clicksRepo, geoLocationService, requestTelemetryService);
    }

    @Test
    void getSlugWithRecordClickTruePopulatesClickSavesAndReturnsSlug() {
        Slug slug = new Slug("abc12345", "https://target.example/page", 7L).setId(11L);
        RawClickContext ctx = new RawClickContext(
            "203.0.113.10",
            "Mozilla/5.0",
            "https://ref.example",
            "en-US",
            Map.of("User-Agent", "Mozilla/5.0")
        );

        when(slugsRepo.findBySlug("abc12345")).thenReturn(Optional.of(slug));
        when(geoLocationService.populate(any(Click.class), eq(ctx))).thenAnswer(inv -> {
            Click c = inv.getArgument(0);
            return c.setCountry("Canada").setCity("Montreal");
        });
        when(requestTelemetryService.populate(any(Click.class), eq(ctx))).thenAnswer(inv -> {
            Click c = inv.getArgument(0);
            return c.setIp(ctx.ip()).setBrowser("Firefox");
        });
        when(clicksRepo.save(any(Click.class))).thenAnswer(inv -> inv.getArgument(0));

        Slug result = trackerService.getSlug("abc12345", ctx, true);

        assertThat(result).isSameAs(slug);

        ArgumentCaptor<Click> clickCaptor = ArgumentCaptor.forClass(Click.class);
        InOrder order = inOrder(geoLocationService, requestTelemetryService, clicksRepo);
        order.verify(geoLocationService).populate(any(Click.class), eq(ctx));
        order.verify(requestTelemetryService).populate(any(Click.class), eq(ctx));
        order.verify(clicksRepo).save(clickCaptor.capture());

        Click savedClick = clickCaptor.getValue();
        assertThat(savedClick.getSlugId()).isEqualTo(11L);
        assertThat(savedClick.getCountry()).isEqualTo("Canada");
        assertThat(savedClick.getCity()).isEqualTo("Montreal");
        assertThat(savedClick.getIp()).isEqualTo("203.0.113.10");
        assertThat(savedClick.getBrowser()).isEqualTo("Firefox");
    }

    @Test
    void getSlugWithRecordClickFalseSkipsClickEnrichmentAndPersistence() {
        Slug slug = new Slug("abc12345", "https://target.example/page", 7L).setId(11L);
        when(slugsRepo.findBySlug("abc12345")).thenReturn(Optional.of(slug));

        Slug result = trackerService.getSlug("abc12345", null, false);

        assertThat(result).isSameAs(slug);
        verifyNoInteractions(geoLocationService, requestTelemetryService, clicksRepo);
    }

    @Test
    void getSlugThrowsSlugNotFoundWhenMissing() {
        RawClickContext ctx = new RawClickContext("203.0.113.10", null, null, null, Map.of());
        when(slugsRepo.findBySlug("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trackerService.getSlug("missing", ctx, true))
            .isInstanceOf(SlugNotFound.class);
        verifyNoInteractions(geoLocationService, requestTelemetryService, clicksRepo);
    }

    @Test
    void deleteSlugRemovesProvidedSlug() {
        Slug slug = new Slug("abc12345", "https://example.com", 7L).setId(11L);

        trackerService.deleteSlug(slug, "alice");

        verify(slugsRepo).delete(slug);
    }

    @Test
    void updateSlugRenamesSlugOwnedByUserAndPersists() {
        User alice = new User("alice", "$2a$10$hash");
        alice.setId(7L);
        Slug slug = new Slug("old12345", "https://example.com", 7L).setId(11L);

        when(usersRepo.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(slugsRepo.findBySlugAndCreatedBy("old12345", 7L)).thenReturn(Optional.of(slug));
        when(slugsRepo.save(slug)).thenReturn(slug);

        Slug updated = trackerService.updateSlug("old12345", "new67890", "alice");

        assertThat(updated.getSlug()).isEqualTo("new67890");
        assertThat(updated.getUrl()).isEqualTo("https://example.com");
        verify(slugsRepo).save(slug);
    }

    @Test
    void updateSlugThrowsWhenUserOrOwnedSlugNotFound() {
        when(usersRepo.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trackerService.updateSlug("old12345", "new67890", "ghost"))
            .isInstanceOf(NoSuchElementException.class);

        User bob = new User("bob", "$2a$10$hash");
        bob.setId(8L);
        when(usersRepo.findByUsername("bob")).thenReturn(Optional.of(bob));
        when(slugsRepo.findBySlugAndCreatedBy("old12345", 8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trackerService.updateSlug("old12345", "new67890", "bob"))
            .isInstanceOf(NoSuchElementException.class);
    }
}
