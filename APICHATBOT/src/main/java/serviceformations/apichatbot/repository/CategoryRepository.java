package serviceformations.apichatbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import serviceformations.apichatbot.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
