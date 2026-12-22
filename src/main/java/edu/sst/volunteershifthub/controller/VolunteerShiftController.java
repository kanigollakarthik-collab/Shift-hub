package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing CRUD, cause-tag search, and owner lookup endpoints for volunteer shifts.
 */
@RestController
@RequestMapping("/api/listings")
public class VolunteerShiftController {

    private final VolunteerShiftService volunteerShiftService;

    public VolunteerShiftController(VolunteerShiftService volunteerShiftService) {
        this.volunteerShiftService = volunteerShiftService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody VolunteerShiftCreateRequest request) {
        return ControllerSupport.handle(() -> {
            VolunteerShiftResponse created = volunteerShiftService.create(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        });
    }

    @GetMapping
    public ResponseEntity<List<VolunteerShiftResponse>> findAll() {
        return ResponseEntity.ok(volunteerShiftService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(volunteerShiftService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> replace(
            @PathVariable Long id,
            @RequestBody VolunteerShiftReplaceRequest request) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(volunteerShiftService.replace(id, request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(
            @PathVariable Long id,
            @RequestBody VolunteerShiftPatchRequest request) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(volunteerShiftService.patch(id, request)));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByTag(@RequestParam String tag) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(volunteerShiftService.searchByTag(tag)));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<?> findByOwnerId(@PathVariable Long ownerId) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(volunteerShiftService.findByOwnerId(ownerId)));
    }
}
