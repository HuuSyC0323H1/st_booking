package com.nv.bookingservice.infrastructure.constants;
import lombok.AllArgsConstructor;
import lombok.Getter;
@Getter
@AllArgsConstructor
public enum ProductStatus {
    DRAFT(0, "Bản Nháp"),
    PENDING(1, "Chờ Phê Duyệt"),
    APPROVED(2, "Đã Duyệt"),
    REJECTED(3, "Bị Từ Chối"),
    DELETED(4, "Đã Xoá");
    private final Integer status;
    private final String label;
    public static ProductStatus fromStatus(Integer status) {
        if (status == null) {
            return null;
        }
        for (ProductStatus ps : values()) {
            if (ps.status.equals(status)) {
                return ps;
            }
        }
        return null;
    }
}