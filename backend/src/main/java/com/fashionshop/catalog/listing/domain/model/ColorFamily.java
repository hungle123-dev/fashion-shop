package com.fashionshop.catalog.listing.domain.model;

/**
 * 14 nhóm màu (SRS-CAT-03) kèm nhãn hiển thị cho facet màu, theo thứ tự hiển thị. Bản riêng của listing: domain không
 * dùng kiểu của context product (luật 3). Test {@code ColorFamilyTest} giữ hai bản khớp nhau.
 */
public enum ColorFamily {
    BLACK("Đen"),
    WHITE("Trắng"),
    GREY("Xám"),
    BEIGE("Be"),
    BROWN("Nâu"),
    RED("Đỏ"),
    PINK("Hồng"),
    ORANGE("Cam"),
    YELLOW("Vàng"),
    GREEN("Xanh lá"),
    BLUE("Xanh dương"),
    NAVY("Xanh navy"),
    PURPLE("Tím"),
    MULTI("Nhiều màu");

    private final String label;

    ColorFamily(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
