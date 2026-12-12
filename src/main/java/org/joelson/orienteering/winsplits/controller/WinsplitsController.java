package org.joelson.orienteering.winsplits.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsEventsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/winsplits")
public class WinsplitsController {

  private final WinsplitsEventsService eventsService;

  @GetMapping(path = "/events")
  public List<EventDTO> getEvents() {
    return eventsService.getEvents();
  }
}
