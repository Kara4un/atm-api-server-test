package com.example.atm.service;

import com.example.atm.exception.EntityNotFoundException;
import com.example.atm.model.ExpandSpec;
import com.example.atm.model.ExpandSpecValue;
import com.example.atm.model.SearchRequest;
import com.example.atm.model.SearchRequest.SortInner;
import com.example.atm.model.WhereOps;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProfilesService {

    private final Map<String, ProfileDefinition> profiles;

    public ProfilesService() {
        Map<String, ProfileDefinition> map = new LinkedHashMap<>();
        map.put("all_devices_brief", buildAllDevicesProfile());
        map.put("new_devices_last_month", buildNewDevicesProfile());
        this.profiles = Map.copyOf(map);
    }

    public List<String> getProfileNames() {
        return new ArrayList<>(profiles.keySet());
    }

    public ProfileDefinition getProfile(String name) {
        return Optional.ofNullable(profiles.get(name))
            .orElseThrow(() -> new EntityNotFoundException("NOT_FOUND.PROFILE", "Профиль '%s' не найден".formatted(name), "Используйте /api/v1/det/profiles для получения списка"));
    }

    private ProfileDefinition buildAllDevicesProfile() {
        SearchRequest request = new SearchRequest();
        request.setPrimaryEntity("general_registration_info");
        request.setSelect(List.of("device_uid", "registration_date", "fin_institut.name"));
        ExpandSpec expand = new ExpandSpec();
        ExpandSpecValue finSpec = new ExpandSpecValue();
        finSpec.setSelect(List.of("name", "rb_tb_brch", "region"));
        expand.put("fin_institut", finSpec);
        request.setExpand(expand);
        request.setPageSize(100);
        request.setSort(List.of(new SortInner().field("device_uid").order(SortInner.OrderEnum.ASC)));
        return new ProfileDefinition("all_devices_brief", "1.0.0", "Краткий перечень устройств с базовой информацией", request);
    }

    private ProfileDefinition buildNewDevicesProfile() {
        SearchRequest request = new SearchRequest();
        request.setPrimaryEntity("general_registration_info");
        WhereOps where = new WhereOps();
        where.setGe(LocalDate.now().minusMonths(1).toString());
        Map<String, WhereOps> whereMap = new LinkedHashMap<>();
        whereMap.put("registration_date", where);
        request.setWhere(whereMap);
        request.setSelect(List.of("device_uid", "registration_date", "fin_institut.name"));

        ExpandSpec expand = new ExpandSpec();
        ExpandSpecValue finSpec = new ExpandSpecValue();
        finSpec.setSelect(List.of("name", "rb_tb_brch", "region"));
        ExpandSpec addressExpand = new ExpandSpec();
        ExpandSpecValue addressSpec = new ExpandSpecValue();
        addressSpec.setSelect(List.of("street_name", "house_number", "postal_code"));
        addressExpand.put("address", addressSpec);
        finSpec.setExpand(addressExpand);
        expand.put("fin_institut", finSpec);
        request.setExpand(expand);
        request.setPageSize(50);
        return new ProfileDefinition("new_devices_last_month", "1.0.0", "Новые устройства, зарегистрированные за последний месяц", request);
    }

    public record ProfileDefinition(String name, String version, String description, SearchRequest request) {
    }
}
