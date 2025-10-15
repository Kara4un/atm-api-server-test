package com.example.atm.service;

import com.example.atm.exception.SchemaMismatchException;
import com.example.atm.model.AggregationSpec;
import com.example.atm.model.ExpandSpec;
import com.example.atm.model.ExpandSpecValue;
import com.example.atm.model.SearchRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@Service
public class ValidationService {

    private final SchemaService schemaService;

    public ValidationService(SchemaService schemaService) {
        this.schemaService = schemaService;
    }

    public void validateRequestAgainstSchema(SearchRequest request) {
        if (request == null || request.getPrimaryEntity() == null) {
            throw new SchemaMismatchException("Не указана основная сущность запроса", "Добавьте primary_entity в запрос");
        }
        String entity = request.getPrimaryEntity();
        SchemaService.EntityDefinition entityDefinition = schemaService.getEntityDefinitions().get(entity);
        if (entityDefinition == null) {
            throw new SchemaMismatchException("Сущность '%s' отсутствует в схеме".formatted(entity), "Проверьте список доступных сущностей в /api/v1/core/meta");
        }

        if (!CollectionUtils.isEmpty(request.getSelect())) {
            for (String field : request.getSelect()) {
                validateFieldPath(entity, field);
            }
        }

        if (request.getWhere() != null) {
            for (String path : request.getWhere().keySet()) {
                validateFieldPath(entity, path);
            }
        }

        if (request.getExpand() != null) {
            validateExpand(entity, request.getExpand());
        }

        if (request.getChildLimits() != null) {
            for (String relationPath : request.getChildLimits().keySet()) {
                validateRelationPath(entity, relationPath);
            }
        }
    }

    public void validateAggregations(String entity, List<AggregationSpec> aggregations) {
        if (CollectionUtils.isEmpty(aggregations)) {
            return;
        }
        for (AggregationSpec spec : aggregations) {
            if (spec != null && spec.getField() != null) {
                validateFieldPath(entity, spec.getField());
            }
        }
    }

    private void validateExpand(String entity, ExpandSpec expandSpec) {
        for (Map.Entry<String, ExpandSpecValue> entry : expandSpec.entrySet()) {
            String relationName = entry.getKey();
            SchemaService.RelationDefinition relation = getRelation(entity, relationName);
            if (relation == null) {
                throw new SchemaMismatchException("Связь '%s' отсутствует у сущности '%s'".formatted(relationName, entity), "Используйте допустимые связи из схемы");
            }
            if (Boolean.FALSE.equals(relation.getExpandable())) {
                throw new SchemaMismatchException("Связь '%s' не поддерживает expand".formatted(relationName), "Удалите связь из expand или используйте разрешённые связи");
            }
            ExpandSpecValue value = entry.getValue();
            if (value != null && value.getSelect() != null) {
                for (String nestedField : value.getSelect()) {
                    validateFieldPath(relation.getTarget(), nestedField);
                }
            }
            if (value != null && value.getExpand() != null) {
                validateExpand(relation.getTarget(), value.getExpand());
            }
        }
    }

    private void validateRelationPath(String entity, String path) {
        String[] parts = path.split("\\.");
        String currentEntity = entity;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            SchemaService.RelationDefinition relation = getRelation(currentEntity, part);
            if (relation == null) {
                throw new SchemaMismatchException("Связь '%s' отсутствует у сущности '%s'".formatted(part, currentEntity), "Проверьте путь '%s'".formatted(path));
            }
            currentEntity = relation.getTarget();
        }
    }

    private void validateFieldPath(String entity, String path) {
        String[] parts = path.split("\\.");
        String currentEntity = entity;
        for (int i = 0; i < parts.length; i++) {
            String segment = parts[i];
            boolean isLast = i == parts.length - 1;
            SchemaService.EntityDefinition definition = schemaService.getEntityDefinitions().get(currentEntity);
            if (definition == null) {
                throw new SchemaMismatchException("Сущность '%s' отсутствует в схеме".formatted(currentEntity), "Обновите путь '%s'".formatted(path));
            }
            if (isLast) {
                if (!definition.getFields().containsKey(segment)) {
                    throw new SchemaMismatchException("Поле '%s' отсутствует в сущности '%s'".formatted(segment, currentEntity), "Проверьте select/where и используйте поля из схемы");
                }
            } else {
                SchemaService.RelationDefinition relation = getRelation(currentEntity, segment);
                if (relation == null) {
                    throw new SchemaMismatchException("Связь '%s' отсутствует у сущности '%s'".formatted(segment, currentEntity), "Проверьте путь '%s'".formatted(path));
                }
                currentEntity = relation.getTarget();
            }
        }
    }

    private SchemaService.RelationDefinition getRelation(String entity, String relationName) {
        SchemaService.EntityDefinition definition = schemaService.getEntityDefinitions().get(entity);
        if (definition == null) {
            return null;
        }
        Map<String, SchemaService.RelationDefinition> relations = definition.getRelations();
        if (CollectionUtils.isEmpty(relations)) {
            return null;
        }
        return relations.get(relationName);
    }
}
