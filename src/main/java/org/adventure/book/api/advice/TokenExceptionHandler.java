package org.adventure.book.api.advice;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.adventure.book.api.controller.TokenController;
import org.adventure.book.api.model.dto.AuthenticationProblem;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** RFC 9457 */
@RestControllerAdvice(assignableTypes = TokenController.class)
public class TokenExceptionHandler {

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ProblemDetail> authenticationFailed(
      AuthenticationException e, HttpServletRequest request) {
    AuthenticationProblem problem = AuthenticationProblem.from(e);
    ProblemDetail body =
        ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, problem.detail());

    body.setTitle(problem.title());
    body.setInstance(URI.create(request.getRequestURI()));
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .header(HttpHeaders.WWW_AUTHENTICATE, AuthenticationProblem.CHALLENGE)
        .body(body);
  }
}
