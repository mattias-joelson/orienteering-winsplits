package org.joelson.orienteering.eventclassparticipantresult.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.joelson.orienteering.common.entity.AuditableEntity;
import org.joelson.orienteering.eventclass.entity.EventClassEntity;
import org.joelson.orienteering.eventclassparticipantresult.dto.EventClassParticipantStatus;
import org.joelson.orienteering.participant.entity.ParticipantEntity;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "event_class_participant_result")
public class EventClassParticipantResultEntity extends AuditableEntity {

  @EmbeddedId private EventClassParticipantResultId id;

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

  @MapsId("participantId")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "participant_id", nullable = false)
  private ParticipantEntity participant;

  @Enumerated(EnumType.ORDINAL)
  @Column(nullable = false)
  EventClassParticipantStatus status;

  @Column(nullable = true)
  Integer position;

  @Column(nullable = true)
  LocalTime startTime;

  @Column(nullable = true)
  Integer totalDuration;

  @Column(nullable = true)
  Integer totalDifference;

  public EventClassParticipantResultEntity(
      EventClassEntity eventClass,
      ParticipantEntity participant,
      EventClassParticipantStatus status,
      Integer position,
      LocalTime startTime,
      Integer totalDuration,
      Integer totalDifference) {
    this.id =
        new EventClassParticipantResultId(
            eventClass.getId().getEventId(), eventClass.getId().getClassId(), participant.getId());
    this.eventClass = eventClass;
    this.participant = participant;
    this.status = status;
    this.position = position;
    this.startTime = startTime;
    this.totalDuration = totalDuration;
    this.totalDifference = totalDifference;
  }
}
