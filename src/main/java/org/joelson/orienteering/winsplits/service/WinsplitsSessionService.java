package org.joelson.orienteering.winsplits.service;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
class WinsplitsSessionService {

  private final WinsplitsUrlService urlService;
  private Connection session = null;
  private boolean tableInitialized = false;

  private synchronized Connection getSession() throws IOException {
    if (session == null) {
      session = Jsoup.newSession();
      // 1. Initiate session through default.asp
      session.newRequest(urlService.getDefaultUrl()).get();
    }
    return session;
  }

  private synchronized Connection getTableInitializedSession(int databaseId, int categoryId)
      throws IOException {
    if (!tableInitialized) {
      // 2. POST settings direct to default.asp in same session
      getSession()
          .newRequest(urlService.getTableSettingsUrl(databaseId, categoryId))
          .data("settingsFontSize", "8")
          .data("settingsStartTimes", "on")
          .data("settingsShowPlaces", "on")
          .data("settingsFinishTimes", "on")
          .data("settingsToolTips", "on")
          .data("settingsTimeLossConditionTime", "0.20")
          .data("settingsTimeLossConditionPercent", "20")
          .data("updateSettings", "OK") // SUBMIT setting must be provided
          .method(Connection.Method.POST)
          .execute();
      tableInitialized = true;
    }
    return session;
  }

  public Document getEventsDocument() {
    try {
      return getSession().newRequest(urlService.getEventsUrl()).get();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public Document getClassesDocument(int databaseId) {
    try {
      return getSession().newRequest(urlService.getClassesUrl(databaseId)).get();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public Document getTableDocument(int databaseId, int categoryId) {
    try {
      return getTableInitializedSession(databaseId, categoryId)
          .newRequest(urlService.getTableUrl(databaseId, categoryId))
          .get();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
