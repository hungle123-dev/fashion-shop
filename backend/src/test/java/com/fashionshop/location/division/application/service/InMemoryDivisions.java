package com.fashionshop.location.division.application.service;

import com.fashionshop.location.division.application.port.driven.DivisionDatasetPort;
import com.fashionshop.location.division.application.port.driven.DivisionReadPort;
import com.fashionshop.location.division.domain.valueobject.DatasetVersion;
import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Port giả viết tay (SRS-CODE-33): làm đúng ngữ nghĩa các câu SQL của adapter (upsert theo mã, tắt chứ không xoá) để
 * test service không cần database. Adapter thật kiểm bằng IT.
 */
final class InMemoryDivisions implements DivisionReadPort, DivisionDatasetPort {

    final Map<ProvinceCode, Province> provinces = new LinkedHashMap<>();
    final Map<WardCode, Ward> wards = new LinkedHashMap<>();
    final List<String> versions = new ArrayList<>();
    boolean locked;

    InMemoryDivisions with(Province province) {
        provinces.put(province.code(), province);
        return this;
    }

    InMemoryDivisions with(Ward ward) {
        wards.put(ward.code(), ward);
        return this;
    }

    InMemoryDivisions loaded(String version) {
        versions.add(version);
        return this;
    }

    // ---------------------------------------------------------------- DivisionReadPort

    @Override
    public List<Province> findProvinces() {
        return provinces.values().stream()
                .sorted(Comparator.comparingInt(Province::sortOrder))
                .toList();
    }

    @Override
    public Optional<Province> findProvince(ProvinceCode code) {
        return Optional.ofNullable(provinces.get(code));
    }

    @Override
    public List<Ward> findWardsOf(ProvinceCode province) {
        return wards.values().stream().filter(ward -> ward.belongsTo(province)).toList();
    }

    @Override
    public Optional<Ward> findWard(WardCode code) {
        return Optional.ofNullable(wards.get(code));
    }

    // ---------------------------------------------------------------- DivisionDatasetPort

    @Override
    public void lockVersions() {
        locked = true;
    }

    @Override
    public Optional<DatasetVersion> latestVersion() {
        if (!locked) {
            throw new IllegalStateException("Phải khoá bảng phiên bản trước khi đọc");
        }
        return versions.stream().max(String::compareTo).map(DatasetVersion::parse);
    }

    @Override
    public Set<ProvinceCode> provinceCodes() {
        return Set.copyOf(provinces.keySet());
    }

    @Override
    public void upsertProvinces(List<Province> upserted) {
        upserted.forEach(province -> provinces.put(province.code(), province));
    }

    @Override
    public void upsertWards(List<Ward> upserted) {
        upserted.forEach(ward -> wards.put(ward.code(), ward));
    }

    @Override
    public int deactivateWardsNotIn(Set<WardCode> kept) {
        int deactivated = 0;
        for (Ward ward : List.copyOf(wards.values())) {
            if (ward.active() && !kept.contains(ward.code())) {
                wards.put(ward.code(), new Ward(ward.code(), ward.provinceCode(), ward.name(), false));
                deactivated++;
            }
        }
        return deactivated;
    }

    @Override
    public void recordVersion(DatasetVersion version, String source, Instant loadedAt) {
        versions.add(version.text());
    }
}
