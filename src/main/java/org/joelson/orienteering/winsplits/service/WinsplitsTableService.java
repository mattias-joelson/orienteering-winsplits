package org.joelson.orienteering.winsplits.service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.winsplits.dto.LegDTO;
import org.joelson.orienteering.winsplits.dto.LegResultDTO;
import org.joelson.orienteering.winsplits.dto.ParticipantDTO;
import org.joelson.orienteering.winsplits.dto.TableDTO;
import org.joelson.orienteering.winsplits.util.DateUtil;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class WinsplitsTableService {

  private static final String MISTAKE_TIME = "Bommad tid: ";
  private static final String ESTIMATED_TIME = "Uppskattad tid";

  private final WinsplitsSessionService sessionService;

  public TableDTO getTable(int databaseId, int categoryId) {
    Document document = sessionService.getTableDocument(databaseId, categoryId);
    Element table = document.getElementsByTag("table").first();
    if (table == null || table.childrenSize() == 0) {
      throw new ElementNotFoundException(
          "Winsplits event and class not found.",
          Map.of("databaseId", databaseId, "categoryId", categoryId));
    }
    Element tbody = table.child(0);

    List<LegDTO> legs = parseLegs(tbody.child(1));
    List<ParticipantDTO> participants = new ArrayList<>();
    for (int row = 2; row < tbody.childrenSize(); row += 2) {
      participants.add(parseParticipant(tbody.child(row), tbody.child(row + 1)));
    }
    return new TableDTO(legs, participants);
  }

  private List<LegDTO> parseLegs(Element controlRow) {
    List<Integer> controlNumbers = new ArrayList<>();
    for (int leg = 1; leg < controlRow.childrenSize() - 2; leg += 1) {
      String legText = controlRow.child(leg).text();
      int startParenthesis = legText.lastIndexOf('(');
      int endParenthesis = legText.lastIndexOf(')');
      int controlNumber = Integer.parseInt(legText.substring(startParenthesis + 1, endParenthesis));
      controlNumbers.add(controlNumber);
    }
    List<LegDTO> legs = new ArrayList<>(controlNumbers.size() + 1);
    legs.add(new LegDTO(LegDTO.START_OR_FINISH_CONTROL, controlNumbers.getFirst()));
    for (int control = 1; control < controlNumbers.size(); control += 1) {
      legs.add(new LegDTO(legs.getLast().toControl(), controlNumbers.get(control)));
    }
    legs.add(new LegDTO(controlNumbers.getLast(), LegDTO.START_OR_FINISH_CONTROL));
    return legs;
  }

  private ParticipantDTO parseParticipant(Element row0, Element row1) {
    String placementString = row0.child(0).text();
    Integer placement = (!placementString.isEmpty()) ? Integer.valueOf(placementString) : null;
    String name = row0.child(1).text();
    LocalTime startTime = DateUtil.parseLocalTime(row0.child(2).text());
    String finishTime = row0.child(3).text();
    String club = row1.child(0).text();
    List<LegResultDTO> legResults = new ArrayList<>();
    for (int column = 5; column < row0.childrenSize(); column += 2) {
      String durationString = row0.child(column).text();
      if (durationString.equals(name)) {
        break;
      }
      AnalysisContent analysisContent0 = parseAnalysisContent(row0.child(column));
      String totalDurationString = row1.child(column - 4).text();
      AnalysisContent analysisContent1 = parseAnalysisContent(row1.child(column - 4));
      legResults.add(
          new LegResultDTO(
              DateUtil.parseDuration(durationString),
              analysisContent0.bomDuration,
              analysisContent0.estimated,
              DateUtil.parseDuration(totalDurationString),
              analysisContent1.estimated));
    }
    return new ParticipantDTO(name, club, placement, startTime, finishTime, legResults);
  }

  private record AnalysisContent(Duration bomDuration, boolean estimated) {}

  private static AnalysisContent parseAnalysisContent(Element cell) {
    if (cell.childrenSize() > 0) {
      Attribute attribute = cell.child(0).attribute("title");
      if (attribute == null) {
        return new AnalysisContent(null, false);
      }
      String analysis = attribute.getValue();
      if (analysis.contains(MISTAKE_TIME)) {
        if (analysis.contains(ESTIMATED_TIME)) {
          throw new IllegalStateException("Both mistake and estimated times: " + analysis);
        }
        return new AnalysisContent(
            DateUtil.parseDuration(
                analysis.substring(analysis.indexOf(MISTAKE_TIME) + MISTAKE_TIME.length())),
            false);
      } else if (analysis.contains(ESTIMATED_TIME)) {
        return new AnalysisContent(null, true);
      }
    }
    return new AnalysisContent(null, false);
  }
}
