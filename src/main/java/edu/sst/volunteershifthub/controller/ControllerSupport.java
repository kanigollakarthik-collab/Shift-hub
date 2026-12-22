package edu.sst.volunteershifthub.controller;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Shared controller execution and domain error-response helper (per-controller, without a global handler).
 */
final class ControllerSupport {

    private ControllerSupport() {
    }

    static ResponseEntity<?> handle(Supplier<ResponseEntity<?>> action) {
        try {
            return action.get();
        } catch (EntityNotFoundException ex) {
            return errorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (IllegalStateException ex) {
            return errorResponse(HttpStatus.CONFLICT, ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            return errorResponse(HttpStatus.CONFLICT, "Conflicting resource state");
        } catch (IllegalArgumentException ex) {
            return errorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    private static ResponseEntity<Map<String, Object>> errorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", (message != null && !message.isBlank()) ? message : status.getReasonPhrase());
        return ResponseEntity.status(status).body(body);
    }
}
