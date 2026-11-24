package com.techsur.peaks.controller;

import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.ExpeditionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expeditions")
@RequiredArgsConstructor
public class ExpeditionController {
    private final ExpeditionService expeditions;
    private final CurrentExplorer current;
    record Confirmation(
        String comment
    ) {}

    @GetMapping public ExpeditionService.Board board() {
        return expeditions.board(current.get().getId());
    }

    @PostMapping("/{id}/join")
    public void join(@PathVariable long id) {
        expeditions.join(id, current.get().getId());
    }

    @PostMapping("/{id}/leave")
    public void leave(@PathVariable long id) {
        expeditions.leave(id, current.get().getId());
    }
   
    @PostMapping("/{id}/confirm")
    public void confirm(@PathVariable long id, @RequestBody Confirmation confirmation) {
        expeditions.confirm(id, current.get().getId(), confirmation.comment());
    }
   
    @PostMapping("/{id}/complete")
    public void complete(@PathVariable long id) {
        expeditions.complete(id, current.get().getId());
    }
}
