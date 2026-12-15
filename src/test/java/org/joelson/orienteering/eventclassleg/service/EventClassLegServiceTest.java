package org.joelson.orienteering.eventclassleg.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
import org.joelson.orienteering.eventclassleg.dto.EventClassLeg;
import org.joelson.orienteering.eventclassleg.entity.EventClassLegEntity;
import org.joelson.orienteering.eventclassleg.repository.EventClassLegRepository;
import org.joelson.orienteering.winsplits.dto.LegDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventClassLegServiceTest {

  @Mock private EventClassLegRepository legRepository;
  @Mock private EntityManager entityManager;

  private EventClassLegService legService;

  @BeforeEach
  void setUp() {
    legService = new EventClassLegService(legRepository, entityManager);
  }

  private static EventClassEntity createEventClassEntity(int eventId, int classId) {
    EventEntity event = new EventEntity(eventId, LocalDate.of(2026, 11, 21), "TMOK", List.of());
    return new EventClassEntity(event, classId, "D21");
  }

  @Test
  void getEventClassLegsReturnsMappedLegsWhenFound() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    List<EventClassLegEntity> entities =
        List.of(
            new EventClassLegEntity(eventClass, 0, 0, 44),
            new EventClassLegEntity(eventClass, 1, 44, 0));
    when(legRepository.findByIdEventIdAndIdClassIdOrderByIdLegOrderAsc(100, 9))
        .thenReturn(entities);

    List<EventClassLeg> result = legService.getEventClassLegs(100, 9);

    assertEquals(List.of(new EventClassLeg(0, 0, 44), new EventClassLeg(1, 44, 0)), result);
  }

  @Test
  void getEventClassLegsThrowsElementNotFoundExceptionWhenEmpty() {
    when(legRepository.findByIdEventIdAndIdClassIdOrderByIdLegOrderAsc(100, 9))
        .thenReturn(List.of());

    ElementNotFoundException ex =
        assertThrows(ElementNotFoundException.class, () -> legService.getEventClassLegs(100, 9));
    assertEquals("Event class legs not found.", ex.getMessage());
  }

  @Test
  void addEventClassLegsPersistsAllLegsWithOrder() {
    EventClassEntity eventClass = createEventClassEntity(100, 9);
    when(entityManager.getReference(EventClassEntity.class, new EventClassId(100, 9)))
        .thenReturn(eventClass);

    legService.addEventClassLegs(100, 9, List.of(new LegDTO(0, 44), new LegDTO(44, 0)));

    ArgumentCaptor<EventClassLegEntity> captor = ArgumentCaptor.forClass(EventClassLegEntity.class);
    verify(legRepository, times(2)).save(captor.capture());

    List<EventClassLegEntity> saved = captor.getAllValues();
    assertEquals(0, saved.get(0).getId().getLegOrder());
    assertEquals(0, saved.get(0).getStartControl());
    assertEquals(44, saved.get(0).getEndControl());
    assertEquals(1, saved.get(1).getId().getLegOrder());
    assertEquals(44, saved.get(1).getStartControl());
    assertEquals(0, saved.get(1).getEndControl());
  }
}
