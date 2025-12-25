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

    public interface Account {
        Integer ADMIN_INTERNAL_USER_SYSTEM = 0;
        Integer ADMIN_INTERNAL_TOUR = 1;
        Integer ADMIN_MERCHANT = 2;
        Integer MERCHANT = 3;
    }

    public interface KeyAvailable {
        String APPROVE_SERVICE = "APPROVE_SERVICE";
        String REJECT_SERVICE = "REJECT_SERVICE";
        String FIELD_STATUS = "status";
        String FIELD_LOCATIONS = "locations";
        String FIELD_LOCATIONS_ID = "locations.id";
        String FIELD_LOCATIONS_ADDRESS = "locations.address";
        String PRODUCT_SERVICE_INDEX = "product_service";
    }

    public interface ActionCode {
        String USER_GET = "USER_GET_PRODUCT_";
        String DEVICE_GET = "DEVICE_GET_PRODUCT_";
    }
}
