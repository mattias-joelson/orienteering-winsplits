package org.joelson.orienteering.eventclassparticipantlegresult.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Duration;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.joelson.orienteering.common.entity.AuditableEntity;
import org.joelson.orienteering.eventclassparticipantresult.entity.EventClassParticipantResultEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "event_class_participant_leg_result")
public class EventClassParticipantLegResultEntity extends AuditableEntity {

  @EmbeddedId private EventClassParticipantLegResultId id;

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
        nullable = false),
    @JoinColumn(
        name = "participant_id",
        referencedColumnName = "participant_id",
        insertable = false,
        updatable = false,
        nullable = false)
  })
  private EventClassParticipantResultEntity participantResult;

  @Column(nullable = true)
  Duration legDuration;

  @Column(nullable = true)
  Duration mistakeDuration;

  @Column(nullable = true)
  Boolean estimatedLeg;

  @Column(nullable = true)
  Duration totalDuration;

  @Column(nullable = true)
  Boolean estimatedTotal;

  public EventClassParticipantLegResultEntity(
      EventClassParticipantResultEntity participantResult,
      int legOrder,
      Duration legDuration,
      Duration mistakeDuration,
      Boolean estimatedLeg,
      Duration totalDuration,
      Boolean estimatedTotal) {
    this.id =
        new EventClassParticipantLegResultId(
            participantResult.getId().getEventId(),
            participantResult.getId().getClassId(),
            participantResult.getId().getParticipantId(),
            legOrder);
    this.participantResult = participantResult;
    this.legDuration = legDuration;
    this.mistakeDuration = mistakeDuration;
    this.estimatedLeg = estimatedLeg;
    this.totalDuration = totalDuration;
    this.estimatedTotal = estimatedTotal;
  }
}
