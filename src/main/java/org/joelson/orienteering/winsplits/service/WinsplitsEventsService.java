package org.joelson.orienteering.winsplits.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.joelson.orienteering.common.exception.ElementNotFoundException;
import org.joelson.orienteering.winsplits.dto.EventDTO;
import org.joelson.orienteering.winsplits.util.DateUtil;
import org.joelson.orienteering.winsplits.util.ParamUtil;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class WinsplitsEventsService {

  private final WinsplitsSessionService sessionService;

  public List<EventDTO> getEvents() {
    List<EventDTO> competitions = new ArrayList<>();
    Document document = sessionService.getEventsDocument();
    Element container = document.getElementsByClass("container").first();
    if (container == null) {
      throw new ElementNotFoundException("Winsplits events not found.");
    }
    Element table = container.child(0);
    Element tableBody = table.child(0);
    for (int i = 2; i < tableBody.childrenSize() - 1; i += 1) {
      Element row = tableBody.child(i);
      LocalDate date = DateUtil.parseLocalDate(row.child(0).text());
      Element link = row.child(1).child(0).child(0);
      String urlPart = link.attr("href");
      String name = link.text();
      List<String> organizer = List.of(row.child(2).text().split(" / "));
      int classes = Integer.parseInt(row.child(4).text());
      competitions.add(
          new EventDTO(date, databaseIdFromUrlPart(urlPart), name, organizer, classes));
    }

    return competitions;
  }

  private static int databaseIdFromUrlPart(String urlPart) {
    return Integer.parseInt(ParamUtil.getParameter(urlPart, "databaseId"));
  }
}
