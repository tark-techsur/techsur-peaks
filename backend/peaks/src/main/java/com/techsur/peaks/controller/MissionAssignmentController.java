package com.techsur.peaks.controller;

import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.dto.MissionAssignmentResponse;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.service.MissionAssignmentResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MissionAssignmentController {
    
    private final MissionAssignmentResponseService assignmentService;
    private final CurrentExplorer current;

    @PostMapping("/missions/{missionId}/assign-mission")
    @ResponseStatus(HttpStatus.CREATED)
    public MissionAssignmentResponse acceptMission(@PathVariable Long missionId) {
        return assignmentService.acceptMission(missionId, current.get().getId());
    }

    @PostMapping("/assignments/{assignmentId}/complete")
    public MissionAssignmentResponse completeAssignment(@PathVariable Long assignmentId) {
        return assignmentService.completeAssignment(assignmentId, current.get().getId());
    }

    @GetMapping("/explorers/{explorerId}/get-assignments")
    public List<MissionAssignmentResponse> getExplorerAssignments(@PathVariable Long explorerId,
            @RequestParam(required = false) String status) {
        current.requireOwner(explorerId);
        MissionAssignmentStatus parsedStatus = null;
        if (status != null) {
            try {
                parsedStatus = MissionAssignmentStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid assignment status: " + status);
            }
        }
        return assignmentService.getExplorerAssignments(explorerId, parsedStatus);
    }

    @DeleteMapping("/explorers/{explorerId}/reset-assignment/{assignmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetAssignment(@PathVariable Long explorerId, @PathVariable Long assignmentId) {
        current.requireOwner(explorerId);
        assignmentService.resetAssignment(explorerId, assignmentId);
    }
}
