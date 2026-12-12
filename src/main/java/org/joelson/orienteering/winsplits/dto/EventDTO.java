package org.joelson.orienteering.winsplits.dto;

import java.time.LocalDate;
import java.util.List;

public record EventDTO(
    LocalDate date, int databaseId, String name, List<String> organizer, int classes) {}
