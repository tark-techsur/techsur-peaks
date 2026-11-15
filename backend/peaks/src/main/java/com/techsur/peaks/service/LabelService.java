package com.techsur.peaks.service;

import com.techsur.peaks.dto.LabelResponse;
import com.techsur.peaks.entity.Label;
import com.techsur.peaks.repository.LabelRepository;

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