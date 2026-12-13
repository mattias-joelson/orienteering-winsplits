package org.joelson.orienteering.participant.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.joelson.orienteering.club.entity.ClubEntity;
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
class ParticipantRepositoryTest {

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @EntityScan(basePackageClasses = {ParticipantEntity.class, ClubEntity.class})
  @EnableJpaRepositories(basePackageClasses = ParticipantRepository.class)
  static class TestConfig {}

  @Autowired private TestEntityManager entityManager;

  @Autowired private ParticipantRepository participantRepository;

  @Test
  void findByNameAndClubNameFindsMatchingParticipant() {
    ClubEntity club = new ClubEntity();
    club.setName("Onsala OK");
    ClubEntity savedClub = entityManager.persistAndFlush(club);

    ParticipantEntity participant = new ParticipantEntity();
    participant.setName("Maria Gyllenspov");
    participant.setClub(savedClub);
    entityManager.persistAndFlush(participant);
    entityManager.clear();

    Optional<ParticipantEntity> found =
        participantRepository.findByNameAndClub_Name("Maria Gyllenspov", "Onsala OK");
    Optional<ParticipantEntity> wrongClub =
        participantRepository.findByNameAndClub_Name("Maria Gyllenspov", "Snättringe OK");

    assertTrue(found.isPresent());
    assertEquals("Maria Gyllenspov", found.get().getName());
    assertEquals("Onsala OK", found.get().getClub().getName());
    assertTrue(wrongClub.isEmpty());
  }

  @Test
  void findByNameAndClubIsNullFindsOnlyClublessParticipant() {
    ClubEntity club = new ClubEntity();
    club.setName("Onsala OK");
    ClubEntity savedClub = entityManager.persistAndFlush(club);

    ParticipantEntity withClub = new ParticipantEntity();
    withClub.setName("Test Löpare");
    withClub.setClub(savedClub);
    entityManager.persistAndFlush(withClub);

    ParticipantEntity withoutClub = new ParticipantEntity();
    withoutClub.setName("Test Löpare");
    withoutClub.setClub(null);
    entityManager.persistAndFlush(withoutClub);
    entityManager.clear();

    Optional<ParticipantEntity> found =
        participantRepository.findByNameAndClubIsNull("Test Löpare");

    assertTrue(found.isPresent());
    assertEquals(withoutClub.getId(), found.get().getId());
    assertNull(found.get().getClub());
  }
}
