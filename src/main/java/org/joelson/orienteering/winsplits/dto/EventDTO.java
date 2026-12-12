package org.joelson.orienteering.winsplits.dto;

import java.time.LocalDate;

public record EventDTO(
    LocalDate date, int databaseId, String name, String organizer, int classes) {}
