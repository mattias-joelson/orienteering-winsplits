package org.joelson.orienteering.event.dto;

import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.event.entity.EventEntity;

public record Event(int id, LocalDate date, String name, List<String> organizer) {

  public static Event fromEntity(EventEntity entity) {
    List<String> organizerNames = entity.getOrganizer().stream().map(ClubEntity::getName).toList();
    return new Event(entity.getId(), entity.getDate(), entity.getName(), organizerNames);
  }
}
