package com.example.atm.controller.det;

import com.example.atm.model.SchemaDocument;
import com.example.atm.service.SchemaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/det/contracts")
public class DetContractsController {

    private final SchemaService schemaService;

    public DetContractsController(SchemaService schemaService) {
        this.schemaService = schemaService;
    }

    @GetMapping("/{version}/schema.json")
    public SchemaDocument schemaJson(@PathVariable String version) {
        return schemaService.getSchemaDocument();
    }

    @GetMapping(value = "/{version}/schema.yaml", produces = "application/yaml")
    public ResponseEntity<String> schemaYaml(@PathVariable String version) {
        return ResponseEntity.ok()
            .contentType(MediaType.valueOf("application/yaml"))
            .body(schemaService.getSchemaYaml());
    }
}
