package se.yrgo.userservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.UpdateUsernameDto;
import se.yrgo.userservice.dto.UserDto;
import se.yrgo.userservice.exception.UserAlreadyExistsException;
import se.yrgo.userservice.exception.UserNotFoundException;
import se.yrgo.userservice.service.UserService;

import java.util.ArrayList;
import java.util.List;

/**
 * REST endpoints for managing users. The {@code /me} endpoints are for the
 * logged-in user. All other endpoints require the ADMIN role.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Returns all users.
     *
     * @return a list of all users
     */
    @GetMapping
    public List<UserDto> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<UserDto> userDtos = new ArrayList<>();

        for (User user : users) {
            userDtos.add(UserDto.fromUser(user));
        }

        return userDtos;
    }

    /**
     * Returns the user with the given id.
     *
     * @param id the user's id
     * @return the user, or not found if no user has that id
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(UserDto.fromUser(user));
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Changes the username of the user with the given id.
     *
     * @param id                the user's id
     * @param updateUsernameDto the new username
     * @return the updated user, or an error if the user is missing or the username is taken
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUsername(@PathVariable Long id, @RequestBody UpdateUsernameDto updateUsernameDto) {
        try {
            User user = userService.updateUsername(id, updateUsernameDto.username());
            return ResponseEntity.ok(UserDto.fromUser(user));
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /**
     * Deletes the user with the given id.
     *
     * @param id the user's id
     * @return an empty response, or not found if no user has that id
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Returns the logged-in user. The user id is read from the JWT.
     *
     * @param jwt the token of the logged-in user
     * @return the logged-in user
     */
    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(@AuthenticationPrincipal Jwt jwt) {
        try {
            Long userId = Long.valueOf(jwt.getSubject());
            User user = userService.getUserById(userId);
            return ResponseEntity.ok(UserDto.fromUser(user));
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Changes the username of the logged-in user. The user id is read from the JWT.
     *
     * @param jwt               the token of the logged-in user
     * @param updateUsernameDto the new username
     * @return the updated user, or an error if the username is taken
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateMyUsername(@AuthenticationPrincipal Jwt jwt,
                                              @RequestBody UpdateUsernameDto updateUsernameDto) {
        try {
            Long userId = Long.valueOf(jwt.getSubject());
            User user = userService.updateUsername(userId, updateUsernameDto.username());
            return ResponseEntity.ok(UserDto.fromUser(user));
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}