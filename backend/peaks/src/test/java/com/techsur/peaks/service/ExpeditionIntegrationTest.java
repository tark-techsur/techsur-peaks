package com.techsur.peaks.service;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.entity.Label;
import com.techsur.peaks.enums.*;
import com.techsur.peaks.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:expedition;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false", "neon.auth.url=https://auth.example.test/neondb/auth"})
class ExpeditionIntegrationTest {
    @Autowired ExpeditionService service;
    @Autowired ExplorerRepository explorers;
    @Autowired MissionRepository missions;
    @Autowired MissionAssignmentRepository assignments;
    @Autowired LabelRepository labels;
    @Autowired JourneyService journeys;
    @Autowired JdbcTemplate jdbc;

    private Explorer explorer(String name) {
        Explorer e = new Explorer(); e.setFirstName(name); e.setLastName("Explorer");
        return explorers.saveAndFlush(e);
    }
    private Mission mission(MissionType type) {
        Mission m = new Mission(); m.setTitle(type.name()); m.setDescription("Test");
        m.setDifficulty(MissionDifficulty.BEGINNER); m.setMissionType(type); m.setStatus(MissionStatus.PUBLISHED);
        m.setMilesReward(100); m.setTicketsReward(10); return missions.saveAndFlush(m);
    }
    private void qualify(Explorer e) {
        MissionAssignment a = new MissionAssignment(); a.setMission(mission(MissionType.SOLO));
        a.setExplorer(e); a.setStatus(MissionAssignmentStatus.APPROVED); assignments.saveAndFlush(a);
    }

    @Test void teamMustQualifyAndConfirmBeforeRewardsAreAwardedOnce() {
        jdbc.execute("alter table missions alter column created_at set default current_timestamp");
        jdbc.execute("alter table missions alter column updated_at set default current_timestamp");
        jdbc.execute("create table if not exists mission_rewards (assignment_id bigint not null, explorer_id bigint not null, miles_awarded integer not null, tickets_awarded integer not null, awarded_at timestamp with time zone default current_timestamp, primary key (assignment_id, explorer_id))");
        Explorer first = explorer("First"), second = explorer("Second"), outsider = explorer("Outsider");
        qualify(first); qualify(second);
        Mission expedition = mission(MissionType.EXPEDITION);
        Label label = new Label(); label.setName("Expedition integration label"); labels.saveAndFlush(label);
        expedition.getLabels().add(label); missions.saveAndFlush(expedition);
        long id = expedition.getId();
        assertThrows(ResponseStatusException.class, () -> service.join(id, outsider.getId()));
        service.join(id, first.getId());
        assertThrows(ResponseStatusException.class, () -> service.confirm(id, first.getId(), "Done"));
        service.join(id, second.getId());
        assertThrows(ResponseStatusException.class, () -> service.complete(id, first.getId()));
        assertThrows(ResponseStatusException.class, () -> service.confirm(id, first.getId(), " "));
        service.confirm(id, first.getId(), "Implemented the API");
        assertThrows(ResponseStatusException.class, () -> service.leave(id, second.getId()));
        service.confirm(id, second.getId(), "Reviewed and tested");
        service.complete(id, second.getId());
        service.complete(id, first.getId());
        assertEquals(100, explorers.findById(first.getId()).orElseThrow().getTotalMiles());
        assertEquals(100, explorers.findById(second.getId()).orElseThrow().getTotalMiles());
        assertEquals(10, explorers.findById(first.getId()).orElseThrow().getTicketsBalance());
        assertEquals(2, jdbc.queryForObject("select count(*) from mission_rewards", Integer.class));
        assertEquals(1, journeys.journeys(first.getId()).stream().filter(j -> j.labelId().equals(label.getId())).findFirst().orElseThrow().completedMissions());
        assertEquals(1, journeys.journeys(second.getId()).stream().filter(j -> j.labelId().equals(label.getId())).findFirst().orElseThrow().completedMissions());
    }

    @Test void limitsTeamSizeAndReopensAfterEveryoneLeaves() {
        jdbc.execute("alter table missions alter column created_at set default current_timestamp");
        jdbc.execute("alter table missions alter column updated_at set default current_timestamp");
        Explorer[] team = new Explorer[5];
        for (int i = 0; i < team.length; i++) { team[i] = explorer("Member" + i); qualify(team[i]); }
        long missionId = mission(MissionType.EXPEDITION).getId();
        for (int i = 0; i < 4; i++) service.join(missionId, team[i].getId());
        assertThrows(ResponseStatusException.class, () -> service.join(missionId, team[4].getId()));
        for (int i = 0; i < 4; i++) service.leave(missionId, team[i].getId());
        assertTrue(assignments.findByMissionId(missionId).isEmpty());
        service.join(missionId, team[4].getId());
        assertEquals(1, service.board(team[4].getId()).expeditions().stream().filter(e -> e.missionId() == missionId).findFirst().orElseThrow().participants().size());
    }

    @Test void concurrentJoinsCannotOverfillAnExpedition() throws Exception {
        jdbc.execute("alter table missions alter column created_at set default current_timestamp");
        jdbc.execute("alter table missions alter column updated_at set default current_timestamp");
        Explorer[] team = new Explorer[5];
        for (int i = 0; i < team.length; i++) { team[i] = explorer("Concurrent" + i); qualify(team[i]); }
        long missionId = mission(MissionType.EXPEDITION).getId();
        var gate = new java.util.concurrent.CountDownLatch(1);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(5)) {
            var futures = java.util.Arrays.stream(team).map(e -> pool.submit(() -> {
                gate.await();
                try { service.join(missionId, e.getId()); return true; }
                catch (ResponseStatusException ex) { return false; }
            })).toList();
            gate.countDown();
            int joined = 0;
            for (var future : futures) if (future.get(15, java.util.concurrent.TimeUnit.SECONDS)) joined++;
            assertEquals(4, joined);
        }
        assertEquals(4, service.board(team[0].getId()).expeditions().stream().filter(e -> e.missionId() == missionId).findFirst().orElseThrow().participants().size());
    }
}
