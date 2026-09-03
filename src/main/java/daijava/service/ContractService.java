package daijava.service;

import daijava.controller.request.ContractCreationRequest;
import daijava.controller.response.ContractResponse;

import java.util.List;

public interface ContractService {
    ContractResponse findById(Long id);
    Long create(ContractCreationRequest request);
    void terminate(Long contractId, String reason); // Chấm dứt HĐ trước hạn
    List<ContractResponse> findByRoomId(Long roomId);
    List<ContractResponse> findByTenantId(Long tenantId);
}
