package poly.edu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import poly.edu.entity.Product;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Derived query methods (>= 5 trên toàn hệ thống)
    Page<Product> findByActiveTrue(Pageable pageable);

    Page<Product> findByCategory_Id(String categoryId, Pageable pageable);

    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

    long countByActiveTrue();

    boolean existsByNameIgnoreCase(String name);

    // JPQL tìm kiếm nâng cao theo keyword, loại, khoảng giá min/max, trạng thái
    // active
    @Query("""
            SELECT p FROM Product p
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:categoryId IS NULL OR :categoryId = '' OR p.category.id = :categoryId)
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
              AND (:active IS NULL OR p.active = :active)
            """)
    Page<Product> searchAdvanced(
            @Param("keyword") String keyword,
            @Param("categoryId") String categoryId,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("active") Boolean active,
            Pageable pageable);
}