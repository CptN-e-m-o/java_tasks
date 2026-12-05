
package org.example.userservice.controller;

import jakarta.validation.Valid;
import org.example.userservice.dto.UserRequest;
import org.example.userservice.dto.UserResponse;
import org.example.userservice.entity.User;
import org.example.userservice.mapper.UserMapper;
import org.example.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import org.springframework.hateoas.Link;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@Tag(
        name = "Пользователи",
        description = "API для управления пользователями"
)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список всех зарегистрированных пользователей"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список пользователей успешно получен"
    )

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserResponse>>> getAllUsers() {

        List<EntityModel<UserResponse>> users = userService.getAllUsers()
                .stream()
                .map(UserMapper::toResponse)
                .map(response -> EntityModel.of(
                        response,
                        linkTo(UserController.class)
                                .slash(response.id())
                                .withSelfRel(),
                        linkTo(UserController.class)
                                .withRel("users")
                ))
                .toList();

        CollectionModel<EntityModel<UserResponse>> model =
                CollectionModel.of(
                        users,
                        linkTo(UserController.class).withSelfRel()
                );

        return ResponseEntity.ok(model);
    }



    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает информацию о пользователе по его идентификатору"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный идентификатор"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponse>> getUserById(
            @PathVariable Long id
    ) {
        UserResponse response = userService.getUserById(id)
                .map(UserMapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Пользователь не найден"
                ));

        EntityModel<UserResponse> model = EntityModel.of(
                response,
                linkTo(UserController.class)
                        .slash(id)
                        .withSelfRel(),
                linkTo(UserController.class)
                        .withRel("users")
        );

        return ResponseEntity.ok(model);
    }




    @Operation(
            summary = "Создать пользователя",
            description = "Создаёт нового пользователя на основе переданных данных"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно создан"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные пользователя"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Конфликт данных, например email уже используется"
            )
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ResponseEntity<EntityModel<UserResponse>> createUser(
            @Valid @RequestBody UserRequest request
    ) {
        UserResponse response = UserMapper.toResponse(
                userService.createUser(
                        request.name(),
                        request.email(),
                        request.age()
                )
        );

        Link selfLink = linkTo(UserController.class)
                .slash(response.id())
                .withSelfRel();

        EntityModel<UserResponse> model = EntityModel.of(
                response,
                selfLink,
                linkTo(UserController.class)
                        .withRel("users")
        );

        return ResponseEntity
                .created(selfLink.toUri())
                .body(model);
    }



    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные существующего пользователя по его ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно обновлён"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные или идентификатор"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Конфликт данных"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request
    ) {
        UserResponse response = userService.updateUser(
                        id,
                        request.name(),
                        request.email(),
                        request.age()
                )
                .map(UserMapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Пользователь не найден"
                ));

        EntityModel<UserResponse> model = EntityModel.of(
                response,
                linkTo(UserController.class)
                        .slash(response.id())
                        .withSelfRel(),
                linkTo(UserController.class)
                        .withRel("users")
        );

        return ResponseEntity.ok(model);
    }



    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя по ID и отправляет событие в Kafka"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Пользователь успешно удалён"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный идентификатор"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        if (!userService.deleteUser(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Пользователь не найден"
            );
        }
    }
}
