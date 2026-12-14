package vn.pawmart.dto;

import vn.pawmart.entity.AppUser;
import vn.pawmart.entity.Role;

public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role,
        int points
) {
    public static UserDto from(AppUser u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.getPoints());
    }
}
