package org.joelson.orienteering.eventclass.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclass.entity.EventClassId;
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
class EventClassRepositoryTest {

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @EntityScan(basePackageClasses = {EventClassEntity.class, EventEntity.class, ClubEntity.class})
  @EnableJpaRepositories(basePackageClasses = EventClassRepository.class)
  static class TestConfig {}

  @Autowired private TestEntityManager entityManager;

  @Autowired private EventClassRepository eventClassRepository;

  @Test
  void findAllByIdEventIdAndFindByIdWorkWithEmbeddedId() {
    EventEntity event1 = new EventEntity(100, LocalDate.of(2026, 10, 10), "25-manna", List.of());
    EventEntity event2 = new EventEntity(200, LocalDate.of(2026, 5, 2), "Tiomila", List.of());
    entityManager.persist(event1);
    entityManager.persist(event2);

    entityManager.persist(new EventClassEntity(event1, 1, "H21"));
    entityManager.persist(new EventClassEntity(event1, 2, "D21"));
    entityManager.persist(new EventClassEntity(event2, 1, "H21"));
    entityManager.flush();
    entityManager.clear();

    List<EventClassEntity> event1Classes = eventClassRepository.findAllByIdEventId(100);
    assertEquals(2, event1Classes.size());

    Optional<EventClassEntity> singleClass =
        eventClassRepository.findById(new EventClassId(100, 2));
    assertTrue(singleClass.isPresent());
    assertEquals("D21", singleClass.get().getName());
  }
}
