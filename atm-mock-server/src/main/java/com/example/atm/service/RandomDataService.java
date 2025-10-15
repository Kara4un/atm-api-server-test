package com.example.atm.service;

import com.example.atm.exception.EntityNotFoundException;
import com.example.atm.model.AggregateRequest;
import com.example.atm.model.AggregateResponse;
import com.example.atm.model.AggregationSpec;
import com.example.atm.model.DetailResponse;
import com.example.atm.model.ExpandSpec;
import com.example.atm.model.ExpandSpecValue;
import com.example.atm.model.HistogramAggregationResult;
import com.example.atm.model.HistogramAggregationResultBucketsInner;
import com.example.atm.model.PercentilesAggregationResult;
import com.example.atm.model.SearchRequest;
import com.example.atm.model.SearchResponse;
import com.example.atm.model.TermsAggregationResult;
import com.example.atm.model.TermsAggregationResultBucketsInner;
import net.datafaker.Faker;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.math.RoundingMode;

@Service
public class RandomDataService {

    private static final Map<String, List<String>> DEFAULT_SELECTS = Map.of(
        "general_registration_info", List.of("device_uid", "registration_date", "updated_at", "fin_institut_uid"),
        "fin_institute", List.of("id", "name", "region", "rb_tb_brch"),
        "location_address", List.of("id", "street_name", "house_number", "postal_code")
    );

    private static final Map<String, Map<String, String>> RELATION_TARGETS = Map.of(
        "general_registration_info", Map.of(
            "fin_institut", "fin_institute",
            "prev_fin_institut", "fin_institute"
        ),
        "fin_institute", Map.of(
            "address", "location_address"
        )
    );

    private final Faker faker = new Faker(new Locale("ru", "RU"));
    private final CursorService cursorService;
    private final SchemaService schemaService;

    public RandomDataService(CursorService cursorService, SchemaService schemaService) {
        this.cursorService = cursorService;
        this.schemaService = schemaService;
    }

    public SearchResponse generateSearchResponse(SearchRequest request) {
        int pageSize = request.getPageSize() != null ? request.getPageSize() : 100;
        int page = request.getPage() != null ? request.getPage() : 1;
        int offset = request.getCursor() != null ? cursorService.decode(request.getCursor()) : (page - 1) * pageSize;

        int itemCount = Math.max(1, ThreadLocalRandom.current().nextInt(Math.max(1, pageSize - 5), pageSize + 1));
        List<Map<String, Object>> items = new ArrayList<>();
        List<String> select = request.getSelect() != null ? request.getSelect() : Collections.emptyList();
        Map<String, Integer> childLimits = request.getChildLimits() != null ? request.getChildLimits() : Collections.emptyMap();
        Map<String, ExpandSpecValue> expand = request.getExpand() != null ? request.getExpand() : Collections.emptyMap();

        for (int i = 0; i < itemCount; i++) {
            Map<String, Object> entityData = generateEntityData(request.getPrimaryEntity(), childLimits);
            Map<String, Object> projected = projectEntity(request.getPrimaryEntity(), entityData, select, expand);
            items.add(projected);
        }

        SearchResponse response = new SearchResponse();
        response.setItems(items);
        response.setPage(page);
        response.setPageSize(pageSize);
        if (request.getCursor() == null) {
            response.setTotal(ThreadLocalRandom.current().nextInt(pageSize * 2, pageSize * 8));
        }
        if (ThreadLocalRandom.current().nextBoolean()) {
            response.setNextCursor(cursorService.encode(offset + itemCount));
        }
        return response;
    }

    public AggregateResponse generateAggregateResponse(AggregateRequest request) {
        AggregateResponse response = new AggregateResponse();
        Map<String, Object> aggregations = new LinkedHashMap<>();
        if (!CollectionUtils.isEmpty(request.getAggregations())) {
            for (AggregationSpec spec : request.getAggregations()) {
                String name = StringUtils.defaultIfBlank(spec.getName(), spec.getField());
                switch (spec.getType()) {
                    case "terms" -> aggregations.put(name, buildTermsAggregation(request.getPrimaryEntity(), spec.getField(), spec.getSize()));
                    case "histogram" -> aggregations.put(name, buildHistogramAggregation(request.getPrimaryEntity(), spec.getField()));
                    case "percentiles" -> aggregations.put(name, buildPercentilesAggregation());
                    default -> {
                    }
                }
            }
        }
        response.setAggregations(aggregations);
        return response;
    }

    public DetailResponse generateDetail(String entity, String id) {
        Map<String, Object> data = generateEntityData(entity, Collections.emptyMap());
        switch (entity) {
            case "general_registration_info" -> data.put("device_uid", id);
            case "fin_institute" -> data.put("id", id);
            case "location_address" -> data.put("id", id);
            default -> throw new EntityNotFoundException("NOT_FOUND.ENTITY", "Сущность '%s' не поддерживается".formatted(entity), "Используйте одну из сущностей из /api/v1/core/meta");
        }
        DetailResponse response = new DetailResponse();
        response.putAll(data);
        return response;
    }

