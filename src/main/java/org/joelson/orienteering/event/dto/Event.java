package org.joelson.orienteering.event.dto;

import java.time.LocalDate;
import org.joelson.orienteering.event.entity.EventEntity;

public record Event(int id, LocalDate date, String name, String organizer) {

  public static Event fromEntity(EventEntity entity) {
    return new Event(entity.getId(), entity.getDate(), entity.getName(), entity.getOrganizer());
  }
}
