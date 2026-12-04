package serviceformations.apichatbot.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import serviceformations.apichatbot.dto.UserDtos.UserRequest;
import serviceformations.apichatbot.dto.UserDtos.UserResponse;
import serviceformations.apichatbot.entities.User;
import serviceformations.apichatbot.exception.ConflictException;
import serviceformations.apichatbot.exception.ResourceNotFoundException;
import serviceformations.apichatbot.repository.EnrollmentRepository;
import serviceformations.apichatbot.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Override
    public UserResponse findById(Long id) {
        return UserResponse.from(getUser(id));
    }

    @Override
    public UserResponse findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email.trim())
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun utilisateur avec l'email " + email));
    }

    @Override
    public List<UserResponse> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String text = query.trim();
        return userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(text, text)
                .stream().map(UserResponse::from).toList();
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest request) {
        String email = request.email().trim();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Un utilisateur avec l'email " + email + " existe déjà.");
        }
        return UserResponse.from(userRepository.save(new User(request.name().trim(), email)));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = getUser(id);
        String email = request.email().trim();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Un utilisateur avec l'email " + email + " existe déjà.");
        }
        user.setName(request.name().trim());
        user.setEmail(email);
        return UserResponse.from(user);
    }

    /** Supprime l'utilisateur ainsi que ses inscriptions. */
    @Override
    @Transactional
    public void delete(Long id) {
        User user = getUser(id);
        enrollmentRepository.deleteByUserId(id);
        userRepository.delete(user);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }
}
