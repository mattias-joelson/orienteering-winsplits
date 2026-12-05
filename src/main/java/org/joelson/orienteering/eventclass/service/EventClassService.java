package org.joelson.orienteering.eventclass.service;

import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.event.service.EventService;
import org.joelson.orienteering.eventclass.dto.EventClass;
import org.joelson.orienteering.eventclass.dto.EventClassResponse;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.joelson.orienteering.eventclass.repository.EventClassRepository;
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class EventClassService {

  private final WinsplitsClassesService winsplitsClassesService;
  private final EventService eventService;
  private final EventClassRepository eventClassRepository;
  private final EntityManager entityManager;

  private List<EventClassEntity> getAllEventClassEntities(int eventId) {
    List<EventClassEntity> eventClassEntities = eventClassRepository.findAllByIdEventId(eventId);
    if (!eventClassEntities.isEmpty()) {
      return eventClassEntities;
    }

    List<ClassDTO> classDTOs = winsplitsClassesService.getClasses(eventId);
    if (!classDTOs.isEmpty()) {
      List<EventClassEntity> entities = new ArrayList<>();
      Event event = eventService.getEvent(eventId);
      for (ClassDTO classDTO : classDTOs) {
        entities.add(persistEventClass(event, classDTO));
      }
      return entities;
    }
    throw new ElementNotFoundException("Event classes not found.", Map.of("eventId", eventId));
  }

  @Transactional
  public EventClassResponse getEventClasses(int eventId) {
    Event event = eventService.getEvent(eventId);
    return EventClassResponse.fromEntities(event, getAllEventClassEntities(eventId));
  }

  private EventClassEntity getEventClassEntity(int eventId, int classId) {
    Optional<EventClassEntity> optionalEventClassEntity =
        eventClassRepository.findById(new EventClassId(eventId, classId));
    if (optionalEventClassEntity.isPresent()) {
      return optionalEventClassEntity.get();
    }
    List<EventClassEntity> eventClasses = getAllEventClassEntities(eventId);
    for (EventClassEntity eventClass : eventClasses) {
      if (eventClass.getId().getClassId() == classId) {
        return eventClass;
      }
    }
    throw new ElementNotFoundException(
        "Event class  not found.", Map.of("eventId", eventId, "classId", classId));
  }

  @Transactional
  public EventClassResponse getEventClass(int eventId, int classId) {
    Event event = eventService.getEvent(eventId);
    EventClassEntity eventClassEntity = getEventClassEntity(eventId, classId);
    return EventClassResponse.fromEntities(event, List.of(eventClassEntity));
  }

  @Transactional
  public EventClass getEventClassData(int eventId, int classId) {
    return EventClass.fromEntity(getEventClassEntity(eventId, classId));
  }

  private EventClassEntity persistEventClass(Event event, ClassDTO classDTO) {
    EventClassEntity entity =
        new EventClassEntity(
            entityManager.getReference(EventEntity.class, event.id()),
            classDTO.categoryId(),
            classDTO.name());
    return eventClassRepository.save(entity);
  }
}
