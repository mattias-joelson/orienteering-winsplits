package org.joelson.orienteering.winsplits.util;

import java.util.NoSuchElementException;

public class ParamUtil {

  private ParamUtil() throws InstantiationException {
    throw new InstantiationException("Should not be instantiated.");
  }

  public static String getParameter(String url, String parameter) throws NoSuchElementException {
    String paramString = parameter + "=";
    int paramIndex = url.indexOf(paramString);
    if (paramIndex < 0) {
      throw new NoSuchElementException(
          "No paramater \"%s\" found in url \"%s\".".formatted(parameter, url));
    }
    int startIndex = paramIndex + paramString.length();
    int endIndex = url.indexOf("&", startIndex);
    if (endIndex < 0) {
      return url.substring(startIndex);
    }
    return url.substring(startIndex, endIndex);
  }
}
