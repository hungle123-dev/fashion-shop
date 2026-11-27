package com.fashionshop.common.web.restapi;

import java.time.Instant;

/** Schema {@code Status} của api/openapi.yaml. */
public record StatusResponse(String status, Instant time) {}
