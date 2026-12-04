package serviceformations.apichatbot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import serviceformations.apichatbot.entities.User;

public final class UserDtos {

    private UserDtos() {
    }

    public record UserRequest(
            @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
            String name,
            @NotBlank(message = "L'email est obligatoire")
            @Email(message = "L'email n'est pas valide")
            @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
            String email
    ) {
    }

    public record UserResponse(Long id, String name, String email) {
        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail());
        }
    }
}
