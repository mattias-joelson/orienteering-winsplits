package org.joelson.orienteering.event.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
@Table(name = "event")
public class EventEntity extends AuditableEntity {

  @Id
  @Column(updatable = false, nullable = false)
  Integer id;

  @Column(updatable = false, nullable = false)
  LocalDate date;

  @Column(updatable = false, nullable = false)
  String name;

  @ManyToMany
  @JoinTable(
      name = "event_organizer",
      joinColumns = @JoinColumn(name = "event_id"),
      inverseJoinColumns = @JoinColumn(name = "club_id"))
  private List<ClubEntity> organizer = new ArrayList<>();
}
