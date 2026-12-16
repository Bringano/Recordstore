package se.yrgo.userservice.dto;

/**
 * The JWT returned after a successful login.
 *
 * @param token the signed JWT
 */
public record TokenDto(String token) {
}
