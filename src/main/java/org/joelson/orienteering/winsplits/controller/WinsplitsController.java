package org.joelson.orienteering.winsplits.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.dto.TableDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
import org.joelson.orienteering.winsplits.service.WinsplitsEventsService;
import org.joelson.orienteering.winsplits.service.WinsplitsTableService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "/winsplits")
public class WinsplitsController {

  private final WinsplitsEventsService eventsService;

  private final WinsplitsClassesService classesService;

  private final WinsplitsTableService tableService;

  @GetMapping(path = "/events")
  public List<EventDTO> getEvents() {
    return eventsService.getEvents();
  }

  @GetMapping(path = "/events/{databaseId}")
  public List<ClassDTO> getClasses(@PathVariable int databaseId) {
    return classesService.getClasses(databaseId);
  }

  @GetMapping(path = "/events/{databaseId}/{categoryId}")
  public TableDTO getTable(@PathVariable int databaseId, @PathVariable int categoryId) {
    return tableService.getTable(databaseId, categoryId);
  }
}
