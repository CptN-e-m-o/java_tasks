package org.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record UserResponse(
        @Schema(
                description = "Уникальный идентификатор пользователя",
                example = "1"
        )
        Long id,
        @Schema(
                description = "Имя пользователя",
                example = "Иван"
        )
        String name,
        @Schema(
                description = "Электронная почта пользователя",
                example = "ivan@example.com"
        )
        String email,
        @Schema(
                description = "Возраст пользователя",
                example = "25"
        )
        Integer age,
        @Schema(
                description = "Дата и время создания пользователя",
                example = "2026-12-01T12:30:00"
        )
        LocalDateTime createdAt
) {
}
