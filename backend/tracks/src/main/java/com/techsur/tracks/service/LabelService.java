package com.techsur.tracks.service;

import com.techsur.tracks.dto.LabelResponse;
import com.techsur.tracks.entity.Label;
import com.techsur.tracks.repository.LabelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LabelService {

    private final LabelRepository labelRepository;

    @Transactional(readOnly = true)
    public List<LabelResponse> getAllLabels() {

        return labelRepository
            .findAll(Sort.by(Sort.Direction.ASC, "id"))
            .stream()
            .map(this::toLabelResponse)
            .toList();
    }

    private LabelResponse toLabelResponse(Label label) {
        return new LabelResponse(
            label.getId(),
            label.getName()
        );
    }
}