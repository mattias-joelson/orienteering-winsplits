package org.joelson.orienteering.eventclassleg.service;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.joelson.orienteering.eventclassleg.dto.EventClassLeg;
import org.joelson.orienteering.eventclassleg.entity.EventClassLegEntity;
import org.joelson.orienteering.eventclassleg.repository.EventClassLegRepository;
import org.joelson.orienteering.winsplits.dto.LegDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class EventClassLegService {

  private final EventClassLegRepository eventClassLegRepository;
  private final EntityManager entityManager;

  public List<EventClassLeg> getEventClassLegs(int eventId, int classId) {
    List<EventClassLegEntity> legs =
        eventClassLegRepository.findByIdEventIdAndIdClassIdOrderByIdLegOrderAsc(eventId, classId);
    if (legs.isEmpty()) {
      throw new ElementNotFoundException(
          "Event class legs not found.", Map.of("eventId", eventId, "classId", classId));
    }
    return legs.stream().map(EventClassLeg::fromEntity).toList();
  }

  @Transactional
  public void addEventClassLegs(int eventId, int classId, List<LegDTO> legs) {
    EventClassEntity eventClass =
        entityManager.getReference(EventClassEntity.class, new EventClassId(eventId, classId));
    for (int i = 0; i < legs.size(); i += 1) {
      LegDTO legDTO = legs.get(i);
      EventClassLegEntity leg =
          new EventClassLegEntity(eventClass, i, legDTO.fromControl(), legDTO.toControl());
      eventClassLegRepository.save(leg);
    }
  }
}
