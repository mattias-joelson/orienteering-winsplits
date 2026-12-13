package org.joelson.orienteering.participant.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.joelson.orienteering.club.dto.Club;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.club.service.ClubService;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.participant.dto.Participant;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
import org.joelson.orienteering.participant.repository.ParticipantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParticipantServiceTest {

  @Mock private ClubService clubService;
  @Mock private ParticipantRepository participantRepository;
  @Mock private EntityManager entityManager;

  private ParticipantService participantService;

  @BeforeEach
  void setUp() {
    participantService = new ParticipantService(clubService, participantRepository, entityManager);
  }

  private static ClubEntity createClubEntity(int id, String name) {
    ClubEntity club = new ClubEntity();
    club.setId(id);
    club.setName(name);
    return club;
  }

  private static ParticipantEntity createParticipantEntity(int id, String name, ClubEntity club) {
    ParticipantEntity participant = new ParticipantEntity();
    participant.setId(id);
    participant.setName(name);
    participant.setClub(club);
    return participant;
  }

  @Test
  void getOrCreateWithClubReturnsExistingParticipantWhenFound() {
    ClubEntity club = createClubEntity(10, "Onsala OK");
    ParticipantEntity existing = createParticipantEntity(1, "Maria Gyllenspov", club);
    when(participantRepository.findByNameAndClub_Name("Maria Gyllenspov", "Onsala OK"))
        .thenReturn(Optional.of(existing));

    Participant result = participantService.getOrCreate("Maria Gyllenspov", "Onsala OK");

    assertEquals(Participant.fromEntity(existing), result);
    verifyNoInteractions(clubService, entityManager);
    verify(participantRepository, never()).save(any());
  }

  @Test
  void getOrCreateWithClubPersistsNewParticipantWhenNotFound() {
    Club clubDto = new Club(10, "Onsala OK");
    ClubEntity clubRef = createClubEntity(10, "Onsala OK");
    when(participantRepository.findByNameAndClub_Name("Maria Gyllenspov", "Onsala OK"))
        .thenReturn(Optional.empty());
    when(clubService.getOrCreate("Onsala OK")).thenReturn(clubDto);
    when(entityManager.getReference(ClubEntity.class, 10)).thenReturn(clubRef);
    when(participantRepository.save(any(ParticipantEntity.class)))
        .thenAnswer(invocation -> {
          ParticipantEntity saved = invocation.getArgument(0);
          saved.setId(5);
          return saved;
        });

    Participant result = participantService.getOrCreate("Maria Gyllenspov", "Onsala OK");

    assertEquals(5, result.id());
    assertEquals("Maria Gyllenspov", result.name());
    ArgumentCaptor<ParticipantEntity> captor = ArgumentCaptor.forClass(ParticipantEntity.class);
    verify(participantRepository).save(captor.capture());
    assertEquals("Maria Gyllenspov", captor.getValue().getName());
    assertEquals(clubRef, captor.getValue().getClub());
  }

  @Test
  void getOrCreateWithoutClubReturnsExistingParticipantWhenFound() {
    ParticipantEntity existing = createParticipantEntity(2, "Klubblös Löpare", null);
    when(participantRepository.findByNameAndClubIsNull("Klubblös Löpare"))
        .thenReturn(Optional.of(existing));

    Participant result = participantService.getOrCreate("Klubblös Löpare", null);

    assertEquals(Participant.fromEntity(existing), result);
    verifyNoInteractions(clubService, entityManager);
    verify(participantRepository, never()).save(any());
  }

  @Test
  void getOrCreateWithoutClubPersistsNewParticipantWhenNotFound() {
    when(participantRepository.findByNameAndClubIsNull("Klubblös Löpare"))
        .thenReturn(Optional.empty());
    when(participantRepository.save(any(ParticipantEntity.class)))
        .thenAnswer(invocation -> {
          ParticipantEntity saved = invocation.getArgument(0);
          saved.setId(6);
          return saved;
        });

    Participant result = participantService.getOrCreate("Klubblös Löpare", null);

    assertEquals(6, result.id());
    assertEquals("Klubblös Löpare", result.name());
    ArgumentCaptor<ParticipantEntity> captor = ArgumentCaptor.forClass(ParticipantEntity.class);
    verify(participantRepository).save(captor.capture());
    assertNull(captor.getValue().getClub());
    verifyNoInteractions(clubService, entityManager);
  }

  @Test
  void getByIdReturnsParticipantWhenFound() {
    ParticipantEntity existing = createParticipantEntity(7, "Sandra Hellner", null);
    when(participantRepository.findById(7)).thenReturn(Optional.of(existing));

    Participant result = participantService.getById(7);

    assertEquals(Participant.fromEntity(existing), result);
  }

  @Test
  void getByIdThrowsElementNotFoundExceptionWhenMissing() {
    when(participantRepository.findById(999)).thenReturn(Optional.empty());

    ElementNotFoundException ex =
        assertThrows(ElementNotFoundException.class, () -> participantService.getById(999));
    assertEquals("Participant not found.", ex.getMessage());
  }

  @Test
  void getAllByIdsReturnsAllParticipantsWhenAllFound() {
    ParticipantEntity p1 = createParticipantEntity(1, "Löpare 1", null);
    ParticipantEntity p2 = createParticipantEntity(2, "Löpare 2", null);
    Set<Integer> ids = Set.of(1, 2);
    when(participantRepository.findAllById(ids)).thenReturn(List.of(p1, p2));

    Collection<Participant> results = participantService.getAllByIds(ids);

    assertEquals(List.of(Participant.fromEntity(p1), Participant.fromEntity(p2)), results);
  }

  @Test
  void getAllByIdsThrowsElementNotFoundExceptionWhenAnyMissing() {
    ParticipantEntity p1 = createParticipantEntity(1, "Löpare 1", null);
    Set<Integer> ids = Set.of(1, 2);
    when(participantRepository.findAllById(ids)).thenReturn(List.of(p1));

    ElementNotFoundException ex =
        assertThrows(ElementNotFoundException.class, () -> participantService.getAllByIds(ids));
    assertEquals("All participants not found.", ex.getMessage());
  }
}
