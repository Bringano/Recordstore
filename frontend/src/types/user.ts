export type UserDto = {
  id: number
  email: string
  username: string
  roleName: string
}

export type RegisterUserDto = {
  email: string
  password: string
  username: string
}

export type LoginDto = {
  email: string
  password: string
}

export type TokenDto = {
  token: string
}

export type UpdateUsernameDto = {
  username: string
}