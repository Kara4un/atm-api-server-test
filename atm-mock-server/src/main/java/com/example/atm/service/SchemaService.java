package com.example.atm.service;

import com.example.atm.model.SchemaDocument;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class SchemaService {

    private static final String SCHEMA_YAML = """
        general_registration_info:
          description: "Общая регистрационная информация"
          fields:
            device_uid:
              type: "string"
              operators: ["eq", "ne", "in", "nin"]
            updated_at:
              type: "datetime"
              operators: ["eq", "ne", "gt", "ge", "lt", "le", "between"]
            registration_date:
              type: "date"
              operators: ["eq", "ne", "gt", "ge", "lt", "le", "between"]
            fin_institut_uid:
              type: "string"
              operators: ["eq", "ne", "in", "nin", "is_null"]
            prev_fin_institut_uid:
              type: "string"
              operators: ["eq", "ne", "in", "nin", "is_null"]
            osb_short_number:
              type: "string"
              operators: ["eq", "ne", "in", "nin", "contains", "prefix"]
          relations:
            fin_institut:
              type: "many_to_one"
              target: "fin_institute"
              fk: "fin_institut_uid"
              target_pk: "id"
              expandable: true
              paths: ["address"]
            prev_fin_institut:
              type: "many_to_one"
              target: "fin_institute"
              fk: "prev_fin_institut_uid"
              target_pk: "id"
              expandable: true
              paths: ["address"]
        fin_institute:
          description: "Финансовый институт (подразделение банка)"
          fields:
            id:
              type: "string"
              operators: ["eq", "ne", "in", "nin"]
            updated_at:
              type: "datetime"
              operators: ["eq", "ne", "gt", "ge", "lt", "le", "between"]
            parus_uid:
              type: "string"
              operators: ["eq", "ne"]
            name:
              type: "string"
              operators: ["eq", "ne", "in", "nin", "contains", "prefix"]
            rb_tb_brch:
              type: "string"
              operators: ["eq", "ne"]
            region:
              type: "string"
              operators: ["eq", "ne"]
            time_zone_offset:
              type: "number"
              operators: ["eq", "ne", "gt", "lt"]
            phone_number:
              type: "string"
              operators: ["eq", "contains"]
            lat:
              type: "number"
              operators: ["eq", "ne", "gt", "ge", "lt", "le", "between"]
            lon:
              type: "number"
              operators: ["eq", "ne", "gt", "ge", "lt", "le", "between"]
            fin_institut_work_mode:
              type: "string"
              operators: ["eq", "ne"]
            fin_institut_address:
              type: "string"
              operators: ["eq", "ne", "in", "nin", "is_null"]
            fin_institut_access_interval_bank:
              type: "string"
              operators: ["eq", "ne", "is_null"]
          relations:
            address:
              type: "one_to_one"
              target: "location_address"
              fk: "fin_institut_address"
              target_pk: "id"
              expandable: true
              paths: []
            access_interval_bank:
              type: "one_to_one"
              target: "location_access_interval"
              fk: "fin_institut_access_interval_bank"
              target_pk: "access_interval_id"
              expandable: false
              paths: []
        location_address:
          description: "Адрес установки устройства"
          fields:
            id:
              type: "string"
              operators: ["eq", "ne", "in", "nin"]
            postal_code:
              type: "string"
              operators: ["eq", "ne", "prefix"]
            country:
              type: "string"
              operators: ["eq", "ne"]
            region_name:
              type: "string"
              operators: ["eq", "ne", "contains"]
            city_district_name:
              type: "string"
              operators: ["eq", "contains"]
            street_name:
              type: "string"
              operators: ["eq", "contains", "prefix"]
            house_number:
              type: "string"
              operators: ["eq", "contains"]
            addr_full_name:
              type: "string"
              operators: ["contains"]
          relations: {}
        location_access_interval:
          description: "Интервал доступа к площадке"
          fields:
            access_interval_id:
              type: "string"
              operators: ["eq", "ne"]
            start_time:
              type: "string"
              operators: ["eq", "ne"]
            end_time:
              type: "string"
              operators: ["eq", "ne"]
          relations: {}
        """;

    private final SchemaDocument schemaDocument;
    private final String schemaYaml;
    private final Map<String, EntityDefinition> entityDefinitions;

    public SchemaService(ObjectMapper objectMapper) {
        try {
            YAMLMapper yamlMapper = new YAMLMapper();
            yamlMapper.findAndRegisterModules();
            this.schemaYaml = SCHEMA_YAML.strip();
            this.schemaDocument = yamlMapper.readValue(this.schemaYaml, SchemaDocument.class);
            Map<String, EntityDefinition> definitions = objectMapper.convertValue(
                this.schemaDocument, new TypeReference<Map<String, EntityDefinition>>() {
                });
            this.entityDefinitions = Collections.unmodifiableMap(definitions);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось загрузить схему данных", e);
        }
    }

    public SchemaDocument getSchemaDocument() {
        return schemaDocument;
    }

    public String getSchemaYaml() {
        return schemaYaml;
    }

    public Map<String, EntityDefinition> getEntityDefinitions() {
        return entityDefinitions;
    }

    public static class EntityDefinition {
        private String description;
        private Map<String, FieldDefinition> fields = Collections.emptyMap();
        private Map<String, RelationDefinition> relations = Collections.emptyMap();

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Map<String, FieldDefinition> getFields() {
            return fields;
        }

        public void setFields(Map<String, FieldDefinition> fields) {
            this.fields = fields == null ? Collections.emptyMap() : fields;
        }

        public Map<String, RelationDefinition> getRelations() {
            return relations;
        }

        public void setRelations(Map<String, RelationDefinition> relations) {
            this.relations = relations == null ? Collections.emptyMap() : relations;
        }
    }

    public static class FieldDefinition {
        private String type;
        private List<String> operators = List.of();

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public List<String> getOperators() {
            return operators;
        }

        public void setOperators(List<String> operators) {
            this.operators = operators == null ? List.of() : operators;
        }
    }

    public static class RelationDefinition {
        private String type;
        private String target;
        private String fk;
        private String targetPk;
        private Boolean expandable;
        private List<String> paths = List.of();

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getTarget() {
            return target;
        }

        public void setTarget(String target) {
            this.target = target;
        }

        public String getFk() {
            return fk;
        }

        public void setFk(String fk) {
            this.fk = fk;
        }

        public String getTargetPk() {
            return targetPk;
        }

        public void setTargetPk(String targetPk) {
            this.targetPk = targetPk;
        }

        public Boolean getExpandable() {
            return expandable;
        }

        public void setExpandable(Boolean expandable) {
            this.expandable = expandable;
        }

        public List<String> getPaths() {
            return paths;
        }

        public void setPaths(List<String> paths) {
            this.paths = paths == null ? List.of() : paths;
        }
    }
}
