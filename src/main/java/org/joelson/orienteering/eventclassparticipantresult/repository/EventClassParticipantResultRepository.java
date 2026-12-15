package org.joelson.orienteering.eventclassparticipantresult.repository;

import java.util.List;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventClassParticipantResultRepository
    extends JpaRepository<EventClassParticipantResultEntity, EventClassParticipantResultId> {

  List<EventClassParticipantResultEntity> findByIdEventIdAndIdClassId(
      Integer eventId, Integer classId);
}
