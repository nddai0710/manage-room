package daijava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import daijava.common.ContractStatus;
import daijava.model.Contract;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    // Tìm hợp đồng đang active của 1 phòng
    Optional<Contract> findByRoomIdAndStatus(Long roomId, ContractStatus status);

    // Tất cả hợp đồng của 1 khách thuê
    List<Contract> findByTenantId(Long tenantId);

    // Hợp đồng sắp hết hạn (để gửi thông báo)
    @Query("SELECT c FROM Contract c WHERE c.status = 'ACTIVE' " +
            "AND c.endDate BETWEEN :today AND :futureDate")
    List<Contract> findExpiringContracts(@Param("today") Date today,
                                         @Param("futureDate") Date futureDate);

    // Hợp đồng của tất cả phòng trong 1 dãy trọ
    @Query("SELECT c FROM Contract c WHERE c.room.building.id = :buildingId AND c.status = :status")
    List<Contract> findByBuildingIdAndStatus(@Param("buildingId") Long buildingId,
                                             @Param("status") ContractStatus status);
}
