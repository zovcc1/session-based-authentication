package com.app.authentication.session.exceptions;


import org.springframework.core.annotation.Order;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;
import static org.springframework.http.HttpStatus.*;

@ControllerAdvice
@Order(HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(value = {RuntimeException.class, UnsupportedOperationException.class, IllegalStateException.class})
    public ResponseEntity<?> runTimeException(Exception ex) {
        var exceptionDetails = new ExceptionDetails(
                ex.getMessage(),
                INTERNAL_SERVER_ERROR,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(value = {AuthenticationException.class})
    public ResponseEntity<?> authenticationException(Exception e) {
        var exceptionDetails = new ExceptionDetails(
                e.getMessage(),
                UNAUTHORIZED,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, UNAUTHORIZED);
    }

    /**
     * @return {@link ResponseEntity}
     * @throws AccessDeniedException
     */
    @ExceptionHandler(value = {AccessDeniedException.class})
    public ResponseEntity<?> accessDenied(Exception e) {
        var exceptionDetails = new ExceptionDetails(
                e.getMessage(),
                FORBIDDEN,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, FORBIDDEN);
    }

    /**
     * handles {@link UsernameNotFoundException}
     *
     * @param e the thrown exception
     * @return {@link ResponseEntity<?>}
     * @throws UsernameNotFoundException
     */
    @ExceptionHandler(value = {UsernameNotFoundException.class})
    public ResponseEntity<?> usernameNotFound(Exception e) {
        var exceptionDetails = new ExceptionDetails(
                e.getMessage(),
                NOT_FOUND,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, NOT_FOUND);
    }

    /**
     * handles {@link BadCredentialsException}
     *
     * @param e the thrown exception
     * @return {@link org.springframework.http.HttpStatus#CONFLICT} and {@link ExceptionDetails}
     * @throws BadCredentialsException
     */
    @ExceptionHandler(value = {BadCredentialsException.class})
    public ResponseEntity<?> badCredentials(Exception e) {
        var exceptionDetails = new ExceptionDetails(
                e.getMessage(),
                UNAUTHORIZED,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, UNAUTHORIZED);

    }

    /**
     * Handles {@link EmailOrUsernameAlreadyExistException}.
     *
     * @param e the thrown exception
     * @return a {@link org.springframework.http.ResponseEntity} with
     * {@link org.springframework.http.HttpStatus#CONFLICT} status
     * and an {@link ExceptionDetails} body
     */

    @ExceptionHandler(value = {EmailOrUsernameAlreadyExistException.class})
    public ResponseEntity<?> emailOrUsernameAlreadyExist(Exception e) {
        var exceptionDetails = new ExceptionDetails(
                e.getMessage(),
                CONFLICT,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, CONFLICT);

    }

    @ExceptionHandler(value = {ChangeSetPersister.NotFoundException.class})
    public ResponseEntity<?> NotFoundException(Exception e) {
        var exceptionDetails = new ExceptionDetails(
                e.getMessage(),
                NOT_FOUND,
                ZonedDateTime.now(ZoneId.of("UTC"))
        );
        return new ResponseEntity<>(exceptionDetails, NOT_FOUND);
    }

    private record ExceptionDetails(String message, HttpStatus httpStatus, ZonedDateTime date) {
    }


}
