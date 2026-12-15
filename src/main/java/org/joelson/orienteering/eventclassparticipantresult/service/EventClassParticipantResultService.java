package org.joelson.orienteering.eventclassparticipantresult.service;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.joelson.orienteering.eventclassparticipantlegresult.dto.EventClassParticipantLegResult;
import org.joelson.orienteering.eventclassparticipantlegresult.service.EventClassParticipantLegResultService;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantResult;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantStatus;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultId;
import org.joelson.orienteering.eventclassparticipantresult.repository.EventClassParticipantResultRepository;
import org.joelson.orienteering.participant.dto.Participant;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
import org.joelson.orienteering.participant.service.ParticipantService;
import org.joelson.orienteering.winsplits.dto.ParticipantDTO;
import org.joelson.orienteering.winsplits.util.DateUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class EventClassParticipantResultService {

  private final EventClassParticipantResultRepository participantResultRepository;
  private final EventClassParticipantLegResultService participantLegResultService;
  private final ParticipantService participantService;
  private final EntityManager entityManager;

  public List<EventClassParticipantResult> getParticipantResults(int eventId, int classId) {
    List<EventClassParticipantResultEntity> participantResults =
        participantResultRepository.findByIdEventIdAndIdClassId(eventId, classId);
    if (participantResults.isEmpty()) {
      throw new ElementNotFoundException(
          "Event class participant results not found.",
          Map.of("eventId", eventId, "classId", classId));
    }
    return participantResults.stream()
        .sorted(
            EventClassParticipantResultService
                ::compareParticipantResultEntityByStatusThenTotalDuration)
        .map(this::toEventClassParticipantResult)
        .toList();
  }

  private EventClassParticipantResult toEventClassParticipantResult(
      EventClassParticipantResultEntity participantResult) {
    EventClassParticipantResultId id = participantResult.getId();
    Participant participant = participantService.getById(id.getParticipantId());
    List<EventClassParticipantLegResult> legResults =
        participantLegResultService.getLegResults(
            id.getEventId(), id.getClassId(), id.getParticipantId());
    return EventClassParticipantResult.fromEntity(participant, participantResult, legResults);
  }

  private static int compareParticipantResultEntityByStatusThenTotalDuration(
      EventClassParticipantResultEntity result1, EventClassParticipantResultEntity result2) {
    int resultOrdinal1 = result1.getStatus().ordinal();
    int resultOrdinal2 = result2.getStatus().ordinal();
    if (resultOrdinal1 != resultOrdinal2) {
      return resultOrdinal1 - resultOrdinal2;
    }
    Integer totalDuration1 = result1.getTotalDuration();
    Integer totalDuration2 = result2.getTotalDuration();
    if (totalDuration1 == null) {
      return (totalDuration2 == null) ? 0 : 1;
    }
    if (totalDuration2 == null) {
      return -1;
    }
    return totalDuration1.compareTo(totalDuration2);
  }

  @Transactional
  public void addParticipantsResults(int eventId, int classId, List<ParticipantDTO> participants) {
    EventClassEntity eventClass =
        entityManager.getReference(EventClassEntity.class, new EventClassId(eventId, classId));
    Integer lowestTotalTime = getLowestTotalTime(participants);
    participants.forEach(
        participantDTO -> addParticipantResult(eventClass, participantDTO, lowestTotalTime));
  }

  private static Integer getLowestTotalTime(List<ParticipantDTO> participants) {
    if (!participants.isEmpty()) {
      ParticipantDTO firstParticipant = participants.getFirst();
      if (firstParticipant.ok()) {
        return DateUtil.parseDuration(firstParticipant.finishTime());
      }
    }
    return null;
  }

  private void addParticipantResult(
      EventClassEntity eventClass, ParticipantDTO participantDTO, Integer lowestTotalTime) {
    Participant participant =
        participantService.getOrCreate(participantDTO.name(), participantDTO.club());
    ParticipantEntity participantEntity =
        entityManager.getReference(ParticipantEntity.class, participant.id());
    Integer totalDuration = participantDTO.totalDuration();
    Integer totalDifference =
        (totalDuration != null && lowestTotalTime != null) ? totalDuration - lowestTotalTime : null;
    EventClassParticipantResultEntity participantResult =
        participantResultRepository.save(
            new EventClassParticipantResultEntity(
                eventClass,
                participantEntity,
                statusOf(participantDTO),
                participantDTO.position(),
                participantDTO.startTime(),
                totalDuration,
                totalDifference));
    participantLegResultService.addLegResults(participantResult, participantDTO.legResults());
  }

  private EventClassParticipantStatus statusOf(ParticipantDTO participantDTO) {
    if (participantDTO.ok()) {
      return EventClassParticipantStatus.OK;
    }
    if (participantDTO.mispunched()) {
      return EventClassParticipantStatus.MISPUNCHED;
    }
    if (participantDTO.didNotFinish()) {
      return EventClassParticipantStatus.DID_NOT_FINISH;
    }
    if (participantDTO.disqualified()) {
      return EventClassParticipantStatus.DISQUALIFIED;
    }
    if (participantDTO.didNotStart()) {
      return EventClassParticipantStatus.DID_NOT_START;
    }
    throw new IllegalArgumentException("Unknown state " + participantDTO.finishTime());
  }
}
