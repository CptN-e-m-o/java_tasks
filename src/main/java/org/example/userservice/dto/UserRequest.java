
package org.example.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

public record UserRequest(
        @Schema(
                description = "Имя пользователя",
                example = "Иван"
        )
        @NotBlank(message = "Имя пользователя обязательно")
        String name,

        @Schema(
                description = "Электронная почта пользователя",
                example = "ivan@example.com"
        )
        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный формат email")
                String email,

        @Schema(
                description = "Возраст пользователя",
                example = "25"
        )
        @NotNull(message = "Возраст обязателен")
        @Min(value = 0, message = "Возраст не может быть отрицательным")
        @Max(value = 120, message = "Возраст не может превышать 120 лет")
        Integer age
) {
}
