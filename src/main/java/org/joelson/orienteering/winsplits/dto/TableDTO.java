package org.joelson.orienteering.winsplits.dto;

import java.util.List;

public record TableDTO(List<LegDTO> legs, List<ParticipantDTO> participants) {}
