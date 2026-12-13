package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import poly.edu.entity.Staff;
import java.util.List;

public interface StaffRepository extends JpaRepository<Staff, Integer> {

    List<Staff> findByActiveTrue();

    List<Staff> findBySpecialtyContainingIgnoreCase(String specialty);
}