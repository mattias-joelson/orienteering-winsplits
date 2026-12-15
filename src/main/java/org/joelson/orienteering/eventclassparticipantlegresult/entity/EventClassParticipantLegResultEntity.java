package org.joelson.orienteering.eventclassparticipantlegresult.entity;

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

  @Column(nullable = false)
  boolean estimatedLeg;

  @Column(nullable = true)
  Integer legDuration;

  @Column(nullable = true)
  Integer mistakeDuration;

  @Column(nullable = true)
  Integer legPosition;

  @Column(nullable = true)
  Integer legDifference;

  @Column(nullable = false)
  boolean estimatedTotal;

  @Column(nullable = true)
  Integer totalDuration;

  @Column(nullable = true)
  Integer totalPosition;

  @Column(nullable = true)
  Integer totalDifference;

  public EventClassParticipantLegResultEntity(
      EventClassParticipantResultEntity participantResult,
      int legOrder,
      boolean estimatedLeg,
      Integer legDuration,
      Integer mistakeDuration,
      Integer legPosition,
      Integer legDifference,
      boolean estimatedTotal,
      Integer totalDuration,
      Integer totalPosition,
      Integer totalDifference) {
    this.id =
        new EventClassParticipantLegResultId(
            participantResult.getId().getEventId(),
            participantResult.getId().getClassId(),
            participantResult.getId().getParticipantId(),
            legOrder);
    this.participantResult = participantResult;
    this.estimatedLeg = estimatedLeg;
    this.legDuration = legDuration;
    this.mistakeDuration = mistakeDuration;
    this.legPosition = legPosition;
    this.legDifference = legDifference;
    this.estimatedTotal = estimatedTotal;
    this.totalDuration = totalDuration;
    this.totalPosition = totalPosition;
    this.totalDifference = totalDifference;
  }
}
