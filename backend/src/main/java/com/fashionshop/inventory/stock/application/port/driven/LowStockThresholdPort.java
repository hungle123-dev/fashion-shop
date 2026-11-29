package com.fashionshop.inventory.stock.application.port.driven;

/** Ngưỡng "Sắp hết" {@code CFG-INV-LOW-STOCK} của module settings (SRS-INV-04). */
public interface LowStockThresholdPort {

    int lowStockThreshold();
}
