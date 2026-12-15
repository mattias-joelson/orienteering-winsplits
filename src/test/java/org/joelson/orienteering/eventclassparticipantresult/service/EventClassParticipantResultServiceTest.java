package org.joelson.orienteering.eventclassparticipantresult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.IntStream;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantlegresult.service.EventClassParticipantLegResultService;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantResult;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantStatus;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.eventclassparticipantresult.repository.EventClassParticipantResultRepository;
import org.joelson.orienteering.participant.dto.Participant;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
import org.joelson.orienteering.participant.service.ParticipantService;
import org.joelson.orienteering.winsplits.dto.LegResultDTO;
import org.joelson.orienteering.winsplits.dto.ParticipantDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventClassParticipantResultServiceTest {

  @Mock private EventClassParticipantResultRepository participantResultRepository;
  @Mock private EventClassParticipantLegResultService participantLegResultService;
  @Mock private ParticipantService participantService;
  @Mock private EntityManager entityManager;

  private EventClassParticipantResultService service;

  @BeforeEach
  void setUp() {
    service =
        new EventClassParticipantResultService(
            participantResultRepository,
            participantLegResultService,
            participantService,
            entityManager);
  }

  private static EventClassEntity createEventClassEntity(int eventId, int classId) {
    EventEntity event = new EventEntity(eventId, LocalDate.of(2026, 11, 21), "TMOK", List.of());
    return new EventClassEntity(event, classId, "D21");
  }

  private static ParticipantEntity createParticipantEntity(int id, String name) {
    ParticipantEntity p = new ParticipantEntity();
    p.setId(id);
    p.setName(name);
    return p;
  }

  @Test
  void getParticipantResultsSortsByStatusThenDurationAndMapsTotalMistakeDuration() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    // Created in unsorted order (DNF without time, OK slow, MP with finish time, OK fast)
    EventClassParticipantResultEntity dnfWithoutTime =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(1, "DNF Runner"),
            EventClassParticipantStatus.DID_NOT_FINISH,
            null,
            LocalTime.of(10, 0),
            null,
            null);
    EventClassParticipantResultEntity okSlow =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(2, "OK Slow"),
            EventClassParticipantStatus.OK,
            2,
            LocalTime.of(10, 2),
            500,
            50);
    EventClassParticipantResultEntity mpWithTime =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(3, "MP Runner"),
            EventClassParticipantStatus.MISPUNCHED,
            null,
            LocalTime.of(10, 4),
            480,
            null);
    EventClassParticipantResultEntity okFast =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(4, "OK Fast"),
            EventClassParticipantStatus.OK,
            1,
            LocalTime.of(10, 6),
            450,
            0);

    when(participantResultRepository.findByIdEventIdAndIdClassId(100, 9))
        .thenReturn(List.of(dnfWithoutTime, okSlow, mpWithTime, okFast));

    when(participantService.getById(1)).thenReturn(new Participant(1, "DNF Runner", 10, "Club A"));
    when(participantService.getById(2)).thenReturn(new Participant(2, "OK Slow", 10, "Club A"));
    when(participantService.getById(3)).thenReturn(new Participant(3, "MP Runner", 10, "Club A"));
    when(participantService.getById(4)).thenReturn(new Participant(4, "OK Fast", 10, "Club A"));

    when(participantLegResultService.getLegResults(100, 9, 4))
        .thenReturn(
            List.of(
                new EventClassParticipantLegResult(0, false, 200, 15, 1, 0, false, 200, 1, 0),
                new EventClassParticipantLegResult(1, false, 250, 25, 1, 0, false, 450, 1, 0)));
    when(participantLegResultService.getLegResults(100, 9, 2)).thenReturn(List.of());
    when(participantLegResultService.getLegResults(100, 9, 3)).thenReturn(List.of());
    when(participantLegResultService.getLegResults(100, 9, 1)).thenReturn(List.of());

    List<EventClassParticipantResult> results = service.getParticipantResults(100, 9);

    assertEquals(4, results.size());
    assertEquals(4, results.get(0).participantId()); // OK Fast (450s)
    assertEquals(40, results.get(0).totalMistakeDuration()); // 15 + 25
    assertEquals(2, results.get(1).participantId()); // OK Slow (500s)
    assertNull(results.get(1).totalMistakeDuration());
    assertEquals(3, results.get(2).participantId()); // MP Runner (status MP comes after OK)
    assertEquals(1, results.get(3).participantId()); // DNF Runner (status DNF comes after MP)
  }

  @Test
  void getParticipantResultsThrowsElementNotFoundExceptionWhenEmpty() {
    when(participantResultRepository.findByIdEventIdAndIdClassId(100, 9)).thenReturn(List.of());

    assertThrows(ElementNotFoundException.class, () -> service.getParticipantResults(100, 9));
  }

  @Test
  void addParticipantsResultsPersistsAllStatusesAndCalculatesTotalDifference() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    when(entityManager.getReference(EventClassEntity.class, new EventClassId(100, 9)))
        .thenReturn(eventClass);

    List<LegResultDTO> legs = List.of(new LegResultDTO(false, 450, null, 1, 0, false, 450, 1, 0));
    List<ParticipantDTO> dtos =
        List.of(
            new ParticipantDTO("Vinnare", "Klubb 1", 1, LocalTime.of(10, 0), "7.30", legs),
            new ParticipantDTO(
                "Felstämplad", "Klubb 2", null, LocalTime.of(10, 2), "felst", List.of()),
            new ParticipantDTO("Utgått", "Klubb 3", null, LocalTime.of(10, 4), "utgått", List.of()),
            new ParticipantDTO("Diskad", "Klubb 4", null, LocalTime.of(10, 6), "diskv", List.of()),
            new ParticipantDTO("Ej start", "Klubb 5", null, null, "ej start", List.of()));

    IntStream.range(0, dtos.size())
        .forEach(i -> {
          ParticipantDTO dto = dtos.get(i);
          int participantId = i + 1;
          when(participantService.getOrCreate(dto.name(), dto.club()))
              .thenReturn(new Participant(participantId, dto.name(), 10 + i, dto.club()));
          when(entityManager.getReference(ParticipantEntity.class, participantId))
              .thenReturn(createParticipantEntity(participantId, dto.name()));
        });
    when(participantResultRepository.save(any(EventClassParticipantResultEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    service.addParticipantsResults(100, 9, dtos);

    ArgumentCaptor<EventClassParticipantResultEntity> captor =
        ArgumentCaptor.forClass(EventClassParticipantResultEntity.class);
    verify(participantResultRepository, times(5)).save(captor.capture());

    List<EventClassParticipantResultEntity> saved = captor.getAllValues();
    assertEquals(EventClassParticipantStatus.OK, saved.get(0).getStatus());
    assertEquals(450, saved.get(0).getTotalDuration());
    assertEquals(0, saved.get(0).getTotalDifference()); // 450 - 450
    assertEquals(EventClassParticipantStatus.MISPUNCHED, saved.get(1).getStatus());
    assertNull(saved.get(1).getTotalDifference());
    assertEquals(EventClassParticipantStatus.DID_NOT_FINISH, saved.get(2).getStatus());
    assertEquals(EventClassParticipantStatus.DISQUALIFIED, saved.get(3).getStatus());
    assertEquals(EventClassParticipantStatus.DID_NOT_START, saved.get(4).getStatus());
    assertNull(saved.get(4).getStartTime());
    verify(participantLegResultService, times(5)).addLegResults(any(), any());
  }

  @Test
  void addParticipantsResultsThrowsIllegalArgumentExceptionOnUnknownStatus() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    when(entityManager.getReference(EventClassEntity.class, new EventClassId(100, 9)))
        .thenReturn(eventClass);
    when(participantService.getOrCreate("Okänd", "Klubb"))
        .thenReturn(new Participant(1, "Okänd", 1, "Klubb"));
    when(entityManager.getReference(ParticipantEntity.class, 1))
        .thenReturn(createParticipantEntity(1, "Okänd"));

    List<ParticipantDTO> dtos =
        List.of(
            new ParticipantDTO(
                "Okänd", "Klubb", null, LocalTime.of(10, 0), "okänd status", List.of()));

    assertThrows(
        IllegalArgumentException.class, () -> service.addParticipantsResults(100, 9, dtos));
  }

  @Test
  void addParticipantsResultsHandlesEmptyListAndNonOkFirstParticipant() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    when(entityManager.getReference(EventClassEntity.class, new EventClassId(100, 9)))
        .thenReturn(eventClass);

    // No participants (covering !participants.isEmpty() == false)
    service.addParticipantsResults(100, 9, List.of());

    // Class where first participant is not OK (lowestTotalTime == null) but has a last-leg duration
    LegResultDTO lastLegWithTime =
        new LegResultDTO(false, 100, null, null, null, false, 600, null, null);
    ParticipantDTO dnfWithTimeDto =
        new ParticipantDTO(
            "Utgått", "Klubb 1", null, LocalTime.of(10, 0), "utgått", List.of(lastLegWithTime));

    when(participantService.getOrCreate("Utgått", "Klubb 1"))
        .thenReturn(new Participant(1, "Utgått", 10, "Klubb 1"));
    when(entityManager.getReference(ParticipantEntity.class, 1))
        .thenReturn(createParticipantEntity(1, "Utgått"));
    when(participantResultRepository.save(any(EventClassParticipantResultEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    service.addParticipantsResults(100, 9, List.of(dnfWithTimeDto));

    ArgumentCaptor<EventClassParticipantResultEntity> captor =
        ArgumentCaptor.forClass(EventClassParticipantResultEntity.class);
    verify(participantResultRepository).save(captor.capture());
    assertNull(captor.getValue().getTotalDifference());
  }

  @Test
  void getParticipantResultsSortsSameStatusWithAndWithoutTotalDuration() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    EventClassParticipantResultEntity dnfNoTime1 =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(1, "DNF No Time 1"),
            EventClassParticipantStatus.DID_NOT_FINISH,
            null,
            LocalTime.of(10, 0),
            null,
            null);
    EventClassParticipantResultEntity dnfNoTime2 =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(2, "DNF No Time 2"),
            EventClassParticipantStatus.DID_NOT_FINISH,
            null,
            LocalTime.of(10, 2),
            null,
            null);
    EventClassParticipantResultEntity dnfWithTime =
        new EventClassParticipantResultEntity(
            eventClass,
            createParticipantEntity(3, "DNF With Time"),
            EventClassParticipantStatus.DID_NOT_FINISH,
            null,
            LocalTime.of(10, 4),
            600,
            null);

    when(participantResultRepository.findByIdEventIdAndIdClassId(100, 9))
        .thenReturn(List.of(dnfNoTime1, dnfWithTime, dnfNoTime2));

    for (int i = 1; i <= 3; i++) {
      when(participantService.getById(i))
          .thenReturn(new Participant(i, "Runner " + i, 10, "Club A"));
      when(participantLegResultService.getLegResults(100, 9, i)).thenReturn(List.of());
    }

    List<EventClassParticipantResult> results = service.getParticipantResults(100, 9);

    assertEquals(3, results.size());
    assertEquals(
        3, results.get(0).participantId()); // DNF with totalDuration comes before DNF without
  }
}
