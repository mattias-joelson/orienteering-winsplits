package org.joelson.orienteering.eventclassparticipantresult.dto;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.participant.dto.Participant;

public record EventClassParticipantResult(
    int participantId,
    String name,
    int clubId,
    String club,
    String status,
    Integer position,
    LocalTime startTime,
    Integer totalDuration,
    Integer totalDifference,
    Integer totalMistakeDuration,
    List<EventClassParticipantLegResult> legResults) {

  public static EventClassParticipantResult fromEntity(
      Participant participant,
      EventClassParticipantResultEntity entity,
      List<EventClassParticipantLegResult> legResults) {
    Integer totalMistakeDuration =
        legResults.stream()
            .map(EventClassParticipantLegResult::mistakeDuration)
            .filter(Objects::nonNull)
            .map(Number::intValue)
            .reduce(Integer::sum)
            .orElse(null);
    return new EventClassParticipantResult(
        participant.id(),
        participant.name(),
        participant.clubId(),
        participant.clubName(),
        entity.getStatus().getStatusString(),
        entity.getPosition(),
        entity.getStartTime(),
        entity.getTotalDuration(),
        entity.getTotalDifference(),
        totalMistakeDuration,
        legResults);
  }
}
