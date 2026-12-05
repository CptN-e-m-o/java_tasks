package org.example.userservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "User Service API",
                version = "1.0.0",
                description = "REST API для управления пользователями. " +
                        "Поддерживает создание, получение, обновление " +
                        "и удаление пользователей. " +
                        "При создании и удалении отправляет события в Kafka."
        )
)
public class OpenApiConfig {
}
