package org.joelson.orienteering.winsplits.dto;

import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.winsplits.util.DateUtil;

public record ParticipantDTO(
    String name,
    String club,
    Integer position,
    LocalTime startTime,
    String finishTime,
    List<LegResultDTO> legResults) {

  public boolean ok() {
    return position != null;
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

  public boolean didNotStart() {
    return finishTime.equals("ej start");
  }

  public Integer totalDuration() {
    if (position != null) {
      return DateUtil.parseDuration(finishTime);
    }
    return legResults.isEmpty() ? null : legResults.getLast().totalDuration();
  }
}
