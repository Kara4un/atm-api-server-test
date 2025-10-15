package com.example.atm.controller.det;

import com.example.atm.model.SearchResponse;
import com.example.atm.service.ProfilesService;
import com.example.atm.service.RandomDataService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/det")
public class DetProfilesSearchController {

    private final ProfilesService profilesService;
    private final RandomDataService randomDataService;

    public DetProfilesSearchController(ProfilesService profilesService, RandomDataService randomDataService) {
        this.profilesService = profilesService;
        this.randomDataService = randomDataService;
    }

    @PostMapping("/profiles/{name}/search")
    public SearchResponse searchByProfile(@PathVariable String name, @RequestBody(required = false) Object ignoredBody) {
        var profile = profilesService.getProfile(name);
        return randomDataService.generateSearchResponse(profile.request());
    }
}
