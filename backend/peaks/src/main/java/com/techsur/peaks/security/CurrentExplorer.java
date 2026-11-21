package com.techsur.peaks.security;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.repository.ExplorerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CurrentExplorer {
    private final ExplorerRepository explorers;
    public String subject() {
        return ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getSubject();
    }
    public Explorer get() {
        return explorers.findByAuthUserId(subject()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Complete your explorer profile first"));
    }
    public void requireOwner(Long id) {
        if (!get().getId().equals(id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
