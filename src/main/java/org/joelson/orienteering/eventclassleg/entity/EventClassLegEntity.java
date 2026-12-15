package org.joelson.orienteering.eventclassleg.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.joelson.orienteering.common.entity.AuditableEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "event_class_leg")
public class EventClassLegEntity extends AuditableEntity {

  public static final int START_OR_FINISH_CONTROL = 0;

  @EmbeddedId private EventClassLegId id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumns({
    @JoinColumn(
        name = "event_id",
        referencedColumnName = "event_id",
        insertable = false,
        updatable = false,
        nullable = false),
    @JoinColumn(
        name = "class_id",
        referencedColumnName = "class_id",
        insertable = false,
        updatable = false,
        nullable = false)
  })
  private EventClassEntity eventClass;

  @Column(name = "start_control", updatable = false, nullable = false)
  private int startControl;

  @Column(name = "end_control", updatable = false, nullable = false)
  private int endControl;

  public EventClassLegEntity(
      EventClassEntity eventClass, int legOrder, int startControl, int endControl) {
    this.id =
        new EventClassLegId(
            eventClass.getId().getEventId(), eventClass.getId().getClassId(), legOrder);
    this.eventClass = eventClass;
    this.startControl = startControl;
    this.endControl = endControl;
  }
}