    private TermsAggregationResult buildTermsAggregation(String entity, String fieldPath, Integer size) {
        TermsAggregationResult result = new TermsAggregationResult();
        List<TermsAggregationResultBucketsInner> buckets = new ArrayList<>();
        int bucketCount = size != null && size > 0 ? Math.min(size, 10) : ThreadLocalRandom.current().nextInt(3, 8);
        for (int i = 0; i < bucketCount; i++) {
            TermsAggregationResultBucketsInner bucket = new TermsAggregationResultBucketsInner();
            bucket.setKey(randomBucketKey(entity, fieldPath).toString());
            bucket.setCount(ThreadLocalRandom.current().nextInt(1, 501));
            buckets.add(bucket);
        }
        result.setBuckets(buckets);
        return result;
    }

    private HistogramAggregationResult buildHistogramAggregation(String entity, String fieldPath) {
        HistogramAggregationResult result = new HistogramAggregationResult();
        List<HistogramAggregationResultBucketsInner> buckets = new ArrayList<>();
        int bucketCount = ThreadLocalRandom.current().nextInt(3, 10);
        for (int i = 0; i < bucketCount; i++) {
            HistogramAggregationResultBucketsInner bucket = new HistogramAggregationResultBucketsInner();
            Object key = randomBucketKey(entity, fieldPath);
            bucket.setKey(key instanceof Number ? key : key.toString());
            bucket.setCount(ThreadLocalRandom.current().nextInt(1, 401));
            buckets.add(bucket);
        }
        result.setBuckets(buckets);
        return result;
    }

    private PercentilesAggregationResult buildPercentilesAggregation() {
        PercentilesAggregationResult result = new PercentilesAggregationResult();
        Map<String, BigDecimal> values = new LinkedHashMap<>();
        double current = ThreadLocalRandom.current().nextDouble(10.0, 100.0);
        for (double percentile : List.of(5d, 25d, 50d, 75d, 95d)) {
            double value = current + ThreadLocalRandom.current().nextDouble(-10.0, 10.0);
            values.put(String.format(Locale.US, "%.0f", percentile), BigDecimal.valueOf(Math.max(0.1, value)));
        }
        result.setValues(values);
        return result;
    }

    private Object randomBucketKey(String entity, String fieldPath) {
        String fieldType = resolveFieldType(entity, fieldPath);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return switch (fieldType) {
            case "date" -> LocalDate.now().minusDays(random.nextInt(0, 365)).toString();
            case "datetime" -> OffsetDateTime.now(ZoneOffset.UTC).minusHours(random.nextInt(0, 168)).toString();
            case "number" -> BigDecimal.valueOf(random.nextDouble(0, 1000)).setScale(2, RoundingMode.HALF_UP);
            default -> faker.number().digits(4);
        };
    }

    private Map<String, Object> projectEntity(String entity, Map<String, Object> source, List<String> select, Map<String, ExpandSpecValue> expandSpec) {
        Set<String> selected = new LinkedHashSet<>(select);
        if (selected.isEmpty()) {
            selected.addAll(DEFAULT_SELECTS.getOrDefault(entity, source.keySet()));
        }
        Map<String, Object> target = new LinkedHashMap<>();
        for (String field : selected) {
            applySelect(target, source, field);
        }
        for (Map.Entry<String, ExpandSpecValue> entry : expandSpec.entrySet()) {
            String relation = entry.getKey();
            Object relationData = source.get(relation);
            if (relationData instanceof Map<?, ?> relationMap) {
                String targetEntity = getRelationTarget(entity, relation);
                ExpandSpecValue value = entry.getValue();
                List<String> nestedSelect = value != null && value.getSelect() != null ? value.getSelect() : Collections.emptyList();
                ExpandSpec nestedExpand = value != null ? value.getExpand() : null;
                Map<String, ExpandSpecValue> nestedExpandMap = nestedExpand != null ? nestedExpand : Collections.emptyMap();
                Map<String, Object> nestedProjected = projectEntity(targetEntity, castMap(relationMap), nestedSelect, nestedExpandMap);
                target.put(relation, nestedProjected);
            }
        }
        return target;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Map<?, ?> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        source.forEach((key, value) -> result.put(String.valueOf(key), value));
        return result;
    }

    private void applySelect(Map<String, Object> target, Map<String, Object> source, String path) {
        if (StringUtils.isBlank(path)) {
            return;
        }
        String[] parts = path.split("\\.");
        Map<String, Object> currentTarget = target;
        Map<String, Object> currentSource = source;
        for (int i = 0; i < parts.length; i++) {
            String segment = parts[i];
            Object value = currentSource.get(segment);
            boolean last = i == parts.length - 1;
            if (last) {
                currentTarget.put(segment, value);
            } else {
                if (!(value instanceof Map<?, ?> nextSource)) {
                    currentTarget.put(segment, value);
                    break;
                }
                Map<String, Object> nextTarget = (Map<String, Object>) currentTarget.computeIfAbsent(segment, s -> new LinkedHashMap<>());
                currentTarget = nextTarget;
                currentSource = castMap(nextSource);
            }
        }
    }

