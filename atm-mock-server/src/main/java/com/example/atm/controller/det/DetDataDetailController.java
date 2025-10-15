package com.example.atm.controller.det;

import com.example.atm.model.DetailResponse;
import com.example.atm.service.RandomDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/det/data")
public class DetDataDetailController {

    private final RandomDataService randomDataService;

    public DetDataDetailController(RandomDataService randomDataService) {
        this.randomDataService = randomDataService;
    }

    @GetMapping("/{entity}/{id}")
    public DetailResponse getDetail(@PathVariable String entity, @PathVariable String id) {
        return randomDataService.generateDetail(entity, id);
    }
}
