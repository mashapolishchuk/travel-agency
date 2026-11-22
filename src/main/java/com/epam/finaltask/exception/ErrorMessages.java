package com.epam.finaltask.exception;

import java.util.Map;

/**
 * Безпечні для користувача повідомлення за HTTP-статусом: без деталей реалізації та stacktrace.
 */
public final class ErrorMessages {

    public static final String SERVER_ERROR = "Сталася внутрішня помилка. Спробуйте пізніше.";

    private static final Map<Integer, String> BY_STATUS = Map.of(
            400, "Некоректний запит.",
            403, "У вас немає доступу до цієї сторінки.",
            404, "Сторінку не знайдено.",
            405, "Цей метод запиту не підтримується.",
            415, "Непідтримуваний формат запиту."
    );

    private ErrorMessages() {
    }

    public static String forStatus(int status) {
        return BY_STATUS.getOrDefault(status, status >= 500 ? SERVER_ERROR : "Не вдалося обробити запит.");
    }
}
