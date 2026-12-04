package serviceformations.apichatbot.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentResponse;
import serviceformations.apichatbot.dto.UserDtos.UserRequest;
import serviceformations.apichatbot.dto.UserDtos.UserResponse;
import serviceformations.apichatbot.services.IEnrollmentService;
import serviceformations.apichatbot.services.IUserService;

import java.util.List;

@Tag(name = "Utilisateurs")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;
    private final IEnrollmentService enrollmentService;

    /** Liste les utilisateurs, ou les filtre par nom / email avec ?search=... */
    @GetMapping
    public List<UserResponse> getAll(@RequestParam(required = false) String search) {
        return search == null ? userService.findAll() : userService.search(search);
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @GetMapping("/{id}/enrollments")
    public List<EnrollmentResponse> getEnrollments(@PathVariable Long id) {
        return enrollmentService.findByUser(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
