package com.pirosha.virtual_threads.github;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class GithubController {

    private final GithubService githubService;

    @GetMapping("/{username}")
    private ResponseEntity<GithubProfile> getGithubProfile(
            @PathVariable String username
    ) {
        return ResponseEntity.ok(githubService.getUserProfile(username));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(
            @RequestParam(defaultValue = "false") boolean vt
    ) {
        if (vt) githubService.loadGithubProfilesVT();
        else githubService.loadGithubProfiles();
        return ResponseEntity.noContent().build();
    }

}
