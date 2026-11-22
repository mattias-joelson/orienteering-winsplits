package org.joelson.orienteering.winsplits.dto;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.winsplits.util.DateUtil;

public record ParticipantDTO(
    String name,
    String club,
    Integer placement,
    LocalTime startTime,
    String finishTime,
    List<LegResultDTO> legResults) {

  public boolean ok() {
    return placement != null;
  }

  public boolean mispunched() {
    return finishTime.equals("felst");
  }

  public boolean didNotFinish() {
    return finishTime.equals("utgått");
  }

  public boolean disqualified() {
    return finishTime.equals("diskv");
  }

  public Duration totalDurationOf() {
    if (placement != null) {
      return DateUtil.parseDuration(finishTime);
    }
    for (LegResultDTO legResultDTO : legResults.reversed()) {
      if (legResultDTO.totalDuration() != null) {
        return legResultDTO.totalDuration();
      }
    }
    return null;
  }
}
