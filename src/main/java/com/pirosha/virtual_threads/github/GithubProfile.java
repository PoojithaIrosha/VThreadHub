package com.pirosha.virtual_threads.github;

public record GithubProfile(
        String login,
        String name,
        String bio,
        String avatar_url,
        String html_url,
        String company,
        String location,
        String blog,
        Integer public_repos,
        Integer followers,
        Integer following
) {
}
