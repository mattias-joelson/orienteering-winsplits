package org.joelson.orienteering.club.service;

import lombok.AllArgsConstructor;
import org.joelson.orienteering.club.dto.Club;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.club.repository.ClubRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class ClubService {

  private final ClubRepository clubRepository;

  @Transactional
  public Club getOrCreate(String name) {
    ClubEntity club = clubRepository.findByName(name).orElseGet(() -> persistClub(name));
    return Club.fromEntity(club);
  }

  private ClubEntity persistClub(String name) {
    ClubEntity club = new ClubEntity();
    club.setName(name);
    return clubRepository.save(club);
  }
}
