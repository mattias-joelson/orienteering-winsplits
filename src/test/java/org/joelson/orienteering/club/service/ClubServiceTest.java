package org.joelson.orienteering.club.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.joelson.orienteering.club.dto.Club;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.club.repository.ClubRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClubServiceTest {

  @Mock private ClubRepository clubRepository;

  private ClubService clubService;

  @BeforeEach
  void setUp() {
    clubService = new ClubService(clubRepository);
  }

  @Test
  void getOrCreateReturnsExistingClubWhenFound() {
    ClubEntity existing = new ClubEntity();
    existing.setId(42);
    existing.setName("Snättringe OK");
    when(clubRepository.findByName("Snättringe OK")).thenReturn(Optional.of(existing));

    Club result = clubService.getOrCreate("Snättringe OK");

    assertEquals(new Club(42, "Snättringe OK"), result);
    verify(clubRepository, never()).save(any());
  }

  @Test
  void getOrCreatePersistsAndReturnsNewClubWhenNotFound() {
    when(clubRepository.findByName("Vadstena OK")).thenReturn(Optional.empty());
    when(clubRepository.save(any(ClubEntity.class)))
        .thenAnswer(invocation -> {
          ClubEntity saved = invocation.getArgument(0);
          saved.setId(99);
          return saved;
        });

    Club result = clubService.getOrCreate("Vadstena OK");

    assertEquals(new Club(99, "Vadstena OK"), result);
    ArgumentCaptor<ClubEntity> captor = ArgumentCaptor.forClass(ClubEntity.class);
    verify(clubRepository).save(captor.capture());
    assertEquals("Vadstena OK", captor.getValue().getName());
  }
}
