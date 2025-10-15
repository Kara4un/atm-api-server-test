package com.example.atm.controller.det;

import com.example.atm.exception.BadRequestException;
import com.example.atm.model.SearchRequest;
import com.example.atm.service.ValidationService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/det/data")
public class DetValidateController {

    private final ValidationService validationService;

    public DetValidateController(ValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/validate")
    public Map<String, Object> validate(
        @RequestHeader(value = "X-Deterministic", required = false) String deterministic,
        @RequestHeader(value = "X-Schema-Version", required = false) String schemaVersion,
        @RequestHeader(value = "X-Schema-Range", required = false) String schemaRange,
        @RequestBody SearchRequest request
    ) {
        if (!"strict".equalsIgnoreCase(deterministic)) {
            throw new BadRequestException("BAD_REQUEST.HEADER", "Требуется заголовок X-Deterministic: strict", "Добавьте X-Deterministic: strict");
        }
        if (!StringUtils.hasText(schemaVersion) && !StringUtils.hasText(schemaRange)) {
            throw new BadRequestException("BAD_REQUEST.HEADER", "Укажите X-Schema-Version или X-Schema-Range", "Передайте актуальную версию схемы");
        }
        validationService.validateRequestAgainstSchema(request);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("valid", true);
        response.put("message", "Запрос корректен для схемы версии %s".formatted(StringUtils.hasText(schemaVersion) ? schemaVersion : "1.0.1"));
        return response;
    }
}
