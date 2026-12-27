package me.moirai.storyengine.infrastructure.inbound.rest.errorhandler;

import static java.lang.String.format;

import java.util.Collections;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import es.thalesalv.commons.errorhandling.AbstractRestExceptionHandler;
import es.thalesalv.commons.errorhandling.ErrorResponse;
import io.micrometer.common.util.StringUtils;
import me.moirai.storyengine.common.exception.ModerationException;
import me.moirai.storyengine.common.exception.RestException;

@RestControllerAdvice
public class WebApiExceptionHandler extends AbstractRestExceptionHandler {

    private static final String TOPIC_FLAGGED_IN_CONTENT = "Topic flagged in content: %s";

    @ResponseStatus(code = HttpStatus.UNPROCESSABLE_CONTENT)
    @ExceptionHandler(ModerationException.class)
    public ResponseEntity<ErrorResponse> moderationFailed(ModerationException exception) {

        var details = exception.getFlaggedTopics().stream()
                .map(topic -> format(TOPIC_FLAGGED_IN_CONTENT, topic))
                .toList();

        var errorResponse = new ErrorResponse(HttpStatus.UNPROCESSABLE_CONTENT, exception.getMessage(), details);

        return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(RestException.class)
    public ResponseEntity<ErrorResponse> restError(RestException exception) {

        var message = Optional.ofNullable(exception.getMessage())
                .filter(StringUtils::isNotBlank)
                .orElse(null);

        var details = Optional.ofNullable(exception.getErrorDescription())
                .filter(StringUtils::isNotBlank)
                .map(Collections::singletonList)
                .orElse(null);

        var errorResponse = new ErrorResponse(exception.getHttpStatusCode(), message, details);

        return new ResponseEntity<>(errorResponse, exception.getHttpStatusCode());
    }
}
