package com.techsur.tracks.service;

import com.techsur.tracks.dto.TravelerInfoUpdateRequest;
import com.techsur.tracks.dto.TravelerResponse;
import com.techsur.tracks.entity.Label;
import com.techsur.tracks.entity.Traveler;
import com.techsur.tracks.repository.LabelRepository;
import com.techsur.tracks.repository.TravelerRepository;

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
public class TravelerService {

    private final TravelerRepository travelerRepository;
    private final LabelRepository labelRepository;

    @Transactional(readOnly = true)
    public TravelerResponse getTravelerById(Long id) {

        Traveler traveler = travelerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Traveler not found with ID: " + id
            ));

        return toTravelerResponse(traveler);
    }

    @Transactional(readOnly = true)
    public List<TravelerResponse> getAllTravelers() {

        return travelerRepository
            .findAll(Sort.by("lastName", "firstName"))
            .stream()
            .map(this::toTravelerResponse)
            .toList();
    }

    @Transactional
    public TravelerResponse updateTraveler(
            Long id,
            TravelerInfoUpdateRequest request) {

        Traveler traveler = travelerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Traveler not found with ID: " + id
            ));

        if (request.firstName() != null) {
            traveler.setFirstName(request.firstName());
        }

        if (request.lastName() != null) {
            traveler.setLastName(request.lastName());
        }

        if (request.jobTitle() != null) {
            traveler.setJobTitle(request.jobTitle());
        }

        if (request.location() != null) {
            traveler.setLocation(request.location());
        }

        if (request.bio() != null) {
            traveler.setBio(request.bio());
        }

        if (request.profileImageUrl() != null) {
            traveler.setProfileImageUrl(request.profileImageUrl());
        }

        travelerRepository.flush();

        return toTravelerResponse(traveler);
    }

    @Transactional
    public TravelerResponse updateTravelerLabels(
            Long id,
            Set<Long> labelIds) {

        Traveler traveler = travelerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Traveler not found with ID: " + id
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
        traveler.getLabels().addAll(labels);
        traveler.setUpdatedAt(OffsetDateTime.now());
        travelerRepository.flush();

        return toTravelerResponse(traveler);
    }

    private TravelerResponse toTravelerResponse(Traveler traveler) {

        return new TravelerResponse(
            traveler.getId(),
            traveler.getFirstName(),
            traveler.getLastName(),
            traveler.getJobTitle(),
            traveler.getLocation(),
            traveler.getProfileImageUrl(),
            traveler.getBio(),
            traveler.getTotalMiles(),
            traveler.getTicketsBalance(),
            traveler.getLabels()
                .stream()
                .map(Label::getName)
                .sorted()
                .toList(),
            traveler.getCreatedAt(),
            traveler.getUpdatedAt()
        );
    }
}