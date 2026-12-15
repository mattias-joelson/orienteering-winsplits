package org.joelson.orienteering.eventclassparticipantlegresult.dto;

import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultEntity;

public record EventClassParticipantLegResult(
    int legOrder,
    boolean estimatedLeg,
    Integer legDuration,
    Integer mistakeDuration,
    Integer legPosition,
    Integer legDifference,
    boolean estimatedTotal,
    Integer totalDuration,
    Integer totalPosition,
    Integer totalDifference) {

  public static EventClassParticipantLegResult fromEntity(
      EventClassParticipantLegResultEntity entity) {
    return new EventClassParticipantLegResult(
        entity.getId().getLegOrder(),
        entity.isEstimatedLeg(),
        entity.getLegDuration(),
        entity.getMistakeDuration(),
        entity.getLegPosition(),
        entity.getLegDifference(),
        entity.isEstimatedTotal(),
        entity.getTotalDuration(),
        entity.getTotalPosition(),
        entity.getTotalDifference());
  }
}
