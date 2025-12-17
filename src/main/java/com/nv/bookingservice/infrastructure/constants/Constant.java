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
    public interface Product {
        String PAGE = "PAGE/PRODUCT";
        String EDIT = "EDIT/PRODUCT";
        String CREATE = "CREATE/PRODUCT";
        String DELETE = "DELETE/PRODUCT";

        String PAGE_PRO = "PAGE/PROGRAM";
        String EDIT_PRO = "EDIT/PROGRAM";
        String CREATE_PRO = "CREATE/PROGRAM";
        String DELETE_PRO = "DELETE/PROGRAM";

        interface Merchant {
            String MERCHANT = "MERCHANT";
            String PAGE = "PAGE/MERCHANT";
            String EDIT = "EDIT/MERCHANT";
            String DELETE = "DELETE/MERCHANT";
            interface Admin {}
        }

        interface Admin_sys {
            String APPROVAL = "APPROVAL";
            interface Department {}
        }
    }
}
