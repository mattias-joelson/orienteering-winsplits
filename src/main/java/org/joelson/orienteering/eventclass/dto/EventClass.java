package org.joelson.orienteering.eventclass.dto;

import org.joelson.orienteering.eventclass.entity.EventClassEntity;

public record EventClass(int classId, String name) {

  public static EventClass fromEntity(EventClassEntity entity) {
    return new EventClass(entity.getId().getClassId(), entity.getName());
  }
}
