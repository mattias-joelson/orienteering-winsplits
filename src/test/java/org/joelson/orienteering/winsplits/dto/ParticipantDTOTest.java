package org.joelson.orienteering.winsplits.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ParticipantDTOTest {

  @Test
  void okParticipantReturnsTrueForOkAndFalseForStatuses() {
    List<LegResultDTO> legs =
        List.of(
            new LegResultDTO(false, 16, null, 2, 1, false, 16, 2, 1),
            new LegResultDTO(false, 14, null, 1, 0, false, 30, 1, -2));
    ParticipantDTO participant =
        new ParticipantDTO(
            "Maria Gyllenspov", "Onsala OK", 1, LocalTime.of(10, 54, 0), "0.30", legs);

    assertTrue(participant.ok());
    assertFalse(participant.mispunched());
    assertFalse(participant.didNotFinish());
    assertFalse(participant.disqualified());
    assertEquals(30, participant.totalDuration());
  }

  @Test
  void participantWithoutPositionButWithLegResultsReturnsLastLegTotalDuration() {
    List<LegResultDTO> legs =
        List.of(
            new LegResultDTO(false, 22, null, 13, 7, false, 22, 13, 7),
            new LegResultDTO(false, 129, 39, 37, 92, false, 1447, null, null));
    ParticipantDTO participant =
        new ParticipantDTO(
            "Tara Melander", "Dommarnas OK", null, LocalTime.of(11, 10, 0), "felst", legs);

    assertFalse(participant.ok());
    assertTrue(participant.mispunched());
    assertEquals(1447, participant.totalDuration());
  }

  @Test
  void mispunchedParticipantReturnsMispunchedTrueAndNullTotalDuration() {
    ParticipantDTO participant =
        new ParticipantDTO(
            "Tara Melander", "Dommarnas OK", null, LocalTime.of(11, 10, 0), "felst", List.of());

    assertFalse(participant.ok());
    assertTrue(participant.mispunched());
    assertFalse(participant.didNotFinish());
    assertFalse(participant.disqualified());
    assertNull(participant.totalDuration());
  }

  @Test
  void didNotFinishParticipantReturnsDidNotFinishTrue() {
    ParticipantDTO participant =
        new ParticipantDTO(
            "Lucia Maria Stolt",
            "OK Skogshjortarna",
            null,
            LocalTime.of(11, 22, 0),
            "utgått",
            List.of());

    assertFalse(participant.ok());
    assertFalse(participant.mispunched());
    assertTrue(participant.didNotFinish());
    assertFalse(participant.disqualified());
    assertNull(participant.totalDuration());
  }

  @Test
  void disqualifiedParticipantReturnsDisqualifiedTrue() {
    ParticipantDTO participant =
        new ParticipantDTO(
            "Kia Ylvander", "Markus OK", null, LocalTime.of(11, 32, 0), "diskv", List.of());

    assertFalse(participant.ok());
    assertFalse(participant.mispunched());
    assertFalse(participant.didNotFinish());
    assertTrue(participant.disqualified());
    assertNull(participant.totalDuration());
  }

  @Test
  void didNotStartParticipantReturnsDidNotStartTrue() {
    ParticipantDTO participant =
        new ParticipantDTO("Test Löpare", "Test OK", null, null, "ej start", List.of());

    assertFalse(participant.ok());
    assertFalse(participant.mispunched());
    assertFalse(participant.didNotFinish());
    assertFalse(participant.disqualified());
    assertTrue(participant.didNotStart());
    assertNull(participant.totalDuration());
  }
}
