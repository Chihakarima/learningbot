package serviceformations.apichatbot.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import serviceformations.apichatbot.ai.LearningTools;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryRequest;
import serviceformations.apichatbot.dto.CourseDtos.CourseRequest;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentRequest;
import serviceformations.apichatbot.dto.UserDtos.UserRequest;
import serviceformations.apichatbot.exception.ConflictException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste le parcours complet sur une vraie base (H2) : services, requêtes JPA et outils de l'agent.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LearningFlowIntegrationTest {

    @Autowired private ICategoryService categoryService;
    @Autowired private ICourseService courseService;
    @Autowired private IUserService userService;
    @Autowired private IEnrollmentService enrollmentService;
    @Autowired private LearningTools learningTools;

    @Test
    void fullLearningFlow() {
        var devops = categoryService.create(new CategoryRequest("DevOps"));
        var docker = courseService.create(new CourseRequest("Docker pour débutants", "Conteneurs et images", devops.id()));
        courseService.create(new CourseRequest("Spring Boot", "API REST en Java", null));
        var alice = userService.create(new UserRequest("Alice Martin", "alice@example.com"));

        var enrollment = enrollmentService.enroll(new EnrollmentRequest(alice.id(), docker.id()));
        enrollmentService.updateProgress(enrollment.id(), 40);

        assertThat(courseService.search("DOCKER")).extracting("title").containsExactly("Docker pour débutants");
        assertThat(courseService.findByCategory(devops.id())).extracting("categoryName").containsOnly("DevOps");
        assertThat(enrollmentService.findByUser(alice.id()))
                .singleElement()
                .satisfies(e -> {
                    assertThat(e.courseTitle()).isEqualTo("Docker pour débutants");
                    assertThat(e.progress()).isEqualTo(40.0);
                });

        // Les outils de l'agent passent par les mêmes services
        assertThat(learningTools.listerLesCours()).hasSize(2);
        assertThat(learningTools.rechercherUtilisateurs("alice")).extracting("name").containsExactly("Alice Martin");
        assertThat(learningTools.rechercherUtilisateurs("ALICE@example")).extracting("email").containsExactly("alice@example.com");
        assertThat(userService.findByEmail("ALICE@example.com").name()).isEqualTo("Alice Martin");
    }

    @Test
    void refusesDuplicateEnrollmentAndDuplicateEmail() {
        var course = courseService.create(new CourseRequest("Angular", null, null));
        var bob = userService.create(new UserRequest("Bob", "bob@example.com"));
        enrollmentService.enroll(new EnrollmentRequest(bob.id(), course.id()));

        assertThatThrownBy(() -> enrollmentService.enroll(new EnrollmentRequest(bob.id(), course.id())))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> userService.create(new UserRequest("Bob bis", "BOB@example.com")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void deletingACourseAlsoDeletesItsEnrollments() {
        var course = courseService.create(new CourseRequest("Kubernetes", null, null));
        var carla = userService.create(new UserRequest("Carla", "carla@example.com"));
        enrollmentService.enroll(new EnrollmentRequest(carla.id(), course.id()));

        courseService.delete(course.id());

        assertThat(enrollmentService.findByUser(carla.id())).isEmpty();
    }

    @Test
    void refusesToDeleteACategoryThatStillHasCourses() {
        var data = categoryService.create(new CategoryRequest("Data"));
        courseService.create(new CourseRequest("SQL", null, data.id()));

        assertThatThrownBy(() -> categoryService.delete(data.id())).isInstanceOf(ConflictException.class);
    }
}
