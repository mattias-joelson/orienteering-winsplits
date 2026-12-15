package org.joelson.orienteering.eventclassresult.controller;

import lombok.AllArgsConstructor;
import org.joelson.orienteering.eventclassresult.dto.EventClassResultResponse;
import org.joelson.orienteering.eventclassresult.service.EventClassResultService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping(path = "/v1/event-class-results")
public class EventClassResultsController {

  private final EventClassResultService eventClassResultService;

  @GetMapping(path = "/{eventId}/{classId}")
  public EventClassResultResponse getEventClassResult(
      @PathVariable int eventId, @PathVariable int classId) {
    return eventClassResultService.getEventClassResult(eventId, classId);
  }
}
