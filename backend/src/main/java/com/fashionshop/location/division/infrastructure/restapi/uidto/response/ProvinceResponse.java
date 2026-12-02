package com.fashionshop.location.division.infrastructure.restapi.uidto.response;

import com.fashionshop.location.division.application.dto.ProvinceView;

/** Schema {@code Province} của {@code api/openapi.yaml}. */
public record ProvinceResponse(String code, String name) {

    public static ProvinceResponse from(ProvinceView view) {
        return new ProvinceResponse(view.code(), view.name());
    }
}
