package serviceformations.apichatbot.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentRequest;
import serviceformations.apichatbot.entities.Course;
import serviceformations.apichatbot.entities.Enrollment;
import serviceformations.apichatbot.entities.User;
import serviceformations.apichatbot.exception.ConflictException;
import serviceformations.apichatbot.exception.ResourceNotFoundException;
import serviceformations.apichatbot.repository.CourseRepository;
import serviceformations.apichatbot.repository.EnrollmentRepository;
import serviceformations.apichatbot.repository.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private CourseRepository courseRepository;

    @InjectMocks private EnrollmentServiceImpl service;

    private final User alice = withId(new User("Alice", "alice@example.com"), 1L);
    private final Course java = withId(new Course("Java", "Bases du langage", null), 10L);

    @Test
    void enrollsAUserInACourseWithZeroProgress() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(java));
        when(enrollmentRepository.existsByUserIdAndCourseId(1L, 10L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(call -> withId(call.getArgument(0), 100L));

        var response = service.enroll(new EnrollmentRequest(1L, 10L));

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.userName()).isEqualTo("Alice");
        assertThat(response.courseTitle()).isEqualTo("Java");
        assertThat(response.progress()).isZero();
    }

    @Test
    void refusesADuplicateEnrollment() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(java));
        when(enrollmentRepository.existsByUserIdAndCourseId(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(1L, 10L)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("déjà inscrit");
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void failsWhenTheUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(99L, 10L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Utilisateur");
    }

    @Test
    void rejectsAProgressOutsideZeroToHundred() {
        assertThatThrownBy(() -> service.updateProgress(1L, 120))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(enrollmentRepository);
    }

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
