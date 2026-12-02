package com.fashionshop.location.division.infrastructure.restapi.uidto.response;

import com.fashionshop.location.division.application.dto.WardView;

/** Schema {@code Ward} của {@code api/openapi.yaml}. */
public record WardResponse(String code, String name) {

    public static WardResponse from(WardView view) {
        return new WardResponse(view.code(), view.name());
    }
}
