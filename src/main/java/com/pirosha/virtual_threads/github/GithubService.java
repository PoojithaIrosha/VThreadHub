package com.pirosha.virtual_threads.github;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
@Getter
@Slf4j
public class GithubService {

    private final RestClient githubRestClient;

    private Map<String, GithubProfile> profiles = new HashMap<>();

    @PostConstruct
    public void init() {
        List.of(
                "PoojithaIrosha",
                "octocat",
                "github",
                "spring-projects",
                "openjdk",
                "apache",
                "eclipse",
                "kubernetes",
                "docker",
                "nodejs",
                "angular",
                "microsoft",
                "google",
                "mozilla",
                "python",
                "rust-lang",
                "golang",
                "freeCodeCamp",
                "TheAlgorithms",
                "vercel"
        ).forEach(username -> profiles.put(username, null));
    }

    public GithubProfile getUserProfile(String username) {
        long t0 = System.currentTimeMillis();
        try {
            GithubProfile profile = githubRestClient
                    .get()
                    .uri("/users/{username}", username)
                    .retrieve()
                    .body(GithubProfile.class);
            profiles.put(username, profile);
            return profile;
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("GitHub user not found: {}", username);
            return null;
        }
    }

    public void loadGithubProfilesVT() {
        long start = System.nanoTime();
        log.debug("Started loading GitHub profiles with Virtual Threads");

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<GithubProfile>> futures = profiles.keySet().stream()
                    .map(username -> executor.submit(() -> getUserProfile(username)))
                    .toList();

            for (Future<GithubProfile> profileFuture : futures) {
                try {
                    profileFuture.get();
                } catch (ExecutionException e) {
                    log.error("Failed to load GitHub profile", e.getCause());
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("Loading GitHub profiles was interrupted");
        }

        double elapsedSeconds = (System.nanoTime() - start) / 1_000_000_000.0;
        log.debug("Finished loading GitHub profiles with Virtual Threads. Total time: {} seconds", elapsedSeconds);
    }

    public void loadGithubProfiles() {
        long start = System.nanoTime();
        log.debug("Started loading GitHub profiles");

        profiles.forEach((key, value)-> {
            getUserProfile(key);
        });

        long end = System.nanoTime();

        long elapsedNanos = end - start;
        double elapsedSeconds = elapsedNanos / 1_000_000_000.0;

        log.debug("Finished loading GitHub profiles. Total time: {} seconds",
                elapsedSeconds);
    }

}
