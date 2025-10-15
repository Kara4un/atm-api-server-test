package com.example.atm.controller.core;

import com.example.atm.model.AggregateRequest;
import com.example.atm.model.AggregateResponse;
import com.example.atm.model.SearchRequest;
import com.example.atm.model.SearchResponse;
import com.example.atm.service.RandomDataService;
import com.example.atm.service.ValidationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/core/data")
public class CoreDataController {

    private final RandomDataService randomDataService;
    private final ValidationService validationService;

    public CoreDataController(RandomDataService randomDataService, ValidationService validationService) {
        this.randomDataService = randomDataService;
        this.validationService = validationService;
    }

    @PostMapping("/search")
    public SearchResponse search(@RequestBody SearchRequest request) {
        validationService.validateRequestAgainstSchema(request);
        return randomDataService.generateSearchResponse(request);
    }

    @PostMapping("/aggregate")
    public AggregateResponse aggregate(@RequestBody AggregateRequest request) {
        validationService.validateRequestAgainstSchema(new SearchRequest().primaryEntity(request.getPrimaryEntity()));
        validationService.validateAggregations(request.getPrimaryEntity(), request.getAggregations());
        return randomDataService.generateAggregateResponse(request);
    }
}
