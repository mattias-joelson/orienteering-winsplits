package org.joelson.orienteering.eventclassresult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.service.EventService;
import org.joelson.orienteering.eventclass.dto.EventClass;
import org.joelson.orienteering.eventclass.service.EventClassService;
import org.joelson.orienteering.eventclassleg.dto.EventClassLeg;
import org.joelson.orienteering.eventclassleg.service.EventClassLegService;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantResult;
import org.joelson.orienteering.eventclassparticipantresult.service.EventClassParticipantResultService;
import org.joelson.orienteering.eventclassresult.dto.EventClassResultResponse;
import org.joelson.orienteering.winsplits.dto.LegDTO;
import org.joelson.orienteering.winsplits.dto.ParticipantDTO;
import org.joelson.orienteering.winsplits.dto.TableDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsTableService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventClassResultServiceTest {

  @Mock private WinsplitsTableService winsplitsTableService;
  @Mock private EventService eventService;
  @Mock private EventClassService eventClassService;
  @Mock private EventClassLegService eventClassLegService;
  @Mock private EventClassParticipantResultService eventClassParticipantResultService;

  private EventClassResultService service;

  @BeforeEach
  void setUp() {
    service =
        new EventClassResultService(
            winsplitsTableService,
            eventService,
            eventClassService,
            eventClassLegService,
            eventClassParticipantResultService);
  }

  @Test
  void getEventClassResultReturnsCachedDataWhenLegsExistInDatabase() {
    Event event = new Event(100, LocalDate.of(2026, 11, 21), "TMOK", List.of("TMOK"));
    EventClass eventClass = new EventClass(9, "D21");
    List<EventClassLeg> legs = List.of(new EventClassLeg(0, 0, 44));
    List<EventClassParticipantResult> results = List.of();

    when(eventService.getEvent(100)).thenReturn(event);
    when(eventClassService.getEventClassData(100, 9)).thenReturn(eventClass);
    when(eventClassLegService.getEventClassLegs(100, 9)).thenReturn(legs);
    when(eventClassParticipantResultService.getParticipantResults(100, 9)).thenReturn(results);

    EventClassResultResponse response = service.getEventClassResult(100, 9);

    assertEquals(new EventClassResultResponse(event, eventClass, legs, results), response);
    verifyNoInteractions(winsplitsTableService);
  }

  @Test
  void getEventClassResultFetchesFromWinsplitsAndPersistsWhenLegsNotCached() {
    Event event = new Event(100, LocalDate.of(2026, 11, 21), "TMOK", List.of("TMOK"));
    EventClass eventClass = new EventClass(9, "D21");
    List<LegDTO> legDTOs = List.of(new LegDTO(0, 44));
    List<ParticipantDTO> participantDTOs = List.of();
    TableDTO tableDTO = new TableDTO(legDTOs, participantDTOs);
    List<EventClassLeg> savedLegs = List.of(new EventClassLeg(0, 0, 44));
    List<EventClassParticipantResult> savedResults = List.of();

    when(eventService.getEvent(100)).thenReturn(event);
    when(eventClassService.getEventClassData(100, 9)).thenReturn(eventClass);
    when(eventClassLegService.getEventClassLegs(100, 9))
        .thenThrow(new ElementNotFoundException("Not found"))
        .thenReturn(savedLegs);
    when(winsplitsTableService.getTable(100, 9)).thenReturn(tableDTO);
    when(eventClassParticipantResultService.getParticipantResults(100, 9)).thenReturn(savedResults);

    EventClassResultResponse response = service.getEventClassResult(100, 9);

    assertEquals(
        new EventClassResultResponse(event, eventClass, savedLegs, savedResults), response);
    verify(eventClassLegService).addEventClassLegs(100, 9, legDTOs);
    verify(eventClassParticipantResultService).addParticipantsResults(100, 9, participantDTOs);
  }
}
