package serviceformations.apichatbot.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentRequest;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentResponse;
import serviceformations.apichatbot.dto.EnrollmentDtos.ProgressRequest;
import serviceformations.apichatbot.services.IEnrollmentService;

import java.util.List;

@Tag(name = "Inscriptions")
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final IEnrollmentService enrollmentService;

    @GetMapping
    public List<EnrollmentResponse> getAll() {
        return enrollmentService.findAll();
    }

    @GetMapping("/{id}")
    public EnrollmentResponse getById(@PathVariable Long id) {
        return enrollmentService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse create(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.enroll(request);
    }

    @PatchMapping("/{id}/progress")
    public EnrollmentResponse updateProgress(@PathVariable Long id, @Valid @RequestBody ProgressRequest request) {
        return enrollmentService.updateProgress(id, request.progress());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        enrollmentService.delete(id);
    }
}
