package org.joelson.orienteering.event.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.joelson.orienteering.club.dto.Club;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.club.service.ClubService;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.event.repository.EventRepository;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

  @Mock private WinsplitsClassesService winsplitsClassesService;
  @Mock private EventRepository eventRepository;
  @Mock private ClubService clubService;
  @Mock private EntityManager entityManager;

  private EventService eventService;

  @BeforeEach
  void setUp() {
    eventService =
        new EventService(winsplitsClassesService, eventRepository, clubService, entityManager);
  }

  private static ClubEntity createClubEntity(int id, String name) {
    ClubEntity club = new ClubEntity();
    club.setId(id);
    club.setName(name);
    return club;
  }

  @Test
  void getEventsReturnsMappedEvents() {
    ClubEntity club = createClubEntity(1, "Snättringe OK");
    EventEntity entity1 =
        new EventEntity(100, LocalDate.of(2026, 10, 10), "25-manna", List.of(club));
    EventEntity entity2 = new EventEntity(200, LocalDate.of(2026, 5, 2), "Tiomila", List.of());
    when(eventRepository.findAll()).thenReturn(List.of(entity1, entity2));

    List<Event> result = eventService.getEvents();

    assertEquals(List.of(Event.fromEntity(entity1), Event.fromEntity(entity2)), result);
    verify(eventRepository).findAll();
    verifyNoInteractions(winsplitsClassesService, clubService, entityManager);
  }

  @Test
  void getEventReturnsExistingEventFromRepository() {
    ClubEntity club = createClubEntity(1, "Snättringe OK");
    EventEntity existing =
        new EventEntity(100, LocalDate.of(2026, 10, 10), "25-manna", List.of(club));
    when(eventRepository.findById(100)).thenReturn(Optional.of(existing));

    Event result = eventService.getEvent(100);

    assertEquals(Event.fromEntity(existing), result);
    verifyNoInteractions(winsplitsClassesService, clubService, entityManager);
    verify(eventRepository, never()).save(any());
  }

  @Test
  void getEventFetchesFromWinsplitsAndPersistsWhenNotInRepository() {
    int eventId = 117131;
    LocalDate date = LocalDate.of(2026, 12, 12);
    EventDTO winEvent =
        new EventDTO(
            date, eventId, "LiU Indoor, etapp 2", List.of("Linköpings OK", "LiTHe Vilse"), 17);

    ClubEntity clubRef1 = createClubEntity(10, "Linköpings OK");
    ClubEntity clubRef2 = createClubEntity(20, "LiTHe Vilse");

    when(eventRepository.findById(eventId)).thenReturn(Optional.empty());
    when(winsplitsClassesService.getEventData(eventId)).thenReturn(winEvent);
    when(clubService.getOrCreate("Linköpings OK")).thenReturn(new Club(10, "Linköpings OK"));
    when(clubService.getOrCreate("LiTHe Vilse")).thenReturn(new Club(20, "LiTHe Vilse"));
    when(entityManager.getReference(ClubEntity.class, 10)).thenReturn(clubRef1);
    when(entityManager.getReference(ClubEntity.class, 20)).thenReturn(clubRef2);
    when(eventRepository.save(any(EventEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Event result = eventService.getEvent(eventId);

    ArgumentCaptor<EventEntity> captor = ArgumentCaptor.forClass(EventEntity.class);
    verify(eventRepository).save(captor.capture());
    EventEntity savedEntity = captor.getValue();

    assertEquals(eventId, savedEntity.getId());
    assertEquals(date, savedEntity.getDate());
    assertEquals("LiU Indoor, etapp 2", savedEntity.getName());
    assertEquals(List.of(clubRef1, clubRef2), savedEntity.getOrganizer());
    assertEquals(Event.fromEntity(savedEntity), result);
  }

  @Test
  void getEventThrowsElementNotFoundExceptionWhenNotFoundAnywhere() {
    int eventId = 999999;
    when(eventRepository.findById(eventId)).thenReturn(Optional.empty());
    when(winsplitsClassesService.getEventData(eventId)).thenReturn(null);

    ElementNotFoundException ex =
        assertThrows(ElementNotFoundException.class, () -> eventService.getEvent(eventId));

    assertEquals("Event not found.", ex.getMessage());
    verifyNoInteractions(clubService, entityManager);
    verify(eventRepository, never()).save(any());
  }
}
