package org.joelson.orienteering.eventclassparticipantlegresult.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclassparticipantlegresult.entity.EventClassParticipantLegResultEntity;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantStatus;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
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
class EventClassParticipantLegResultRepositoryTest {

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @EntityScan(
      basePackageClasses = {
        EventClassParticipantLegResultEntity.class,
        EventClassParticipantResultEntity.class,
        EventClassEntity.class,
        EventEntity.class,
        ParticipantEntity.class,
        ClubEntity.class
      })
  @EnableJpaRepositories(basePackageClasses = EventClassParticipantLegResultRepository.class)
  static class TestConfig {}

  @Autowired private TestEntityManager entityManager;

  @Autowired private EventClassParticipantLegResultRepository legResultRepository;

  @Test
  void findByEventClassAndParticipantReturnsOrderedLegResults() {
    EventEntity event = new EventEntity(100, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of());
    entityManager.persist(event);

    EventClassEntity eventClass = new EventClassEntity(event, 9, "D21");
    entityManager.persist(eventClass);

    ParticipantEntity runner1 = new ParticipantEntity();
    runner1.setName("Maria Gyllenspov");
    entityManager.persist(runner1);

    ParticipantEntity runner2 = new ParticipantEntity();
    runner2.setName("Tara Melander");
    entityManager.persist(runner2);

    EventClassParticipantResultEntity result1 =
        new EventClassParticipantResultEntity(
            eventClass, runner1, EventClassParticipantStatus.OK, 1, LocalTime.of(10, 54), 30, 0);
    EventClassParticipantResultEntity result2 =
        new EventClassParticipantResultEntity(
            eventClass, runner2, EventClassParticipantStatus.OK, 2, LocalTime.of(10, 56), 40, 10);
    entityManager.persist(result1);
    entityManager.persist(result2);

    // Persist leg results out of order to verify ORDER BY leg_order ASC
    entityManager.persist(
        new EventClassParticipantLegResultEntity(result1, 1, true, 14, 2, 1, 0, true, 30, 1, -2));
    entityManager.persist(
        new EventClassParticipantLegResultEntity(
            result1, 0, false, 16, null, 2, 1, false, 16, 2, 1));
    entityManager.persist(
        new EventClassParticipantLegResultEntity(
            result2, 0, false, 20, null, 3, 5, false, 20, 3, 5));
    entityManager.flush();
    entityManager.clear();

    List<EventClassParticipantLegResultEntity> runner1Legs =
        legResultRepository.findByIdEventIdAndIdClassIdAndIdParticipantIdOrderByIdLegOrderAsc(
            100, 9, runner1.getId());

    assertEquals(2, runner1Legs.size());
    assertEquals(0, runner1Legs.get(0).getId().getLegOrder());
    assertEquals(16, runner1Legs.get(0).getLegDuration());
    assertEquals(1, runner1Legs.get(1).getId().getLegOrder());
    assertTrue(runner1Legs.get(1).isEstimatedLeg());
    assertEquals(2, runner1Legs.get(1).getMistakeDuration());
  }
}
