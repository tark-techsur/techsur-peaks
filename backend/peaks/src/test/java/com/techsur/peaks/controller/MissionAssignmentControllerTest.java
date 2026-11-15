package com.techsur.peaks.controller;

import com.techsur.peaks.dto.MissionAssignmentResponse;
import com.techsur.peaks.dto.MissionSummaryResponse;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.enums.MissionDifficulty;
import com.techsur.peaks.service.MissionAssignmentResponseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MissionAssignmentControllerTest {
    private MissionAssignmentResponseService service;
    private MockMvc mvc;
    private MissionAssignmentResponse response;

    @BeforeEach
    void setUp() {
        service = mock(MissionAssignmentResponseService.class);
        mvc = MockMvcBuilders.standaloneSetup(new MissionAssignmentController(service)).build();
        response = new MissionAssignmentResponse(3L, 2L, MissionAssignmentStatus.ACTIVE,
            OffsetDateTime.parse("2026-01-01T12:00:00Z"),
            new MissionSummaryResponse(1L, "Build an API", MissionDifficulty.BEGINNER, 50, 10));
    }

    @Test
    void resetsAssignment() throws Exception {
        mvc.perform(delete("/api/explorers/2/reset-assignment/3"))
            .andExpect(status().isNoContent());
        verify(service).resetAssignment(2L, 3L);
    }

    @Test
    void acceptsMissionAndReturnsAssignment() throws Exception {
        when(service.acceptMission(1L, 2L)).thenReturn(response);
        mvc.perform(post("/api/missions/1/assign-mission").contentType(MediaType.APPLICATION_JSON)
                .content("{\"explorerId\":2}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(3))
            .andExpect(jsonPath("$.explorerId").value(2))
            .andExpect(jsonPath("$.status").value("Active"))
            .andExpect(jsonPath("$.mission.title").value("Build an API"))
            .andExpect(jsonPath("$.mission.difficulty").value("Beginner"))
            .andExpect(jsonPath("$.mission.milesReward").value(50))
            .andExpect(jsonPath("$.mission.ticketsReward").value(10));
    }

    @Test
    void rejectsMissingOrInvalidExplorerId() throws Exception {
        for (String body : List.of("{}", "{\"explorerId\":null}", "{\"explorerId\":0}", "{")) {
            mvc.perform(post("/api/missions/1/assign-mission").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void preservesNotFoundAndConflictOnAcceptance() throws Exception {
        when(service.acceptMission(1L, 2L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mvc.perform(post("/api/missions/1/assign-mission").contentType(MediaType.APPLICATION_JSON)
                .content("{\"explorerId\":2}"))
            .andExpect(status().isNotFound());
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT)).when(service).acceptMission(1L, 2L);
        mvc.perform(post("/api/missions/1/assign-mission").contentType(MediaType.APPLICATION_JSON)
                .content("{\"explorerId\":2}"))
            .andExpect(status().isConflict());
    }

    @Test
    void listsAssignmentsAndFiltersStatus() throws Exception {
        when(service.getExplorerAssignments(2L, null)).thenReturn(List.of(response));
        when(service.getExplorerAssignments(2L, MissionAssignmentStatus.ACTIVE)).thenReturn(List.of(response));
        mvc.perform(get("/api/explorers/2/get-assignments"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].mission.id").value(1));
        mvc.perform(get("/api/explorers/2/get-assignments").param("status", " active "))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("Active"));
        for (MissionAssignmentStatus status : MissionAssignmentStatus.values()) {
            mvc.perform(get("/api/explorers/2/get-assignments").param("status", status.name()))
                .andExpect(status().isOk());
            verify(service, atLeastOnce()).getExplorerAssignments(2L, status);
        }
    }

    @Test
    void rejectsInvalidStatusAndMissingExplorer() throws Exception {
        mvc.perform(get("/api/explorers/2/get-assignments").param("status", ""))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/explorers/2/get-assignments").param("status", "UNKNOWN"))
            .andExpect(status().isBadRequest());
        when(service.getExplorerAssignments(2L, null)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mvc.perform(get("/api/explorers/2/get-assignments")).andExpect(status().isNotFound());
    }
}
