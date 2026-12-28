package com.training.bugtracker;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bugs")
public class BugController {
    private final BugRepository bugRepository;

    public BugController(BugRepository bugRepository) {
        this.bugRepository = bugRepository;
    }

    @GetMapping
    public List<Bug> all() {
        return bugRepository.findAll();
    }

    @PostMapping
    public Bug create(@RequestBody Bug bug) {
        return bugRepository.save(bug);
    }

}
