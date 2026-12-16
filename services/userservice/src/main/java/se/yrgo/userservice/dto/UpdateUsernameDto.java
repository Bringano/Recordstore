package se.yrgo.userservice.dto;

/**
 * Data needed to change a username.
 *
 * @param username the new username
 */
public record UpdateUsernameDto(String username) {
}
