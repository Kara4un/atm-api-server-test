package com.example.atm.controller.core;

import com.example.atm.model.SchemaDocument;
import com.example.atm.service.SchemaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/core")
public class CoreSchemaController {

    private final SchemaService schemaService;

    public CoreSchemaController(SchemaService schemaService) {
        this.schemaService = schemaService;
    }

    @GetMapping("/schema")
    public SchemaDocument getSchema() {
        return schemaService.getSchemaDocument();
    }

    @GetMapping(value = "/schema.yaml", produces = "application/yaml")
    public ResponseEntity<String> getSchemaYaml() {
        return ResponseEntity.ok()
            .contentType(MediaType.valueOf("application/yaml"))
            .body(schemaService.getSchemaYaml());
    }
}
