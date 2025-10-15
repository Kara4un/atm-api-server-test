package com.example.atm.controller.core;

import com.example.atm.model.MetaResponse;
import com.example.atm.model.MetaResponseSpecUrls;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/core")
public class CoreMetaController {

    @GetMapping("/meta")
    public MetaResponse getMeta() {
        MetaResponseSpecUrls urls = new MetaResponseSpecUrls()
            .json("/api/v1/openapi")
            .yaml("/api/v1/openapi.yaml")
            .schemaJson("/api/v1/core/schema")
            .schemaYaml("/api/v1/core/schema.yaml")
            .docs("/swagger-ui.html");

        return new MetaResponse()
            .apiVersion("1.0.1")
            .entities(List.of("general_registration_info", "fin_institute", "location_address"))
            .maxLimit(500)
            .maxLookbackDays(365)
            .roles(List.of("api_user", "api_admin"))
            .specUrls(urls);
    }
}
