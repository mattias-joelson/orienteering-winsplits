package org.joelson.orienteering.eventclassparticipantlegresult.repository;

import java.util.List;
import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultEntity;
import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventClassParticipantLegResultRepository
    extends JpaRepository<EventClassParticipantLegResultEntity, EventClassParticipantLegResultId> {

  List<EventClassParticipantLegResultEntity>
      findByIdEventIdAndIdClassIdAndIdParticipantIdOrderByIdLegOrderAsc(
          Integer eventId, Integer classId, Integer participantId);
}
