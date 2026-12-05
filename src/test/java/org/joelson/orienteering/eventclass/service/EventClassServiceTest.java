package org.joelson.orienteering.eventclass.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.event.service.EventService;
import org.joelson.orienteering.eventclass.dto.EventClass;
import org.joelson.orienteering.eventclass.dto.EventClassResponse;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.joelson.orienteering.eventclass.repository.EventClassRepository;
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventClassServiceTest {

  @Mock private WinsplitsClassesService winsplitsClassesService;
  @Mock private EventService eventService;
  @Mock private EventClassRepository eventClassRepository;
  @Mock private EntityManager entityManager;

  private EventClassService eventClassService;

  @BeforeEach
  void setUp() {
    eventClassService =
        new EventClassService(
            winsplitsClassesService, eventService, eventClassRepository, entityManager);
  }

  private static Event createEvent(int id) {
    return new Event(
        id, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of("Tumba-Mälarhöjden OK"));
  }

  private static EventEntity createEventEntity(int id) {
    return new EventEntity(id, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of());
  }

  private static EventClassEntity createClassEntity(EventEntity event, int classId, String name) {
    return new EventClassEntity(event, classId, name);
  }

  @Test
  void getEventClassesReturnsExistingClassesFromRepository() {
    int eventId = 116786;
    Event event = createEvent(eventId);
    EventEntity eventEntity = createEventEntity(eventId);
    EventClassEntity c1 = createClassEntity(eventEntity, 1, "H21");
    EventClassEntity c2 = createClassEntity(eventEntity, 2, "D21");

    when(eventService.getEvent(eventId)).thenReturn(event);
    when(eventClassRepository.findAllByIdEventId(eventId)).thenReturn(List.of(c1, c2));

    EventClassResponse response = eventClassService.getEventClasses(eventId);

    assertEquals(event, response.event());
    assertEquals(
        List.of(new EventClass(1, "H21"), new EventClass(2, "D21")), response.eventClasses());
    verifyNoInteractions(winsplitsClassesService, entityManager);
    verify(eventClassRepository, never()).save(any());
  }

  @Test
  void getEventClassesFetchesFromWinsplitsAndPersistsWhenNotInRepository() {
    int eventId = 116786;
    Event event = createEvent(eventId);
    EventEntity eventRef = createEventEntity(eventId);

    when(eventService.getEvent(eventId)).thenReturn(event);
    when(eventClassRepository.findAllByIdEventId(eventId)).thenReturn(List.of());
    when(winsplitsClassesService.getClasses(eventId))
        .thenReturn(
            List.of(
                new ClassDTO(eventId, 1, "H21", 45, 18), new ClassDTO(eventId, 2, "D21", 32, 15)));
    when(entityManager.getReference(EventEntity.class, eventId)).thenReturn(eventRef);
    when(eventClassRepository.save(any(EventClassEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EventClassResponse response = eventClassService.getEventClasses(eventId);

    assertEquals(event, response.event());
    assertEquals(
        List.of(new EventClass(1, "H21"), new EventClass(2, "D21")), response.eventClasses());
    verify(eventClassRepository, times(2)).save(any(EventClassEntity.class));
  }

  @Test
  void getEventClassesThrowsElementNotFoundExceptionWhenNoClassesFound() {
    int eventId = 999;
    when(eventService.getEvent(eventId)).thenReturn(createEvent(eventId));
    when(eventClassRepository.findAllByIdEventId(eventId)).thenReturn(List.of());
    when(winsplitsClassesService.getClasses(eventId)).thenReturn(List.of());

    ElementNotFoundException ex =
        assertThrows(
            ElementNotFoundException.class, () -> eventClassService.getEventClasses(eventId));
    assertEquals("Event classes not found.", ex.getMessage());
  }

  @Test
  void getEventClassReturnsExistingClassDirectlyWhenFoundById() {
    int eventId = 116786;
    int classId = 9;
    Event event = createEvent(eventId);
    EventEntity eventEntity = createEventEntity(eventId);
    EventClassEntity classEntity = createClassEntity(eventEntity, classId, "D21");

    when(eventService.getEvent(eventId)).thenReturn(event);
    when(eventClassRepository.findById(new EventClassId(eventId, classId)))
        .thenReturn(Optional.of(classEntity));

    EventClassResponse response = eventClassService.getEventClass(eventId, classId);

    assertEquals(event, response.event());
    assertEquals(List.of(new EventClass(9, "D21")), response.eventClasses());
    verify(eventClassRepository, never()).findAllByIdEventId(eventId);
    verifyNoInteractions(winsplitsClassesService);
  }

  @Test
  void getEventClassFetchesAllClassesWhenSingleClassNotCachedYet() {
    int eventId = 116786;
    int classId = 9;
    Event event = createEvent(eventId);
    EventEntity eventRef = createEventEntity(eventId);

    when(eventService.getEvent(eventId)).thenReturn(event);
    when(eventClassRepository.findById(new EventClassId(eventId, classId)))
        .thenReturn(Optional.empty());
    when(eventClassRepository.findAllByIdEventId(eventId)).thenReturn(List.of());
    when(winsplitsClassesService.getClasses(eventId))
        .thenReturn(
            List.of(
                new ClassDTO(eventId, 8, "H21", 45, 18), new ClassDTO(eventId, 9, "D21", 32, 15)));
    when(entityManager.getReference(EventEntity.class, eventId)).thenReturn(eventRef);
    when(eventClassRepository.save(any(EventClassEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EventClassResponse response = eventClassService.getEventClass(eventId, classId);

    assertEquals(event, response.event());
    assertEquals(List.of(new EventClass(9, "D21")), response.eventClasses());
  }

  @Test
  void getEventClassThrowsElementNotFoundExceptionWhenClassIdDoesNotExist() {
    int eventId = 116786;
    int missingClassId = 999;
    Event event = createEvent(eventId);
    EventEntity eventEntity = createEventEntity(eventId);

    when(eventService.getEvent(eventId)).thenReturn(event);
    when(eventClassRepository.findById(new EventClassId(eventId, missingClassId)))
        .thenReturn(Optional.empty());
    when(eventClassRepository.findAllByIdEventId(eventId))
        .thenReturn(List.of(createClassEntity(eventEntity, 1, "H21")));

    ElementNotFoundException ex =
        assertThrows(
            ElementNotFoundException.class,
            () -> eventClassService.getEventClass(eventId, missingClassId));
    assertEquals("Event class  not found.", ex.getMessage());
  }

  @Test
  void getEventClassDataReturnsSingleEventClassDto() {
    int eventId = 116786;
    int classId = 9;
    EventEntity eventEntity = createEventEntity(eventId);
    EventClassEntity classEntity = createClassEntity(eventEntity, classId, "D21");

    when(eventClassRepository.findById(new EventClassId(eventId, classId)))
        .thenReturn(Optional.of(classEntity));

    EventClass result = eventClassService.getEventClassData(eventId, classId);

    assertEquals(new EventClass(9, "D21"), result);
  }
}
