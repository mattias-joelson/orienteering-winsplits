package org.joelson.orienteering.participant.dto;

import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.participant.entity.ParticipantEntity;

public record Participant(int id, String name, Integer clubId, String clubName) {

  public static Participant fromEntity(ParticipantEntity participant) {
    ClubEntity club = participant.getClub();
    if (club != null) {
      return new Participant(
          participant.getId(), participant.getName(), club.getId(), club.getName());
    } else {
      return new Participant(participant.getId(), participant.getName(), null, null);
    }
  }
}
