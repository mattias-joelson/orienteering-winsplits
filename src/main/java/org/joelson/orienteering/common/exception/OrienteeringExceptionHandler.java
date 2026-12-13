package org.joelson.orienteering.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class OrienteeringExceptionHandler {

  @ResponseStatus(HttpStatus.NOT_FOUND)
  @ExceptionHandler(ElementNotFoundException.class)
  public ProblemDetail handleElementDoesNotExist(ElementNotFoundException ex, WebRequest request) {
    return ex.toProblemDetail();
  }
}
