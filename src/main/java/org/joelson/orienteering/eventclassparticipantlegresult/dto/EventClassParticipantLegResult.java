package org.joelson.orienteering.eventclassparticipantlegresult.dto;

import java.time.Duration;
import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultEntity;

public record EventClassParticipantLegResult(
    int legOrder,
    Duration legDuration,
    Duration mistakeDuration,
    Boolean estimatedLeg,
    Duration totalDuration,
    Boolean estimatedTotal) {

  public static EventClassParticipantLegResult fromEntity(
      EventClassParticipantLegResultEntity entity) {
    return new EventClassParticipantLegResult(
        entity.getId().getLegOrder(),
        entity.getLegDuration(),
        entity.getMistakeDuration(),
        entity.getEstimatedLeg(),
        entity.getTotalDuration(),
        entity.getEstimatedTotal());
  }
}
