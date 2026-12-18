package com.techsur.peaks.service;

import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.enums.MissionType;
import com.techsur.peaks.repository.MissionAssignmentRepository;
import com.techsur.peaks.repository.MissionRepository;
import com.techsur.peaks.repository.ExplorerRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MissionAssignmentServiceTest {
    private MissionRepository missions;
    private ExplorerRepository explorers;
    private MissionAssignmentRepository assignments;
    private MissionAssignmentService service;

    @BeforeEach
    void setUp() {
        missions = mock(MissionRepository.class);
        explorers = mock(ExplorerRepository.class);
        assignments = mock(MissionAssignmentRepository.class);
        service = new MissionAssignmentService(missions, explorers, assignments);
    }

    private Mission publishedMission() {
        Mission mission = new Mission();
        mission.setId(1L);
        mission.setStatus(MissionStatus.PUBLISHED);
        when(missions.findWithLockById(1L)).thenReturn(Optional.of(mission));
        return mission;
    }

    private Explorer explorer() {
        Explorer explorer = new Explorer();
        explorer.setId(2L);
        explorer.setTotalMiles(100);
        explorer.setTicketsBalance(20);
        when(explorers.findById(2L)).thenReturn(Optional.of(explorer));
        return explorer;
    }

    @Test
    void acceptsPublishedMissionWithoutAwardingRewards() {
        Mission mission = publishedMission();
        Explorer explorer = explorer();
        when(assignments.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        MissionAssignment result = service.acceptMission(1L, 2L);

        assertSame(mission, result.getMission());
        assertSame(explorer, result.getExplorer());
        assertEquals(MissionAssignmentStatus.ACTIVE, result.getStatus());
        assertNotNull(result.getAcceptedAt());
        assertEquals(100, explorer.getTotalMiles());
        assertEquals(20, explorer.getTicketsBalance());
    }

    @Test
    void rejectsExpeditionUntilGroupWorkflowIsAvailable() {
        publishedMission().setMissionType(MissionType.EXPEDITION);
        explorer();
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.acceptMission(1L, 2L)).getStatusCode());
        verify(assignments, never()).saveAndFlush(any());
    }

    @Test
    void rejectsMissingMissionOrExplorer() {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.acceptMission(1L, 2L)).getStatusCode());
        publishedMission();
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.acceptMission(1L, 2L)).getStatusCode());
        verify(assignments, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @EnumSource(value = MissionStatus.class, names = {"ACTIVE", "ARCHIVED"})
    void rejectsUnpublishedMission(MissionStatus status) {
        publishedMission().setStatus(status);
        explorer();
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.acceptMission(1L, 2L)).getStatusCode());
        verify(assignments, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @EnumSource(MissionAssignmentStatus.class)
    void rejectsExistingAssignmentRegardlessOfStatus(MissionAssignmentStatus status) {
        publishedMission();
        explorer();
        // The existence query deliberately does not filter by assignment status.
        when(assignments.existsByMissionId(1L)).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.acceptMission(1L, 2L)).getStatusCode());
        verify(assignments, never()).saveAndFlush(any());
    }

    @Test
    void translatesUniqueViolationFromConcurrentInsert() {
        publishedMission();
        explorer();
        var violation = new ConstraintViolationException("duplicate", new SQLException("duplicate", "23505"),
            "mission_assignments_mission_id_key");
        when(assignments.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate", violation));
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.acceptMission(1L, 2L)).getStatusCode());
    }

    @Test
    void doesNotHideOtherIntegrityErrors() {
        publishedMission();
        explorer();
        var error = new DataIntegrityViolationException("another constraint");
        when(assignments.saveAndFlush(any())).thenThrow(error);
        assertSame(error, assertThrows(DataIntegrityViolationException.class, () -> service.acceptMission(1L, 2L)));
    }

    @Test
    void retrievesAssignmentsWithOptionalStatus() {
        when(explorers.existsById(2L)).thenReturn(true);
        MissionAssignment assignment = new MissionAssignment();
        when(assignments.findByExplorerId(2L)).thenReturn(List.of(assignment));
        when(assignments.findByExplorerIdAndStatus(2L, MissionAssignmentStatus.SUBMITTED))
            .thenReturn(List.of(assignment));
        assertEquals(List.of(assignment), service.getExplorerAssignments(2L));
        assertEquals(List.of(assignment), service.getExplorerAssignments(2L, MissionAssignmentStatus.SUBMITTED));
    }

    @Test
    void rejectsAssignmentLookupForMissingExplorer() {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.getExplorerAssignments(2L)).getStatusCode());
        verifyNoInteractions(assignments);
    }

    @Test
    void resetsOnlyTheExplorersActiveAssignment() {
        Mission mission = publishedMission();
        Explorer explorer = explorer();
        MissionAssignment assignment = new MissionAssignment();
        assignment.setMission(mission);
        assignment.setExplorer(explorer);
        when(assignments.findById(3L)).thenReturn(Optional.of(assignment));
        when(assignments.deleteByIdAndExplorerIdAndStatus(3L, 2L, MissionAssignmentStatus.ACTIVE)).thenReturn(1);

        service.resetAssignment(2L, 3L);

        verify(missions).findWithLockById(1L);
        verify(assignments).deleteByIdAndExplorerIdAndStatus(3L, 2L, MissionAssignmentStatus.ACTIVE);
        assertEquals(100, explorer.getTotalMiles());
        assertEquals(20, explorer.getTicketsBalance());
    }

    @Test
    void rejectsResetWhenAssignmentIsNotActiveOrBelongsToAnotherExplorer() {
        Mission mission = publishedMission();
        Explorer explorer = explorer();
        MissionAssignment assignment = new MissionAssignment();
        assignment.setMission(mission);
        assignment.setExplorer(explorer);
        when(assignments.findById(3L)).thenReturn(Optional.of(assignment));
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.resetAssignment(9L, 3L)).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.resetAssignment(2L, 3L)).getStatusCode());
        verify(assignments).deleteByIdAndExplorerIdAndStatus(3L, 2L, MissionAssignmentStatus.ACTIVE);
    }

    @Test
    void completesAndAwardsExactlyOnce() {
        Mission mission = publishedMission();
        mission.setMilesReward(500); mission.setTicketsReward(7);
        Explorer explorer = explorer();
        MissionAssignment assignment = new MissionAssignment();
        assignment.setMission(mission); assignment.setExplorer(explorer);
        assignment.setStatus(MissionAssignmentStatus.ACTIVE);
        when(assignments.findWithLockByIdAndExplorerId(3L, 2L)).thenReturn(Optional.of(assignment));
        when(explorers.findWithLockById(2L)).thenReturn(Optional.of(explorer));
        service.completeAssignment(3L, 2L);
        var approvedAt = assignment.getApprovedAt();
        service.completeAssignment(3L, 2L);
        assertEquals(MissionAssignmentStatus.APPROVED, assignment.getStatus());
        assertNotNull(approvedAt); assertEquals(approvedAt, assignment.getApprovedAt());
        assertEquals(600, explorer.getTotalMiles()); assertEquals(27, explorer.getTicketsBalance());
        verify(explorers, times(1)).findWithLockById(2L);
    }

    @Test
    void rejectsMissingForeignAndSubmittedAssignments() {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.completeAssignment(3L, 9L)).getStatusCode());
        MissionAssignment assignment = new MissionAssignment();
        assignment.setStatus(MissionAssignmentStatus.SUBMITTED);
        when(assignments.findWithLockByIdAndExplorerId(3L, 2L)).thenReturn(Optional.of(assignment));
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.completeAssignment(3L, 2L)).getStatusCode());
        verify(explorers, never()).findWithLockById(any());
    }
}
