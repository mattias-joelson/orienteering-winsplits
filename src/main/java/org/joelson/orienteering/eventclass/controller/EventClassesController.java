package org.joelson.orienteering.eventclass.controller;

import lombok.AllArgsConstructor;
import org.joelson.orienteering.eventclass.dto.EventClassResponse;
import org.joelson.orienteering.eventclass.service.EventClassService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping(path = "/v1/event-classes")
public class EventClassesController {

  private final EventClassService eventClassService;

  @GetMapping(path = "/{eventId}")
  public EventClassResponse getEventClasses(@PathVariable int eventId) {
    return eventClassService.getEventClasses(eventId);
  }

  @GetMapping(path = "/{eventId}/{classId}")
  public EventClassResponse getEventClass(@PathVariable int eventId, @PathVariable int classId) {
    return eventClassService.getEventClass(eventId, classId);
  }
}
