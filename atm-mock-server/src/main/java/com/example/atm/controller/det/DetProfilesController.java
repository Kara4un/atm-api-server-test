package com.example.atm.controller.det;

import com.example.atm.service.ProfilesService;
import com.example.atm.service.ProfilesService.ProfileDefinition;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/det")
public class DetProfilesController {

    private final ProfilesService profilesService;

    public DetProfilesController(ProfilesService profilesService) {
        this.profilesService = profilesService;
    }

    @GetMapping("/profiles")
    public List<String> listProfiles() {
        return profilesService.getProfileNames();
    }

    @GetMapping("/profiles/{name}")
    public Map<String, Object> getProfile(@PathVariable String name) {
        ProfileDefinition profile = profilesService.getProfile(name);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", profile.name());
        response.put("version", profile.version());
        response.put("description", profile.description());
        response.put("request", profile.request());
        return response;
    }
}
