package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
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
 * REST controller exposing CRUD and cause-tag search endpoints for organizer profiles.
 */
@RestController
@RequestMapping("/api/profiles")
public class OrganizerProfileController {

    private final OrganizerProfileService organizerProfileService;

    public OrganizerProfileController(OrganizerProfileService organizerProfileService) {
        this.organizerProfileService = organizerProfileService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody OrganizerProfileCreateRequest request) {
        return ControllerSupport.handle(() -> {
            OrganizerProfileResponse created = organizerProfileService.create(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        });
    }

    @GetMapping
    public ResponseEntity<List<OrganizerProfileResponse>> findAll() {
        return ResponseEntity.ok(organizerProfileService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(organizerProfileService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> replace(
            @PathVariable Long id,
            @RequestBody OrganizerProfileReplaceRequest request) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(organizerProfileService.replace(id, request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(
            @PathVariable Long id,
            @RequestBody OrganizerProfilePatchRequest request) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(organizerProfileService.patch(id, request)));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByTag(@RequestParam String tag) {
        return ControllerSupport.handle(() -> ResponseEntity.ok(organizerProfileService.searchByTag(tag)));
    }
}
