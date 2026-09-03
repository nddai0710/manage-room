package daijava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import daijava.model.Building;

import java.util.List;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    // Tìm tất cả dãy trọ của 1 manager cụ thể
    List<Building> findByManagerIdAndActiveTrue(Long managerId);

    // Tìm kiếm theo tên hoặc địa chỉ (JPQL)
    @Query("SELECT b FROM Building b WHERE b.active = true " +
            "AND (LOWER(b.name) LIKE :keyword OR LOWER(b.address) LIKE :keyword)")
    List<Building> searchByKeyword(@Param("keyword") String keyword);
}
