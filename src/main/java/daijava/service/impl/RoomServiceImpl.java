package daijava.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import daijava.common.RoomStatus;
import daijava.controller.request.RoomCreationRequest;
import daijava.controller.request.RoomUpdateRequest;
import daijava.controller.response.*;
import daijava.exception.*;
import daijava.model.*;
import daijava.repository.*;
import daijava.service.RoomService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ROOM-SERVICE")
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;

    @Override
    public RoomPageResponse findAll(Long buildingId, String keyword, int page, int size) {
        log.info("findAll rooms in building {}", buildingId);

        // Page index bắt đầu từ 0 trong Spring, nhưng FE thường gửi từ 1
        int pageNo = Math.max(page - 1, 0);

        Pageable pageable = PageRequest.of(pageNo, size, Sort.by("roomNumber").ascending());

        String kw = (keyword != null && !keyword.isBlank()) ?
                "%" + keyword.toLowerCase() + "%" : null;

        Page<Room> roomPage = roomRepository.searchRooms(buildingId, kw, pageable);

        List<RoomResponse> roomList = roomPage.stream()
                .map(this::toResponse)
                .toList();

        return RoomPageResponse.builder()
                .pageNumber(page)
                .pageSize(size)
                .totalElements(roomPage.getTotalElements())
                .totalPages(roomPage.getTotalPages())
                .rooms(roomList)
                .build();
    }

    @Override
    public RoomResponse findById(Long id) {
        return toResponse(getRoomOrThrow(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(RoomCreationRequest req) {
        log.info("Creating room: {}", req.getRoomNumber());

        Building building = buildingRepository.findById(req.getBuildingId())
                .orElseThrow(() -> new ResourceNotFoundException("Building not found"));

        // Kiểm tra số phòng đã tồn tại chưa trong cùng dãy
        boolean exists = roomRepository.findByBuildingId(req.getBuildingId()).stream()
                .anyMatch(r -> r.getRoomNumber().equalsIgnoreCase(req.getRoomNumber()));
        if (exists) {
            throw new InvalidDataException("Room number " + req.getRoomNumber() + " already exists in this building");
        }

        Room room = new Room();
        room.setBuilding(building);
        room.setRoomNumber(req.getRoomNumber());
        room.setFloor(req.getFloor());
        room.setArea(req.getArea());
        room.setMonthlyRent(req.getMonthlyRent());
        room.setMaxOccupants(req.getMaxOccupants());
        room.setDescription(req.getDescription());
        room.setStatus(RoomStatus.AVAILABLE);  // Phòng mới tạo = trống

        Room saved = roomRepository.save(room);
        log.info("Room created with id: {}", saved.getId());
        return saved.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RoomUpdateRequest req) {
        log.info("Updating room id: {}", req.getId());

        Room room = getRoomOrThrow(req.getId());

        // Không cho sửa nếu phòng đang có người thuê (chỉ sửa giá, mô tả)
        room.setMonthlyRent(req.getMonthlyRent());
        room.setMaxOccupants(req.getMaxOccupants());
        room.setDescription(req.getDescription());
        room.setArea(req.getArea());

        roomRepository.save(room);
        log.info("Room {} updated", req.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("Deleting (soft) room id: {}", id);
        Room room = getRoomOrThrow(id);

        // Không cho xóa phòng đang có hợp đồng active
        if (room.getStatus() == RoomStatus.OCCUPIED) {
            throw new InvalidDataException("Cannot delete room with active contract");
        }

        room.setStatus(RoomStatus.INACTIVE); // Soft delete
        roomRepository.save(room);
    }

    @Override
    public List<RoomResponse> findAvailableRooms(Long buildingId) {
        return roomRepository.findByBuildingIdAndStatus(buildingId, RoomStatus.AVAILABLE)
                .stream().map(this::toResponse).toList();
    }

    // ===== Private helpers =====

    private Room getRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }

    private RoomResponse toResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .floor(room.getFloor())
                .area(room.getArea())
                .monthlyRent(room.getMonthlyRent())
                .maxOccupants(room.getMaxOccupants())
                .status(room.getStatus())
                .description(room.getDescription())
                .buildingId(room.getBuilding().getId())
                .buildingName(room.getBuilding().getName())
                .build();
    }
}
