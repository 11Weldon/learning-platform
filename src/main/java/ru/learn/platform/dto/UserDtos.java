package ru.learn.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.learn.platform.entity.Profile;
import ru.learn.platform.entity.Role;
import ru.learn.platform.entity.User;

public final class UserDtos {

    private UserDtos() {
    }

    public record UserRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotNull Role role) {
    }

    public record UserResponse(Long id, String name, String email, Role role) {

        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
        }
    }

    public record ProfileRequest(
            @Size(max = 2000) String bio,
            @Size(max = 500) String avatarUrl,
            @Size(max = 30) String phone) {
    }

    public record ProfileResponse(Long id, Long userId, String bio, String avatarUrl, String phone) {

        public static ProfileResponse from(Profile profile) {
            return new ProfileResponse(profile.getId(), profile.getUser().getId(), profile.getBio(),
                    profile.getAvatarUrl(), profile.getPhone());
        }
    }
}
