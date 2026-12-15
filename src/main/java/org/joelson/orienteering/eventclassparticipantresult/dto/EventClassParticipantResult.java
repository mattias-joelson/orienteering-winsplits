package org.joelson.orienteering.eventclassparticipantresult.dto;

import java.time.Duration;
import java.util.List;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.participant.dto.Participant;

public record EventClassParticipantResult(
    String name,
    String club,
    String status,
    Integer placement,
    Duration totalTime,
    List<EventClassParticipantLegResult> legResults) {

  public static EventClassParticipantResult fromEntity(
      Participant participant,
      EventClassParticipantResultEntity entity,
      List<EventClassParticipantLegResult> legResults) {
    return new EventClassParticipantResult(
        participant.name(),
        participant.clubName(),
        entity.getStatus().getStatusString(),
        entity.getPlacement(),
        entity.getTotalDuration(),
        legResults);
  }
}
