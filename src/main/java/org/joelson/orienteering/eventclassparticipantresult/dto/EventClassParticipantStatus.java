package org.joelson.orienteering.eventclassparticipantresult.dto;

public enum EventClassParticipantStatus {
  OK("OK"),
  MISPUNCHED("MP"),
  DID_NOT_FINISH("DNF"),
  DISQUALIFIED("DSQ");

  private final String statusString;

  EventClassParticipantStatus(String statusString) {
    this.statusString = statusString;
  }

  public String getStatusString() {
    return statusString;
  }
}
