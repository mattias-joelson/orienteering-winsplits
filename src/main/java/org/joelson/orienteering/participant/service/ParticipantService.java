package org.joelson.orienteering.participant.service;

import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.joelson.orienteering.club.dto.Club;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.club.service.ClubService;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.participant.dto.Participant;
import org.joelson.orienteering.participant.entity.ParticipantEntity;
import org.joelson.orienteering.participant.repository.ParticipantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class ParticipantService {

  private final ClubService clubService;
  private final ParticipantRepository participantRepository;
  private final EntityManager entityManager;

  @Transactional
  public Participant getOrCreate(String name, String clubName) {
    ParticipantEntity participant;
    if (clubName != null) {
      participant =
          participantRepository
              .findByNameAndClub_Name(name, clubName)
              .orElseGet(() -> persistParticipant(name, clubName));
    } else {
      participant =
          participantRepository
              .findByNameAndClubIsNull(name)
              .orElseGet(() -> persistParticipant(name));
    }
    return Participant.fromEntity(participant);
  }

  private ParticipantEntity persistParticipant(String name) {
    ParticipantEntity participant = new ParticipantEntity();
    participant.setName(name);
    return participantRepository.save(participant);
  }

  private ParticipantEntity persistParticipant(String name, String clubName) {
    Club club = clubService.getOrCreate(clubName);

    ParticipantEntity participant = new ParticipantEntity();
    participant.setName(name);
    participant.setClub(entityManager.getReference(ClubEntity.class, club.id()));
    return participantRepository.save(participant);
  }

  public Participant getById(int participantId) {
    return participantRepository
        .findById(participantId)
        .map(Participant::fromEntity)
        .orElseThrow(() ->
            new ElementNotFoundException(
                "Participant not found.", Map.of("participantId", participantId)));
  }

  public Collection<Participant> getAllByIds(Set<Integer> participantIds) {
    List<ParticipantEntity> participants = participantRepository.findAllById(participantIds);
    if (participants.size() != participantIds.size()) {
      throw new ElementNotFoundException(
          "All participants not found.", Map.of("participantIds", participantIds));
    }
    return participants.stream().map(Participant::fromEntity).toList();
  }
}
