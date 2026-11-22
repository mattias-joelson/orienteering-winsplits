package org.joelson.orienteering.winsplits.dto;

public record LegResultDTO(
    boolean estimatedLeg,
    Integer legDuration,
    Integer mistakeDuration,
    Integer legPosition,
    Integer legDifference,
    boolean estimatedTotal,
    Integer totalDuration,
    Integer totalPosition,
    Integer totalDifference) {}
