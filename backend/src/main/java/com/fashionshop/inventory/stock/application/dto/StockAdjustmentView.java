package com.fashionshop.inventory.stock.application.dto;

import java.util.UUID;

/** Tồn sau điều chỉnh. {@code status} theo SRS-INV-04 ({@code OUT_OF_STOCK}, {@code LOW_STOCK}, {@code IN_STOCK}). */
public record StockAdjustmentView(UUID skuId, int onHand, int reserved, int available, String status) {}
