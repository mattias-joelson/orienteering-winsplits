package org.joelson.orienteering.eventclassleg.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclassleg.entity.EventClassLegEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@DataJpaTest(
    properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.test.database.replace=any"})
class EventClassLegRepositoryTest {

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @EntityScan(
      basePackageClasses = {
        EventClassLegEntity.class,
        EventClassEntity.class,
        EventEntity.class,
        ClubEntity.class
      })
  @EnableJpaRepositories(basePackageClasses = EventClassLegRepository.class)
  static class TestConfig {}

  @Autowired private TestEntityManager entityManager;

  @Autowired private EventClassLegRepository legRepository;

  @Test
  void findByIdEventIdAndIdClassIdOrderByIdLegOrderAscReturnsOrderedLegsForSpecificClass() {
    EventEntity event = new EventEntity(100, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of());
    entityManager.persist(event);

    EventClassEntity class9 = new EventClassEntity(event, 9, "D21");
    EventClassEntity class10 = new EventClassEntity(event, 10, "H21");
    entityManager.persist(class9);
    entityManager.persist(class10);

    // Persist legs out of order to verify ORDER BY leg_order ASC
    entityManager.persist(new EventClassLegEntity(class9, 2, 36, 0));
    entityManager.persist(new EventClassLegEntity(class9, 0, 0, 44));
    entityManager.persist(new EventClassLegEntity(class9, 1, 44, 36));
    entityManager.persist(new EventClassLegEntity(class10, 0, 0, 50));
    entityManager.flush();
    entityManager.clear();

    List<EventClassLegEntity> legs =
        legRepository.findByIdEventIdAndIdClassIdOrderByIdLegOrderAsc(100, 9);

    assertEquals(3, legs.size());
    assertEquals(0, legs.get(0).getId().getLegOrder());
    assertEquals(44, legs.get(0).getEndControl());
    assertEquals(1, legs.get(1).getId().getLegOrder());
    assertEquals(36, legs.get(1).getEndControl());
    assertEquals(2, legs.get(2).getId().getLegOrder());
    assertEquals(0, legs.get(2).getEndControl());
  }
}
