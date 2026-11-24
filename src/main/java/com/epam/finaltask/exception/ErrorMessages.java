package com.epam.finaltask.exception;

import com.epam.finaltask.config.MessageResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Безпечні користувацькі описи HTTP-статусів, локалізовані за поточним запитом (error.http.*).
 */
@Component
@RequiredArgsConstructor
public class ErrorMessages {

    private static final Set<Integer> KNOWN_STATUSES = Set.of(400, 401, 403, 404, 405, 415);

    private final MessageResolver messages;

    public String forStatus(int status) {
        if (KNOWN_STATUSES.contains(status)) {
            return messages.get("error.http." + status);
        }
        return messages.get(status >= 500 ? "error.http.500" : "error.http.default");
    }
}
