package org.joelson.orienteering.eventclassresult.service;

import java.util.List;
import lombok.AllArgsConstructor;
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
import org.joelson.orienteering.winsplits.dto.TableDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsTableService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class EventClassResultService {

  private final WinsplitsTableService winsplitsTableService;
  private final EventService eventService;
  private final EventClassService eventClassService;
  private final EventClassLegService eventClassLegService;
  private final EventClassParticipantResultService eventClassParticipantResultService;

  @Transactional
  public EventClassResultResponse getEventClassResult(int eventId, int classId) {
    Event event = eventService.getEvent(eventId);
    EventClass eventClass = eventClassService.getEventClassData(eventId, classId);
    List<EventClassLeg> eventClassLegs;
    try {
      eventClassLegs = eventClassLegService.getEventClassLegs(eventId, classId);
    } catch (ElementNotFoundException e) {
      getWinsplitEventClassResults(eventId, classId);
      eventClassLegs = eventClassLegService.getEventClassLegs(eventId, classId);
    }
    List<EventClassParticipantResult> participantResults =
        eventClassParticipantResultService.getParticipantResults(eventId, classId);

    return new EventClassResultResponse(event, eventClass, eventClassLegs, participantResults);
  }

  private void getWinsplitEventClassResults(int eventId, int classId) {
    TableDTO tableDTO = winsplitsTableService.getTable(eventId, classId);
    eventClassLegService.addEventClassLegs(eventId, classId, tableDTO.legs());
    eventClassParticipantResultService.addParticipantsResults(
        eventId, classId, tableDTO.participants());
  }
}
