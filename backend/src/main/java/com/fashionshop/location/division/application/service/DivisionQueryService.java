package com.fashionshop.location.division.application.service;

import com.fashionshop.location.division.application.dto.DivisionView;
import com.fashionshop.location.division.application.dto.ProvinceView;
import com.fashionshop.location.division.application.dto.WardView;
import com.fashionshop.location.division.application.port.driven.DivisionReadPort;
import com.fashionshop.location.division.application.port.driving.DivisionQueryUseCase;
import com.fashionshop.location.division.domain.exception.ProvinceNotFoundException;
import com.fashionshop.location.division.domain.model.WardSelectionPolicy;
import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DivisionQueryService implements DivisionQueryUseCase {

    private final DivisionReadPort divisions;
    private final WardSelectionPolicy selection = new WardSelectionPolicy();

    DivisionQueryService(DivisionReadPort divisions) {
        this.divisions = divisions;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProvinceView> provinces() {
        return divisions.findProvinces().stream()
                .map(province -> new ProvinceView(province.code().value(), province.name()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WardView> wards(String provinceCode) {
        ProvinceCode code = ProvinceCode.parse(provinceCode)
                .filter(parsed -> divisions.findProvince(parsed).isPresent())
                .orElseThrow(() -> new ProvinceNotFoundException(provinceCode));
        return selection.selectable(divisions.findWardsOf(code)).stream()
                .map(ward -> new WardView(ward.code().value(), ward.name()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DivisionView> resolve(String provinceCode, String wardCode) {
        Optional<ProvinceCode> province = ProvinceCode.parse(provinceCode);
        Optional<WardCode> ward = WardCode.parse(wardCode);
        if (province.isEmpty() || ward.isEmpty()) {
            return Optional.empty();
        }
        return divisions
                .findWard(ward.get())
                .filter(found -> selection.isSelectableIn(found, province.get()))
                .flatMap(found -> divisions
                        .findProvince(province.get())
                        .map(Province::name)
                        .map(provinceName -> new DivisionView(
                                found.provinceCode().value(),
                                provinceName,
                                found.code().value(),
                                found.name())));
    }
}
