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
            String APPROVAL_PRODUCT = "APPROVAL/PRODUCT";
            String APPROVAL_PROGRAM= "APPROVAL/PROGRAM";
            interface Department {}
        }
    }

    public interface Account {
        Integer ADMIN_INTERNAL_USER_SYSTEM = 0;
        Integer ADMIN_INTERNAL_TOUR = 1;
        Integer ADMIN_MERCHANT = 2;
        Integer MERCHANT = 3;
        Integer ACCOUNTANT_INTERNAL = 4;
        Integer STAFF_INTERNAL = 5;
    }

    public interface KeyAvailable {
        String APPROVE_SERVICE = "APPROVE_SERVICE";
        String APPROVE_PROGRAM = "APPROVE_PROGRAM";
        String CREATED_AT = "created_at";
        String REJECT_SERVICE = "REJECT_SERVICE";
        String SERVICE_SUCCESS_MERCHANT="SERVICE_SUCCESS_MERCHANT";
        String FIELD_STATUS = "status";
        String FIELD_IS_SHOW="isShow";
        String FIELD_LOCATIONS = "locations";
        String FIELD_LANG_CODE = "lang_code";
        String FIELD_REGION = "region";
        String FIELD_LOCATIONS_ID = "locations.id";
        String FIELD_LOCATIONS_ADDRESS = "locations.address";
        String FIELD_METADATA_ADDRESS = "meta_data.address";
        String CONTENT_INDEX = "smarttravel_v2";
        String DISTANCE_TEXT_YOUR_WAY_VI = "Cách bạn";
        String DISTANCE_TEXT_YOUR_WAY_EN = "Your Way";
        String DISTANCE_TEXT_YOUR_WAY_ZH = "你的方式";
        String DISTANCE_TEXT = "Cách trung tâm thành phố";
        String DISTANCE_TEXT_EN = "Distance from city center";
        String DISTANCE_TEXT_ZH = "距离市中心";
        String IGNORE_OPTION = "ignoreOption";
        String IGNORE_TIME_RANGE = "ignoreTimeRange";
        String PRICE = "price";
        String PROGRAM_PACKAGE_ID = "programPackageId";
        String FIELD_RUN = "run";
        String OPEN_CLOSE_TYPE = "CLOSE";
        String CUSTOMER_KEY = "customer";
        String TICKET = "TICKET";
        String TICKET_LIST = "tickets";
        String IS_SUED_TICKET = "issuedTicket";
        String COUPONS = "coupons";
        String CANCEL_INFO = "cancel_info";
        String ORDERS = "orders";
        String UP_POINTS = "upPoints";
        String ORDER_STATUS = "order_status";
        String ORDER_SERVICE = "service_status";
        String PAYMENT_STATUS = "payment_status";
        String ORDER_CODE = "order_code";
        String SITE_ID = "siteId";
        String SURCHARGES = "surcharges";
        String CHECK_IN_DATE = "checkInDate";
        String TICKET_SITE = "TICKET_SITE";
        String YYYY_MM_DD = "yyyy-MM-dd";
        String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd cHH:mm:ss";
        String YYYY_MM_DD_HH_MM = "yyyy-MM-dd HH:mm";
        String DD_MM_YYYY = "dd-MM-yyyy";
        String UPDATE_AT = "updated_at";
        String REASON = "reason";
        String TYPE = "type";
        String REQUEST_DATE = "requestDate";
        String ID_USER_REQUEST = "idUserRequest";
        String AMOUNT = "AMOUNT";
        String ADMIN = "ADMIN";
        String CUSTOMER = "CUSTOMER";
        String TRANSACTION_CODE = "transaction_code";
        String INVOICE = "invoice";
        String DATE = "date";
        String MIN_PRICE = "minPrice";
        String QUANTITY = "quantity";
        String IS_SHOW = "isShow";
    }

    public interface ActionCode {
        String USER_GET = "USER_GET_PRODUCT_";
        String DEVICE_GET = "DEVICE_GET_PRODUCT_";
    }

    public interface ProductType {
        String TICKET = "TICKET";
        String SPA = "SPA";
        String MULTI_DAY_TOUR = "MULTI_DAY_TOUR";
        String OVERNIGHT_CRUISE = "OVERNIGHT_CRUISE";
        String DAY_CRUISE = "DAY_CRUISE";
        String TOUR = "TOUR";
    }

    public interface Prefix {
        String DELETE_PREFIX_SERVICE = "^service/";
    }

    public interface NotificationCode {
        String USER_CREATE_ORDER_SUCCESS = "USER_CREATE_ORDER_SUCCESS";
        String USER_ORDER_EXPIRED = "USER_ORDER_EXPIRED";
        String ORDER_EXPIRED_CANCEL = "ORDER_EXPIRED_CANCEL";
        String USER_PAYMENT_ORDER_SUCCESS = "USER_PAYMENT_ORDER_SUCCESS";
        String USER_PAYMENT_ORDER_FAIL = "USER_PAYMENT_ORDER_FAIL";
        String MERCHANT_ORDER_CONFIRM_REQUEST = "MERCHANT_ORDER_CONFIRM_REQUEST";
        String ADMIN_ORDER_MERCHANT_CONFIRM = "ADMIN_ORDER_MERCHANT_CONFIRM";
        String CHANGED_PRODUCT_DATA = "CHANGED_PRODUCT_DATA";
        String SENTRIP_USER_CANCELED = "SENTRIP_USER_CANCELED";
        String BOOKING_CANCELLED_CONFIRM_TIMEOUT = "BOOKING_CANCELLED_CONFIRM_TIMEOUT";
    }

    public interface NotificationTypeSystem {
        String ADMIN = "ADMIN_";
        String CLIENT = "USER_";
    }

    public interface BookingOrderManagement {
        String ROUTER_ORDER_MANAGEMENT = "ROUTER/ORDER/MANAGEMENT";
        String PAGE_ORDER_MANAGEMENT = "PAGE/ORDER/MANAGEMENT";
        String EXPORT_EXCEL_ORDER_MANAGEMENT = "EXPORT/EXCEL/ORDER/MANAGEMENT";
        String CANCEL_ORDER_MANAGEMENT = "CANCEL/ORDER/MANAGEMENT";
        String CONFIRM_ORDER_MANAGEMENT = "CONFIRM/ORDER/MANAGEMENT";
        String REQUEST_PAYMENT_ORDER_MANAGEMENT = "REQUEST/PAYMENT/ORDER/MANAGEMENT";
    }

    public interface BookingOrderMerchantManagement {
        String CONFIRM_PAYMENT_MERCHANT = "CONFIRM/PAYMENT/MERCHANT";
        String PAGE_PAYMENT_MERCHANT = "PAGE/PAYMENT/MERCHANT";
    }

    public interface BookingOrderCustomerManagement {
        String PAGE_PAYMENT_CUSTOMER = "PAGE/PAYMENT/CUSTOMER";
        String UPDATE_PAYMENT_CUSTOMER = "UPDATE/PAYMENT/CUSTOMER";
        String CONFIRM_PAYMENT_CUSTOMER = "CONFIRM/PAYMENT/CUSTOMER";
    }

    public interface BookingInvoiceManagement {
        String UPDATE_INVOICE = "UPDATE/INVOICE";
        String PAGE_INVOICE = "PAGE/INVOICE";
    }
}
