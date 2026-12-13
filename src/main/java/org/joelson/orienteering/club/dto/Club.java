package org.joelson.orienteering.club.dto;

import org.joelson.orienteering.club.entity.ClubEntity;

public record Club(int id, String name) {

  public static Club fromEntity(ClubEntity entity) {
    return new Club(entity.getId(), entity.getName());
  }
}
