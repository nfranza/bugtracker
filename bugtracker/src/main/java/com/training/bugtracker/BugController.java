package com.training.bugtracker;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.aspectj.weaver.Iterators.one;


@RestController
@RequestMapping("/bugs")
public class BugController {
    private final BugRepository bugRepository;

    private static final Map<String, String> NEXT = Map.of(
            "OPEN", "IN_PROGRESS",
            "IN_PROGRESS", "CLOSED",
            "CLOSED", "OPEN"
    );

    public BugController(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    @GetMapping
    public List<Bug> all() {
        return bugRepository.findAll();
    }

    @PostMapping
    public Bug create(@Valid @RequestBody Bug bug) {
        bug.setStatus("OPEN");
        return bugRepository.save(bug);
    }

    @GetMapping("/{id}")
    public Bug getBugById(@PathVariable Long id) {
        return bugRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PatchMapping("/{id}/status")
    public Bug changeStatus(@PathVariable Long id, @RequestParam String value){
        Bug bug = getBugById(id);
        if(!value.equals(NEXT.get(bug.getStatus())))
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        bug.setStatus(value);
        return bugRepository.save(bug);
    }

}
