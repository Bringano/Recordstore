package se.yrgo.userservice.dto;

/**
 * Login data sent by the client.
 *
 * @param email    the user's email
 * @param password the user's password in plain text
 */
public record LoginDto(String email, String password) {
}
