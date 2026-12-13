package org.joelson.orienteering.event.controller;

import java.util.List;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.service.EventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping(path = "/v1/events")
public class EventsController {

  private final EventService eventService;

  @GetMapping(path = "/{eventId}")
  public Event getEvent(@PathVariable int eventId) {
    return eventService.getEvent(eventId);
  }

  @GetMapping(path = "")
  public List<Event> getEvents() {
    return eventService.getEvents();
  }
}
