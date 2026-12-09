package com.pirosha.virtual_threads.app;

import com.pirosha.virtual_threads.github.GithubProfile;
import com.pirosha.virtual_threads.github.GithubService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final GithubService githubService;

    @GetMapping("/")
    public String home(Model model) {
        return "index";
    }

    @ModelAttribute("name")
    public String name() {
        return "Poojitha Irosha";
    }

    @ModelAttribute("githubUsers")
    public Map<String, GithubProfile> githubProfiles() {
        return this.githubService.getProfiles();
    }

}
