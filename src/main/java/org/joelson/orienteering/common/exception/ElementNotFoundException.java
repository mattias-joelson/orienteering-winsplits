package org.joelson.orienteering.common.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public class ElementNotFoundException extends RuntimeException {

  private final String detail;
  private final Map<String, Object> properties;

  public ElementNotFoundException(String detail) {
    this(detail, null);
  }

  public ElementNotFoundException(String detail, Map<String, Object> properties) {
    super(detail);
    this.detail = detail;
    this.properties = properties;
  }

  public ProblemDetail toProblemDetail() {
    ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
    problemDetail.setDetail(detail);
    if (properties != null && !properties.isEmpty()) {
      problemDetail.setProperties(properties);
    }
    return problemDetail;
  }
}
