package serviceformations.apichatbot.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import serviceformations.apichatbot.entities.Course;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    /** Charge la catégorie dans la même requête (évite le problème N+1). */
    @Override
    @EntityGraph(attributePaths = "category")
    List<Course> findAll();

    @EntityGraph(attributePaths = "category")
    List<Course> findByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select c from Course c
            where lower(c.title) like lower(concat('%', :keyword, '%'))
               or lower(c.description) like lower(concat('%', :keyword, '%'))
            """)
    List<Course> search(@Param("keyword") String keyword);

    boolean existsByCategoryId(Long categoryId);
}
