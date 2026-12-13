package org.joelson.orienteering.club.repository;

import java.util.Optional;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClubRepository extends JpaRepository<ClubEntity, Integer> {

  Optional<ClubEntity> findByName(String name);
}
