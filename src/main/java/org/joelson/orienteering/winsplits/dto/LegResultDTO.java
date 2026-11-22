package org.joelson.orienteering.winsplits.dto;

import java.time.Duration;

public record LegResultDTO(
    Duration legDuration,
    Duration mistakeDuration,
    boolean estimatedLeg,
    Duration totalDuration,
    boolean estimatedTotal) {}
