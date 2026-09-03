package daijava.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import daijava.controller.request.*;
import daijava.controller.response.ApiResponse;
import daijava.service.RoomService;

@RestController
@RequestMapping("/room")       // Tất cả endpoint bắt đầu bằng /room
@Tag(name = "Room Controller") // Swagger grouping
@RequiredArgsConstructor       // Lombok inject qua constructor
@Slf4j(topic = "ROOM-CONTROLLER")
@Validated                     // Bật validation cho @PathVariable, @RequestParam
public class RoomController {

    private final RoomService roomService;

    @Operation(summary = "Get room list", description = "Get paginated list of rooms in a building")
    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse getList(
            @RequestParam Long buildingId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("Get room list for building {}", buildingId);
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("room list")
                .data(roomService.findAll(buildingId, keyword, page, size))
                .build();
    }

    @Operation(summary = "Get room detail")
    @GetMapping("/{roomId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse getDetail(
            @PathVariable @Min(value = 1, message = "roomId must be >= 1") Long roomId) {
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("room detail")
                .data(roomService.findById(roomId))
                .build();
    }

    @Operation(summary = "Create room")
    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse createRoom(@RequestBody @Valid RoomCreationRequest request) {
        log.info("Creating room: {}", request.getRoomNumber());
        return ApiResponse.builder()
                .status(HttpStatus.CREATED.value())
                .message("room created successfully")
                .data(roomService.save(request))
                .build();
    }

    @Operation(summary = "Update room")
    @PutMapping("/upd")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse updateRoom(@RequestBody @Valid RoomUpdateRequest request) {
        roomService.update(request);
        return ApiResponse.builder()
                .status(HttpStatus.ACCEPTED.value())
                .message("room updated successfully")
                .build();
    }

    @Operation(summary = "Delete room (soft delete)")
    @DeleteMapping("/del/{roomId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse deleteRoom(
            @PathVariable @Min(value = 1) Long roomId) {
        roomService.delete(roomId);
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("room deleted successfully")
                .build();
    }

    @Operation(summary = "Get available rooms in a building")
    @GetMapping("/available")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse getAvailableRooms(@RequestParam Long buildingId) {
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("available rooms")
                .data(roomService.findAvailableRooms(buildingId))
                .build();
    }
}
