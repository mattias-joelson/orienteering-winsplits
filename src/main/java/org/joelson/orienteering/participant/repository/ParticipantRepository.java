package org.joelson.orienteering.participant.repository;

import java.util.Optional;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantRepository extends JpaRepository<ParticipantEntity, Integer> {

  Optional<ParticipantEntity> findByNameAndClub_Name(String name, String clubName);

  Optional<ParticipantEntity> findByNameAndClubIsNull(String name);
}
