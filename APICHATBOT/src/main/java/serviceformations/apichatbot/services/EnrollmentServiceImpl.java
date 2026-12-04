package serviceformations.apichatbot.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentRequest;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentResponse;
import serviceformations.apichatbot.entities.Course;
import serviceformations.apichatbot.entities.Enrollment;
import serviceformations.apichatbot.entities.User;
import serviceformations.apichatbot.exception.ConflictException;
import serviceformations.apichatbot.exception.ResourceNotFoundException;
import serviceformations.apichatbot.repository.CourseRepository;
import serviceformations.apichatbot.repository.EnrollmentRepository;
import serviceformations.apichatbot.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentServiceImpl implements IEnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    public List<EnrollmentResponse> findAll() {
        return enrollmentRepository.findAll().stream().map(EnrollmentResponse::from).toList();
    }

    @Override
    public EnrollmentResponse findById(Long id) {
        return EnrollmentResponse.from(getEnrollment(id));
    }

    @Override
    public List<EnrollmentResponse> findByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Utilisateur", userId);
        }
        return enrollmentRepository.findByUserId(userId).stream().map(EnrollmentResponse::from).toList();
    }

    @Override
    @Transactional
    public EnrollmentResponse enroll(EnrollmentRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", request.userId()));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Cours", request.courseId()));
        if (enrollmentRepository.existsByUserIdAndCourseId(user.getId(), course.getId())) {
            throw new ConflictException(user.getName() + " est déjà inscrit(e) au cours \"" + course.getTitle() + "\".");
        }
        return EnrollmentResponse.from(enrollmentRepository.save(new Enrollment(user, course)));
    }

    @Override
    @Transactional
    public EnrollmentResponse updateProgress(Long id, double progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("La progression doit être comprise entre 0 et 100.");
        }
        Enrollment enrollment = getEnrollment(id);
        enrollment.setProgress(progress);
        return EnrollmentResponse.from(enrollment);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        enrollmentRepository.delete(getEnrollment(id));
    }

    private Enrollment getEnrollment(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscription", id));
    }
}
