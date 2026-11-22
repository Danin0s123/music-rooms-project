package com.example.project.controller;

import com.example.project.dto.RoomEquipmentRequest;
import com.example.project.dto.RoomRequest;
import com.example.project.dto.RoomResponse;
import com.example.project.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** כל החדרים. ?acoustics=אולפן לסינון, ?all=true כולל חדרים מושבתים */
    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAll(@RequestParam(required = false) String acoustics,
                                                     @RequestParam(defaultValue = "false") boolean all) {
        return ResponseEntity.ok(roomService.getAll(acoustics, !all));
    }

    /** דרישה 1 + 5: חדרים פנויים לפי תאריך ושעה, עם סינון אופציונלי לפי ציוד ואקוסטיקה */
    @GetMapping("/available")
    public ResponseEntity<List<RoomResponse>> getAvailable(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(required = false) Integer equipmentId,
            @RequestParam(required = false) String acoustics) {
        return ResponseEntity.ok(roomService.getAvailable(start, end, equipmentId, acoustics));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(roomService.getById(id));
    }

    @PostMapping
    public ResponseEntity<RoomResponse> create(@Valid @RequestBody RoomRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomResponse> update(@PathVariable Integer id, @Valid @RequestBody RoomRequest req) {
        return ResponseEntity.ok(roomService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** הוספה או עדכון של ציוד בחדר (כמות ומצב: תקין / חסר / בתיקון) */
    @PutMapping("/{roomId}/equipment/{equipmentId}")
    public ResponseEntity<RoomResponse> setEquipment(@PathVariable Integer roomId, @PathVariable Integer equipmentId,
                                                     @Valid @RequestBody RoomEquipmentRequest req) {
        return ResponseEntity.ok(roomService.setEquipment(roomId, equipmentId, req));
    }

    @DeleteMapping("/{roomId}/equipment/{equipmentId}")
    public ResponseEntity<Void> removeEquipment(@PathVariable Integer roomId, @PathVariable Integer equipmentId) {
        roomService.removeEquipment(roomId, equipmentId);
        return ResponseEntity.noContent().build();
    }
}
