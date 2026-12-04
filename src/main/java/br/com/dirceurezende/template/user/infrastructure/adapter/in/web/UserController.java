package br.com.dirceurezende.template.user.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.user.application.port.in.GetUserUseCase;
import br.com.dirceurezende.template.user.application.port.in.ListUsersUseCase;
import br.com.dirceurezende.template.user.application.port.in.UpdateUserCommand;
import br.com.dirceurezende.template.user.application.port.in.UpdateUserUseCase;
import br.com.dirceurezende.template.user.domain.UserId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
class UserController {

    private final GetUserUseCase getUser;
    private final ListUsersUseCase listUsers;
    private final UpdateUserUseCase updateUser;

    UserController(GetUserUseCase getUser, ListUsersUseCase listUsers, UpdateUserUseCase updateUser) {
        this.getUser = getUser;
        this.listUsers = listUsers;
        this.updateUser = updateUser;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    PageResponse list(@RequestParam(defaultValue = "0") @Min(0) int page,
                      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(listUsers.list(page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.name")
    ResponseEntity<UserResponse> byId(@PathVariable String id) {
        return getUser.byId(UserId.of(id))
                .map(UserResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.name")
    ResponseEntity<UserResponse> update(@PathVariable String id, @Valid @RequestBody UpdateUserRequest request) {
        return updateUser.update(new UpdateUserCommand(UserId.of(id), request.name()))
                .map(UserResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
