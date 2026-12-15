package org.joelson.orienteering.eventclassparticipantlegresult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultEntity;
import org.joelson.orienteering.eventclassparticipantlegresult.repository.EventClassParticipantLegResultRepository;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantStatus;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
import org.joelson.orienteering.winsplits.dto.LegResultDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventClassParticipantLegResultServiceTest {

  @Mock private EventClassParticipantLegResultRepository legResultRepository;

  private EventClassParticipantLegResultService service;

  @BeforeEach
  void setUp() {
    service = new EventClassParticipantLegResultService(legResultRepository);
  }

  private static EventClassParticipantResultEntity createParticipantResultEntity() {
    EventEntity event = new EventEntity(100, LocalDate.of(2026, 11, 21), "TMOK", List.of());
    EventClassEntity eventClass = new EventClassEntity(event, 9, "D21");
    ParticipantEntity participant = new ParticipantEntity();
    participant.setId(55);
    participant.setName("Maria Gyllenspov");
    return new EventClassParticipantResultEntity(
        eventClass, participant, EventClassParticipantStatus.OK, 1, LocalTime.of(10, 54), 30, 0);
  }

  @Test
  void getLegResultsReturnsMappedResults() {
    EventClassParticipantResultEntity parent = createParticipantResultEntity();
    EventClassParticipantLegResultEntity leg0 =
        new EventClassParticipantLegResultEntity(parent, 0, false, 16, null, 2, 1, false, 16, 2, 1);
    when(legResultRepository.findByIdEventIdAndIdClassIdAndIdParticipantIdOrderByIdLegOrderAsc(
            100, 9, 55))
        .thenReturn(List.of(leg0));

    List<EventClassParticipantLegResult> result = service.getLegResults(100, 9, 55);

    assertEquals(1, result.size());
    assertEquals(0, result.getFirst().legOrder());
    assertEquals(16, result.getFirst().legDuration());
  }

  @Test
  void getLegResultsThrowsElementNotFoundExceptionWhenNull() {
    when(legResultRepository.findByIdEventIdAndIdClassIdAndIdParticipantIdOrderByIdLegOrderAsc(
            100, 9, 55))
        .thenReturn(null);

    assertThrows(ElementNotFoundException.class, () -> service.getLegResults(100, 9, 55));
  }

  @Test
  void addLegResultsPersistsAllLegResultsWithLegOrder() {
    EventClassParticipantResultEntity parent = createParticipantResultEntity();
    List<LegResultDTO> dtos =
        List.of(
            new LegResultDTO(false, 16, null, 2, 1, false, 16, 2, 1),
            new LegResultDTO(true, 14, 5, 1, 0, true, 30, 1, -2));

    service.addLegResults(parent, dtos);

    ArgumentCaptor<EventClassParticipantLegResultEntity> captor =
        ArgumentCaptor.forClass(EventClassParticipantLegResultEntity.class);
    verify(legResultRepository, times(2)).save(captor.capture());

    List<EventClassParticipantLegResultEntity> saved = captor.getAllValues();
    assertEquals(0, saved.get(0).getId().getLegOrder());
    assertEquals(16, saved.get(0).getLegDuration());
    assertEquals(1, saved.get(1).getId().getLegOrder());
    assertTrue(saved.get(1).isEstimatedLeg());
    assertEquals(5, saved.get(1).getMistakeDuration());
  }
}
