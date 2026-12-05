package org.joelson.orienteering.eventclass.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.joelson.orienteering.common.entity.AuditableEntity;
import org.joelson.orienteering.event.entity.EventEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "event_class")
public class EventClassEntity extends AuditableEntity {

  @EmbeddedId private EventClassId id;

  @MapsId("eventId")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "event_id", updatable = false, nullable = false)
  private EventEntity event;

  @Column(updatable = false, nullable = false)
  private String name;

  public EventClassEntity(EventEntity event, int classId, String name) {
    this.id = new EventClassId(event.getId(), classId);
    this.event = event;
    this.name = name;
  }
}
