package org.joelson.orienteering.eventclassparticipantresult.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.event.entity.EventEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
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
class EventClassParticipantResultRepositoryTest {

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @EntityScan(
      basePackageClasses = {
        EventClassParticipantResultEntity.class,
        EventClassEntity.class,
        EventEntity.class,
        ParticipantEntity.class,
        ClubEntity.class
      })
  @EnableJpaRepositories(basePackageClasses = EventClassParticipantResultRepository.class)
  static class TestConfig {}

  @Autowired private TestEntityManager entityManager;

  @Autowired private EventClassParticipantResultRepository participantResultRepository;

  @Test
  void findByIdEventIdAndIdClassIdReturnsOnlyResultsForSpecifiedEventAndClass() {
    EventEntity event = new EventEntity(100, LocalDate.of(2026, 11, 21), "TMOK Indoor", List.of());
    entityManager.persist(event);

    EventClassEntity class9 = new EventClassEntity(event, 9, "D21");
    EventClassEntity class10 = new EventClassEntity(event, 10, "H21");
    entityManager.persist(class9);
    entityManager.persist(class10);

    ParticipantEntity runner1 = new ParticipantEntity();
    runner1.setName("Maria Gyllenspov");
    entityManager.persist(runner1);

    ParticipantEntity runner2 = new ParticipantEntity();
    runner2.setName("Sara Helander");
    entityManager.persist(runner2);

    entityManager.persist(
        new EventClassParticipantResultEntity(
            class9, runner1, EventClassParticipantStatus.OK, 1, LocalTime.of(10, 54), 451, 0));
    entityManager.persist(
        new EventClassParticipantResultEntity(
            class9,
            runner2,
            EventClassParticipantStatus.MISPUNCHED,
            null,
            LocalTime.of(11, 10),
            null,
            null));
    entityManager.persist(
        new EventClassParticipantResultEntity(
            class10, runner1, EventClassParticipantStatus.OK, 1, LocalTime.of(11, 30), 400, 0));
    entityManager.flush();
    entityManager.clear();

    List<EventClassParticipantResultEntity> results =
        participantResultRepository.findByIdEventIdAndIdClassId(100, 9);

    assertEquals(2, results.size());
  }
}
