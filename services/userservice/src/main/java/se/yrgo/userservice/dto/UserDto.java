package se.yrgo.userservice.dto;

import se.yrgo.userservice.domain.User;

/**
 * User data that is safe to send to the client. The password is never included.
 *
 * @param id       the user's id
 * @param email    the user's email
 * @param username the user's username
 * @param roleName the name of the user's role
 */
public record UserDto(Long id, String email, String username, String roleName) {

    /**
     * Creates a UserDto from a User.
     *
     * @param user the user to convert
     * @return a new UserDto
     */
    public static UserDto fromUser(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getUsername(), user.getRole().getName());
    }
}
