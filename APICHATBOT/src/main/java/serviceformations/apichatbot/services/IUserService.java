package serviceformations.apichatbot.services;

import serviceformations.apichatbot.dto.UserDtos.UserRequest;
import serviceformations.apichatbot.dto.UserDtos.UserResponse;

import java.util.List;

public interface IUserService {

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse findByEmail(String email);

    /** Utilisateurs dont le nom ou l'email contient le texte (insensible à la casse). */
    List<UserResponse> search(String query);

    UserResponse create(UserRequest request);

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}
