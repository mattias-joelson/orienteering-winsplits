package org.joelson.orienteering.event.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.dto.Event;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.event.repository.EventRepository;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.service.WinsplitsClassesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class EventService {

  private final WinsplitsClassesService winsplitsClassesService;
  private final EventRepository eventRepository;

  public List<Event> getEvents() {
    List<EventEntity> eventEntities = eventRepository.findAll();
    return eventEntities.stream().map(Event::fromEntity).toList();
  }

  @Transactional
  public Event getEvent(int eventId) {
    Optional<EventEntity> optionalEvent = eventRepository.findById(eventId);
    if (optionalEvent.isPresent()) {
      return Event.fromEntity(optionalEvent.get());
    }

    EventDTO winEvent = winsplitsClassesService.getEventData(eventId);
    if (winEvent != null) {
      EventEntity eventEntity = persistEvent(winEvent);
      return Event.fromEntity(eventEntity);
    }
    throw new ElementNotFoundException("Event not found.", Map.of("eventId", eventId));
  }

  private EventEntity persistEvent(EventDTO winEvent) {
    EventEntity eventEntity =
        new EventEntity(
            winEvent.databaseId(), winEvent.date(), winEvent.name(), winEvent.organizer());
    return eventRepository.save(eventEntity);
  }
}
