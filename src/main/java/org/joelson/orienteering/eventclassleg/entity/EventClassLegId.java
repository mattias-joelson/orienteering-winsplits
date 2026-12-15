package org.joelson.orienteering.eventclassleg.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class EventClassLegId implements Serializable {

  @Column(name = "event_id", updatable = false, nullable = false)
  private Integer eventId;

  @Column(name = "class_id", updatable = false, nullable = false)
  private Integer classId;

  @Column(name = "leg_order", updatable = false, nullable = false)
  private Integer legOrder;
}