    private Map<String, Object> generateEntityData(String entity, Map<String, Integer> childLimits) {
        return switch (entity) {
            case "general_registration_info" -> buildGeneralRegistrationInfo();
            case "fin_institute" -> buildFinInstitute();
            case "location_address" -> buildLocationAddress();
            default -> throw new EntityNotFoundException("NOT_FOUND.ENTITY", "Сущность '%s' не поддерживается".formatted(entity), "Используйте одну из сущностей из /api/v1/core/meta");
        };
    }

    private Map<String, Object> buildGeneralRegistrationInfo() {
        Map<String, Object> finInstitut = buildFinInstitute();
        Map<String, Object> prevFinInstitut = buildFinInstitute();
        String deviceUid = String.format(Locale.US, "%06d", ThreadLocalRandom.current().nextInt(0, 999999));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("device_uid", deviceUid);
        data.put("registration_date", LocalDate.now().minusDays(ThreadLocalRandom.current().nextInt(0, 365)));
        data.put("updated_at", OffsetDateTime.now().minusHours(ThreadLocalRandom.current().nextInt(0, 168)));
        data.put("fin_institut_uid", finInstitut.get("id"));
        data.put("prev_fin_institut_uid", prevFinInstitut.get("id"));
        data.put("osb_short_number", faker.number().digits(4));
        data.put("fin_institut", finInstitut);
        data.put("prev_fin_institut", prevFinInstitut);
        return data;
    }

    private Map<String, Object> buildFinInstitute() {
        Map<String, Object> institute = new LinkedHashMap<>();
        String id = "FIN-" + faker.number().digits(5);
        institute.put("id", id);
        institute.put("updated_at", OffsetDateTime.now().minusHours(ThreadLocalRandom.current().nextInt(0, 168)));
        institute.put("parus_uid", faker.number().digits(6));
        institute.put("name", faker.company().name());
        institute.put("rb_tb_brch", faker.number().digits(4));
        institute.put("region", faker.address().state());
        institute.put("time_zone_offset", ThreadLocalRandom.current().nextInt(-2, 6));
        institute.put("phone_number", faker.phoneNumber().phoneNumber());
        institute.put("lat", ThreadLocalRandom.current().nextDouble(45.0, 65.0));
        institute.put("lon", ThreadLocalRandom.current().nextDouble(30.0, 90.0));
        institute.put("fin_institut_work_mode", "ежедневно");
        String addressId = "ADDR-" + faker.number().digits(6);
        institute.put("fin_institut_address", addressId);
        institute.put("fin_institut_access_interval_bank", "ACC-" + faker.number().digits(5));
        institute.put("address", buildLocationAddress(addressId));
        return institute;
    }

    private Map<String, Object> buildLocationAddress() {
        return buildLocationAddress("ADDR-" + faker.number().digits(6));
    }

    private Map<String, Object> buildLocationAddress(String id) {
        Map<String, Object> address = new LinkedHashMap<>();
        address.put("id", id);
        address.put("postal_code", faker.address().zipCode());
        address.put("country", "Россия");
        address.put("region_name", faker.address().state());
        address.put("city_district_name", faker.address().cityName());
        address.put("street_name", faker.address().streetName());
        address.put("house_number", String.valueOf(ThreadLocalRandom.current().nextInt(1, 200)));
        address.put("addr_full_name", faker.address().fullAddress());
        return address;
    }

    private String getRelationTarget(String entity, String relation) {
        Map<String, String> relations = RELATION_TARGETS.get(entity);
        if (relations != null && relations.containsKey(relation)) {
            return relations.get(relation);
        }
        SchemaService.RelationDefinition relationDefinition = schemaService.getEntityDefinitions()
            .getOrDefault(entity, new SchemaService.EntityDefinition())
            .getRelations()
            .get(relation);
        if (relationDefinition != null && relationDefinition.getTarget() != null) {
            return relationDefinition.getTarget();
        }
        return entity;
    }

    private String resolveFieldType(String entity, String fieldPath) {
        String[] parts = fieldPath.split("\\.");
        String currentEntity = entity;
        for (int i = 0; i < parts.length; i++) {
            String segment = parts[i];
            boolean last = i == parts.length - 1;
            SchemaService.EntityDefinition definition = schemaService.getEntityDefinitions().get(currentEntity);
            if (definition == null) {
                return "string";
            }
            if (last) {
                SchemaService.FieldDefinition field = definition.getFields().get(segment);
                return field != null && field.getType() != null ? field.getType() : "string";
            }
            SchemaService.RelationDefinition relation = definition.getRelations().get(segment);
            if (relation == null || relation.getTarget() == null) {
                return "string";
            }
            currentEntity = relation.getTarget();
        }
        return "string";
    }
}
