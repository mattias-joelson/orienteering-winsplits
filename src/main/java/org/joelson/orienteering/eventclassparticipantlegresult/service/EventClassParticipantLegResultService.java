package org.joelson.orienteering.eventclassparticipantlegresult.service;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultEntity;
import org.joelson.orienteering.eventclassparticipantlegresult.repository.EventClassParticipantLegResultRepository;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.winsplits.dto.LegResultDTO;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class EventClassParticipantLegResultService {

  private final EventClassParticipantLegResultRepository legResultRepository;

  public List<EventClassParticipantLegResult> getLegResults(
      Integer eventId, Integer classId, Integer participantId) {
    List<EventClassParticipantLegResultEntity> legResults =
        legResultRepository.findByIdEventIdAndIdClassIdAndIdParticipantIdOrderByIdLegOrderAsc(
            eventId, classId, participantId);
    if (legResults == null) {
      throw new ElementNotFoundException(
          "Participant leg results not found.",
          Map.of("eventId", eventId, "classId", classId, "participantId", participantId));
    }
    return legResults.stream().map(EventClassParticipantLegResult::fromEntity).toList();
  }

  public void addLegResults(
      EventClassParticipantResultEntity participantResult, List<LegResultDTO> legResultDTOs) {
    for (int legOrder = 0; legOrder < legResultDTOs.size(); legOrder += 1) {
      addLegResult(participantResult, legOrder, legResultDTOs.get(legOrder));
    }
  }

  private void addLegResult(
      EventClassParticipantResultEntity participantResult,
      int legOrder,
      LegResultDTO legResultDTO) {
    EventClassParticipantLegResultEntity legResultEntity =
        new EventClassParticipantLegResultEntity(
            participantResult,
            legOrder,
            legResultDTO.estimatedLeg(),
            legResultDTO.legDuration(),
            legResultDTO.mistakeDuration(),
            legResultDTO.legPosition(),
            legResultDTO.legDifference(),
            legResultDTO.estimatedTotal(),
            legResultDTO.totalDuration(),
            legResultDTO.totalPosition(),
            legResultDTO.totalDifference());
    legResultRepository.save(legResultEntity);
  }
}
