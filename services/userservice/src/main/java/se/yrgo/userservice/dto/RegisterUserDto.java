package se.yrgo.userservice.dto;

/**
 * Data needed to register a new user.
 *
 * @param email    the user's email
 * @param password the password in plain text, at least 7 characters
 * @param username the user's username
 */
public record RegisterUserDto(String email, String password, String username) {
}
