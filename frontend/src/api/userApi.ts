import type { LoginDto, RegisterUserDto, TokenDto, UpdateUsernameDto, UserDto } from "@/types/user"
import { API_URLS, apiFetch } from "./client"

export function login(loginDto: LoginDto) {
  return apiFetch<TokenDto>(`${API_URLS.user}/api/auth/login`, {
    method: "POST",
    body: JSON.stringify(loginDto),
  })
}

export function register(registerUserDto: RegisterUserDto) {
  return apiFetch<UserDto>(`${API_URLS.user}/api/auth/register`, {
    method: "POST",
    body: JSON.stringify(registerUserDto),
  })
}

export function getMe() {
  return apiFetch<UserDto>(`${API_URLS.user}/api/users/me`)
}

export function updateMyUsername(updateUsernameDto: UpdateUsernameDto) {
  return apiFetch<UserDto>(`${API_URLS.user}/api/users/me`, {
    method: "PUT",
    body: JSON.stringify(updateUsernameDto),
  })
}