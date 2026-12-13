package org.joelson.orienteering.club.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.joelson.orienteering.common.entity.AuditableEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "club")
public class ClubEntity extends AuditableEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "club_sequence_generator")
  @SequenceGenerator(
      name = "club_sequence_generator",
      sequenceName = "club_id_sequence",
      allocationSize = 1)
  @Column(updatable = false, nullable = false)
  private Integer id;

  @Column(nullable = false)
  private String name;
}
