package com.techsur.peaks.service;

import com.techsur.peaks.entity.*;
import com.techsur.peaks.enums.*;
import com.techsur.peaks.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:featured;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false", "neon.auth.url=https://auth.example.test/neondb/auth"})
class FeaturedJourneyMasteryIntegrationTest {
    @Autowired FeaturedJourneyMasteryService service;
    @Autowired ExplorerRepository explorers;
    @Autowired LabelRepository labels;
    @Autowired MissionRepository missions;
    @Autowired MissionAssignmentRepository assignments;
    @Autowired MissionParticipantRepository participants;
    @Autowired JdbcTemplate jdbc;

    private Explorer explorer(String name) {
        Explorer explorer = new Explorer(); explorer.setFirstName(name); explorer.setLastName("Explorer");
        return explorers.saveAndFlush(explorer);
    }
    private Label label(String name) { Label label = new Label(); label.setName(name); return labels.saveAndFlush(label); }
    private void complete(Explorer owner, Label label, MissionType type, Explorer participant) {
        Mission mission = new Mission(); mission.setTitle("Test mission"); mission.setDescription("Test");
        mission.setDifficulty(MissionDifficulty.BEGINNER); mission.setStatus(MissionStatus.PUBLISHED);
        mission.setMissionType(type); mission.setMilesReward(10); mission.setTicketsReward(1);
        mission.getLabels().add(label); missions.saveAndFlush(mission);
        MissionAssignment assignment = new MissionAssignment(); assignment.setMission(mission); assignment.setExplorer(owner);
        assignment.setStatus(MissionAssignmentStatus.APPROVED); assignments.saveAndFlush(assignment);
        if (participant != null) {
            MissionParticipant member = new MissionParticipant(); member.setAssignmentId(assignment.getId());
            member.setExplorerId(participant.getId()); member.setJoinedAt(OffsetDateTime.now()); participants.saveAndFlush(member);
        }
    }

    @Test void selectionRequiresEarnedMasteryAndUpdatesAsProgressChanges() {
        jdbc.execute("alter table missions alter column created_at set default current_timestamp");
        jdbc.execute("alter table missions alter column updated_at set default current_timestamp");
        Explorer alice = explorer("Alice"), bob = explorer("Bob");
        Label react = label("Featured React"), api = label("Featured API");
        complete(alice, react, MissionType.SOLO, null);
        assertThrows(ResponseStatusException.class, () -> service.save(alice.getId(), List.of(react.getId())));
        complete(alice, react, MissionType.SOLO, null);
        service.save(alice.getId(), List.of(react.getId()));
        assertEquals("Bronze", service.list().get(0).mastery());
        assertThrows(ResponseStatusException.class, () -> service.save(bob.getId(), List.of(react.getId())));
        assertThrows(ResponseStatusException.class, () -> service.save(alice.getId(), List.of(react.getId(), react.getId())));
        assertThrows(ResponseStatusException.class, () -> service.save(alice.getId(), List.of(react.getId(), api.getId())));
        assertThrows(ResponseStatusException.class, () -> service.save(alice.getId(), List.of(1L, 2L, 3L, 4L)));
        assertEquals(1, service.list().size());
        complete(alice, react, MissionType.SOLO, null);
        complete(alice, react, MissionType.SOLO, null);
        assertEquals("Silver", service.list().get(0).mastery());
        complete(alice, api, MissionType.EXPEDITION, bob);
        complete(alice, api, MissionType.EXPEDITION, bob);
        service.save(bob.getId(), List.of(api.getId()));
        assertTrue(service.list().stream().anyMatch(item -> item.explorerId() == bob.getId() && item.labelId() == api.getId() && item.mastery().equals("Bronze")));
        service.save(alice.getId(), List.of());
        assertTrue(service.list().stream().noneMatch(item -> item.explorerId() == alice.getId()));
    }
}
