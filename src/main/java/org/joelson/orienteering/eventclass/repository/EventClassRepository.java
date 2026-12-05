package org.joelson.orienteering.eventclass.repository;

import java.util.List;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventClassRepository extends JpaRepository<EventClassEntity, EventClassId> {

  List<EventClassEntity> findAllByIdEventId(int eventId);
}
