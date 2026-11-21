package com.techsur.peaks.service;

import com.techsur.peaks.dto.ExplorerInfoUpdateRequest;
import com.techsur.peaks.dto.ExplorerResponse;
import com.techsur.peaks.dto.ExplorerOnboardingRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import com.techsur.peaks.entity.Label;
import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.enums.ExplorerRank;
import com.techsur.peaks.repository.LabelRepository;
import com.techsur.peaks.repository.ExplorerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExplorerService {

    private final ExplorerRepository explorerRepository;
    private final LabelRepository labelRepository;
    private final JdbcTemplate jdbc;

    @Transactional
    public ExplorerResponse createForAuthUser(String subject, ExplorerOnboardingRequest request) {
        jdbc.update("INSERT INTO explorers (auth_user_id, first_name, last_name, job_title, location, bio) VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (auth_user_id) DO NOTHING",
            subject, request.firstName().trim(), request.lastName().trim(),
            blankToNull(request.jobTitle()), blankToNull(request.location()), blankToNull(request.bio()));
        return toExplorerResponse(explorerRepository.findByAuthUserId(subject).orElseThrow());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Transactional(readOnly = true)
    public ExplorerResponse getExplorerById(Long id) {

        Explorer explorer = explorerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Explorer not found with ID: " + id
            ));

        return toExplorerResponse(explorer);
    }

    @Transactional(readOnly = true)
    public List<ExplorerResponse> getAllExplorers() {

        return explorerRepository
            .findAll(Sort.by("lastName", "firstName"))
            .stream()
            .map(this::toExplorerResponse)
            .toList();
    }

    @Transactional
    public ExplorerResponse updateExplorer(
            Long id,
            ExplorerInfoUpdateRequest request) {

        Explorer explorer = explorerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Explorer not found with ID: " + id
            ));

        if (request.firstName() != null) {
            explorer.setFirstName(request.firstName());
        }

        if (request.lastName() != null) {
            explorer.setLastName(request.lastName());
        }

        if (request.jobTitle() != null) {
            explorer.setJobTitle(request.jobTitle());
        }

        if (request.location() != null) {
            explorer.setLocation(request.location());
        }

        if (request.bio() != null) {
            explorer.setBio(request.bio());
        }

        if (request.profileImageUrl() != null) {
            explorer.setProfileImageUrl(request.profileImageUrl());
        }

        explorerRepository.flush();

        return toExplorerResponse(explorer);
    }

    @Transactional
    public ExplorerResponse updateExplorerLabels(
            Long id,
            Set<Long> labelIds) {

        Explorer explorer = explorerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Explorer not found with ID: " + id
            ));

        Set<Label> labels = new HashSet<>(
            labelRepository.findAllById(labelIds)
        );

        if (labels.size() != labelIds.size()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "One or more Label IDs are invalid"
            );
        }

        // add to existing Labels instead of replacing them
        explorer.getLabels().addAll(labels);
        explorer.setUpdatedAt(OffsetDateTime.now());
        explorerRepository.flush();

        return toExplorerResponse(explorer);
    }

    private ExplorerResponse toExplorerResponse(Explorer explorer) {

        return new ExplorerResponse(
            explorer.getId(),
            explorer.getFirstName(),
            explorer.getLastName(),
            explorer.getJobTitle(),
            explorer.getLocation(),
            explorer.getProfileImageUrl(),
            explorer.getBio(),
            explorer.getTotalMiles(),
            ExplorerRank.fromLevel(ExplorerProgressService.calculateLevel(explorer.getTotalMiles())),
            explorer.getTicketsBalance(),
            explorer.getLabels()
                .stream()
                .map(Label::getName)
                .sorted()
                .toList(),
            explorer.getCreatedAt(),
            explorer.getUpdatedAt()
        );
    }
}