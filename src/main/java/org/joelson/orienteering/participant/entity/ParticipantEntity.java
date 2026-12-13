package org.joelson.orienteering.participant.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.joelson.orienteering.club.entity.ClubEntity;
import org.joelson.orienteering.common.entity.AuditableEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "participant")
public class ParticipantEntity extends AuditableEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "participant_sequence_generator")
  @SequenceGenerator(
      name = "participant_sequence_generator",
      sequenceName = "participant_id_sequence",
      allocationSize = 1)
  @Column(updatable = false, nullable = false)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = true)
  @JoinColumn(name = "club_id", updatable = false, nullable = true)
  private ClubEntity club;

  @Column(updatable = false, nullable = false)
  private String name;
}
