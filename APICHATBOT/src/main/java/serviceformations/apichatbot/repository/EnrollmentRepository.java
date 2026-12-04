package serviceformations.apichatbot.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import serviceformations.apichatbot.entities.Enrollment;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    /** Charge l'utilisateur et le cours dans la même requête (évite le problème N+1). */
    @Override
    @EntityGraph(attributePaths = {"user", "course"})
    List<Enrollment> findAll();

    @Override
    @EntityGraph(attributePaths = {"user", "course"})
    Optional<Enrollment> findById(Long id);

    @EntityGraph(attributePaths = {"user", "course"})
    List<Enrollment> findByUserId(Long userId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    void deleteByUserId(Long userId);

    void deleteByCourseId(Long courseId);
}
