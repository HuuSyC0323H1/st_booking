package com.nv.bookingservice.infrastructure.constants;

public class Constant {

    private Constant() {
    }

    public static class ObjectEntity {
        public interface ObjectCode {
            String ADULT = "ADULT";                  // Người lớn
            String CHILD = "CHILD";                  // Trẻ em
            String SENIOR = "SENIOR";                // Người già
        }
    }

    public interface Merchant {
        String MERCHANT = "MERCHANT";
        public interface Admin {}
    }

    public interface Admin_sys {
        String ADMIN = "ADMIN";
        public interface Department {}
    }
}
