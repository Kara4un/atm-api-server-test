package com.example.atm.service;

import com.example.atm.exception.BadRequestException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class CursorService {

    private final ObjectMapper objectMapper;

    public CursorService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String encode(int offset) {
        try {
            return Base64.getEncoder().encodeToString(objectMapper.writeValueAsString(Map.of("offset", offset)).getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to encode cursor", e);
        }
    }

    public int decode(String cursor) {
        if (!StringUtils.hasText(cursor)) {
            return 0;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(cursor);
            Map<?, ?> payload = objectMapper.readValue(new String(decoded, StandardCharsets.UTF_8), Map.class);
            Object offsetValue = payload.get("offset");
            if (offsetValue instanceof Number number) {
                return number.intValue();
            }
            throw new BadRequestException("BAD_REQUEST.CURSOR", "Некорректный курсор пагинации", "Передайте корректный курсор, полученный от сервиса");
        } catch (IllegalArgumentException | JsonProcessingException ex) {
            throw new BadRequestException("BAD_REQUEST.CURSOR", "Некорректный курсор пагинации", "Передайте корректный курсор, полученный от сервиса");
        }
    }
}
