package org.joelson.orienteering.winsplits.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.winsplits.dto.ClassDTO;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.util.DateUtil;
import org.joelson.orienteering.winsplits.util.ParamUtil;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class WinsplitsClassesService {

  private final WinsplitsSessionService sessionService;

  private Element getTableBody(int databaseId) {
    Document document = sessionService.getClassesDocument(databaseId);
    Element container = document.getElementsByClass("container").first();
    if (container == null || container.childrenSize() == 0) {
      throw new ElementNotFoundException(
          "Winsplits event not found.", Map.of("databaseId", databaseId));
    }
    Element table = container.child(0);
    return table.child(0);
  }

  public EventDTO getEventData(int databaseId) {
    Element tableBody = getTableBody(databaseId);
    Element tableHeader = tableBody.child(0);
    Element tableHeaderCell = tableHeader.child(0);
    String eventDescription = tableHeaderCell.text();
    int childrenSize = tableBody.childrenSize();
    int classes = (childrenSize - 4) * 3 + tableBody.child(childrenSize - 2).childrenSize() / 3;
    return getEventDataFromDescription(databaseId, eventDescription, classes);
  }

  private static EventDTO getEventDataFromDescription(
      int databaseId, String eventDescription, int classes) {
    int bracketStart = eventDescription.lastIndexOf('[');
    int bracketEnd = eventDescription.lastIndexOf(']');
    int lastComma = eventDescription.lastIndexOf(',', bracketStart);
    LocalDate date =
        DateUtil.parseLocalDate(eventDescription.substring(bracketStart + 1, bracketEnd));
    List<String> organizer =
        List.of(eventDescription.substring(lastComma + 1, bracketStart).trim().split(" / "));
    String name = eventDescription.substring(0, lastComma).trim();

    return new EventDTO(date, databaseId, name, organizer, classes);
  }

  public List<ClassDTO> getClasses(int databaseId) {
    List<ClassDTO> classes = new ArrayList<>();
    Element tableBody = getTableBody(databaseId);
    for (int i = 2; i < tableBody.childrenSize() - 1; i += 1) {
      Element row = tableBody.child(i);
      int rowSize = (row.childrenSize() / 3) * 3;
      for (int column = 0; column < rowSize; column += 3) {
        classes.add(parseClass(row, column));
      }
    }
    return classes;
  }

  private static ClassDTO parseClass(Element row, int column) {
    Element link = row.child(column).child(0).child(0);
    String urlPart = link.attr("href");
    String name = link.text().trim();
    int runners = Integer.parseInt(row.child(column + 1).text());
    int controls = controlsFromString(row.child(column + 2).text());
    return new ClassDTO(
        databaseIdFromUrlPart(urlPart), categoryIdFromUrlPart(urlPart), name, runners, controls);
  }

  private static int databaseIdFromUrlPart(String urlPart) {
    return Integer.parseInt(ParamUtil.getParameter(urlPart, "databaseId"));
  }

  private static int categoryIdFromUrlPart(String urlPart) {
    return Integer.parseInt(ParamUtil.getParameter(urlPart, "categoryId"));
  }

  private static int controlsFromString(String s) {
    if (s.contains("-")) {
      return Integer.parseInt(s.substring(s.indexOf("-") + 1));
    }
    return Integer.parseInt(s);
  }
}
