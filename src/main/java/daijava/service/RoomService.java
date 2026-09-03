package daijava.service;

import daijava.controller.request.RoomCreationRequest;
import daijava.controller.request.RoomUpdateRequest;
import daijava.controller.response.RoomPageResponse;
import daijava.controller.response.RoomResponse;

import java.util.List;

public interface RoomService {
    RoomPageResponse findAll(Long buildingId, String keyword, int page, int size);
    RoomResponse findById(Long id);
    Long save(RoomCreationRequest request);
    void update(RoomUpdateRequest request);
    void delete(Long id);                    // Soft delete: set INACTIVE
    List<RoomResponse> findAvailableRooms(Long buildingId);
}
