package daijava.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import daijava.model.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    Tenant findByIdNumber(String idNumber); // Tìm theo CCCD (unique)

    Tenant findByPhone(String phone);

    // Tìm kiếm theo nhiều trường
    @Query("SELECT t FROM Tenant t WHERE t.active = true " +
            "AND (LOWER(t.fullName) LIKE :keyword " +
            "OR LOWER(t.phone) LIKE :keyword " +
            "OR LOWER(t.idNumber) LIKE :keyword " +
            "OR LOWER(t.email) LIKE :keyword)")
    Page<Tenant> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
