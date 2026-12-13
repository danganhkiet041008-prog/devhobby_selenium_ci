package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import poly.edu.entity.Category;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, String> {

    List<Category> findByNameContainingIgnoreCase(String keyword);

    @Query(value = "SELECT TOP 5 * FROM Categories ORDER BY Name ASC", nativeQuery = true)
    List<Category> findTop5CategoriesNative();
}