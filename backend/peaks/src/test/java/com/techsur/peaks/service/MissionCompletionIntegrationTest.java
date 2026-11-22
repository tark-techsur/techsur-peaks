package com.techsur.peaks.service;

import com.techsur.peaks.entity.*;
import com.techsur.peaks.enums.*;
import com.techsur.peaks.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:completion;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000", "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false", "neon.auth.url=https://auth.example.test/neondb/auth"})
class MissionCompletionIntegrationTest {
    @Autowired MissionAssignmentService service;
    @Autowired ExplorerProgressService progress;
    @Autowired ExplorerService explorerService;
    @Autowired MissionService missionService;
    @Autowired JourneyService journeyService;
    @Autowired LabelRepository labels;
    @Autowired ExplorerRepository explorers;
    @Autowired MissionRepository missions;
    @Autowired MissionAssignmentRepository assignments;
    @Autowired TransactionTemplate transactions;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
    long explorerId;
    @BeforeEach void setup() {
        jdbc.execute("alter table missions alter column created_at set default current_timestamp");
        jdbc.execute("alter table missions alter column updated_at set default current_timestamp");
        assignments.deleteAll(); missions.deleteAll(); explorers.deleteAll();
        Explorer e = new Explorer(); e.setFirstName("Test"); e.setLastName("Explorer");
        e.setTotalMiles(490); e.setTicketsBalance(1); explorerId = explorers.saveAndFlush(e).getId();
    }
    long assignment(int miles, int tickets) {
        Mission m = new Mission(); m.setTitle("Test"); m.setDescription("Test");
        m.setDifficulty(MissionDifficulty.values()[0]); m.setStatus(MissionStatus.PUBLISHED);
        m.setMilesReward(miles); m.setTicketsReward(tickets); missions.saveAndFlush(m);
        MissionAssignment a = new MissionAssignment(); a.setMission(m);
        a.setExplorer(explorers.findById(explorerId).orElseThrow()); a.setStatus(MissionAssignmentStatus.ACTIVE);
        return assignments.saveAndFlush(a).getId();
    }
    void concurrently(long a, long b) throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            var gate = new CountDownLatch(1);
            var first = executor.submit(() -> {
                gate.await();
                service.completeAssignment(a, explorerId);
                return null;
            });
            var second = executor.submit(() -> {
                gate.await();
                service.completeAssignment(b, explorerId);
                return null;
            });
            gate.countDown(); first.get(15, TimeUnit.SECONDS); second.get(15, TimeUnit.SECONDS);
        }
    }
    @Test void duplicateConcurrentRequestsAwardOnceAndHideFromBoard() throws Exception {
        long id = assignment(30, 5);
        assertEquals(1, missionService.searchMissions(null, null, null, explorerId).size());
        concurrently(id, id);
        var e = explorers.findById(explorerId).orElseThrow();
        assertEquals(520, e.getTotalMiles()); assertEquals(6, e.getTicketsBalance());
        assertEquals(2, progress.getExplorerProgress(explorerId).level());
        assertEquals(MissionAssignmentStatus.APPROVED, assignments.findById(id).orElseThrow().getStatus());
        assertTrue(missionService.searchMissions(null, null, null, explorerId).isEmpty());
        assertEquals(1, service.getExplorerAssignments(explorerId, MissionAssignmentStatus.APPROVED).size());
    }
    @Test void boardShowsOnlyUnassignedAndOwnActiveMissions() {
        long id = assignment(20, 2);
        Explorer other = new Explorer(); other.setFirstName("Other"); other.setLastName("Explorer");
        long otherId = explorers.saveAndFlush(other).getId();
        assertEquals(1, missionService.searchMissions(null, null, null, explorerId).size());
        assertTrue(missionService.searchMissions(null, null, null, otherId).isEmpty());
        var missionId = assignments.findById(id).orElseThrow().getMission().getId();
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.acceptMission(missionId, otherId));
        service.resetAssignment(explorerId, id);
        assertEquals(1, missionService.searchMissions(null, null, null, otherId).size());
    }

    @Test @org.springframework.transaction.annotation.Transactional
    void journeysCountCompletedMissionsForEachLabelAndOnlyTheirOwner() {
        Label ai = new Label(); ai.setName("Journey test AI"); labels.saveAndFlush(ai);
        Label api = new Label(); api.setName("Journey test API"); labels.saveAndFlush(api);
        Label empty = new Label(); empty.setName("Journey test empty"); labels.saveAndFlush(empty);
        long id = assignment(20, 2);
        MissionAssignment a = assignments.findById(id).orElseThrow();
        a.getMission().getLabels().add(ai); a.getMission().getLabels().add(api);
        missions.saveAndFlush(a.getMission());
        Explorer other = new Explorer(); other.setFirstName("Other"); other.setLastName("Explorer");
        long otherId = explorers.saveAndFlush(other).getId();
        assertEquals(0, journeyService.journeys(explorerId).stream().filter(j -> j.labelId().equals(ai.getId())).findFirst().orElseThrow().completedMissions());
        service.completeAssignment(id, explorerId);
        var results = journeyService.journeys(explorerId);
        for (Label label : java.util.List.of(ai, api)) {
            var journey = results.stream().filter(j -> j.labelId().equals(label.getId())).findFirst().orElseThrow();
            assertEquals(1, journey.completedMissions());
            assertEquals(10, journey.progressPercentage());
            assertEquals("Unranked", journey.mastery());
        }
        assertEquals(0, results.stream().filter(j -> j.labelId().equals(empty.getId())).findFirst().orElseThrow().completedMissions());
        assertEquals(0, journeyService.journeys(otherId).stream().filter(j -> j.labelId().equals(ai.getId())).findFirst().orElseThrow().completedMissions());
    }

    @Test void explorerResponsesUseTheSameRankAsProgress() {
        var e = explorers.findById(explorerId).orElseThrow();
        e.setTotalMiles(12000);
        explorers.saveAndFlush(e);
        assertEquals(ExplorerRank.LEGEND, explorerService.getExplorerById(explorerId).rank());
        assertEquals(progress.getExplorerProgress(explorerId).rank(), explorerService.getAllExplorers().get(0).rank());
    }

    @Test void concurrentDifferentAssignmentsPreserveRewardsAndCapLevel() throws Exception {
        long a = assignment(14000, 3), b = assignment(1000, 4);
        concurrently(a, b);
        var e = explorers.findById(explorerId).orElseThrow();
        assertEquals(15490, e.getTotalMiles()); assertEquals(8, e.getTicketsBalance());
        assertEquals(30, progress.getExplorerProgress(explorerId).level());
        assertNull(progress.getExplorerProgress(explorerId).nextLevelMiles());
    }
    @Test void rollbackRestoresAssignmentAndRewards() {
        long id = assignment(20, 2);
        assertThrows(IllegalStateException.class, () -> transactions.executeWithoutResult(status -> {
            service.completeAssignment(id, explorerId); throw new IllegalStateException("rollback");
        }));
        assertEquals(490, explorers.findById(explorerId).orElseThrow().getTotalMiles());
        assertEquals(MissionAssignmentStatus.ACTIVE, assignments.findById(id).orElseThrow().getStatus());
    }

    @Test void foreignExplorerCannotCompleteAndResetCannotDeleteCompletedHistory() {
        long id = assignment(20, 2);
        Explorer other = new Explorer(); other.setFirstName("Other"); other.setLastName("Explorer");
        long otherId = explorers.saveAndFlush(other).getId();
        var error = assertThrows(org.springframework.web.server.ResponseStatusException.class,
            () -> service.completeAssignment(id, otherId));
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, error.getStatusCode());
        service.completeAssignment(id, explorerId);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
            () -> service.resetAssignment(explorerId, id));
        assertEquals(MissionAssignmentStatus.APPROVED, assignments.findById(id).orElseThrow().getStatus());
    }

    @Test void concurrentResetAndCompletionCannotAwardDeletedAssignment() throws Exception {
        long id = assignment(20, 2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var gate = new CountDownLatch(1);
            var completed = executor.submit(() -> {
                gate.await();
                try {
                    service.completeAssignment(id, explorerId);
                    return true;
                } catch (org.springframework.web.server.ResponseStatusException e) {
                    return false;
                }
            });
            var reset = executor.submit(() -> {
                gate.await();
                try {
                    service.resetAssignment(explorerId, id);
                    return true;
                } catch (org.springframework.web.server.ResponseStatusException e) {
                    return false;
                }
            });
            gate.countDown(); boolean didComplete = completed.get(15, TimeUnit.SECONDS); boolean didReset = reset.get(15, TimeUnit.SECONDS);
            assertNotEquals(didComplete, didReset);
            assertEquals(didComplete ? 510 : 490, explorers.findById(explorerId).orElseThrow().getTotalMiles());
            assertEquals(didComplete, assignments.findById(id).isPresent());
        }
    }
}
