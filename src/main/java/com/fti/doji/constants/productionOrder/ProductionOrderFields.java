package com.fti.doji.constants.productionOrder;

public final class ProductionOrderFields {

    private ProductionOrderFields() {
    }

    public static final String PO_NUMBER = "poNumber";

    public static final String PRODUCT_CODE = "productCode";

    public static final String PRODUCT_NAME = "productName";

    public static final String CUSTOMER_NAME = "customerName";

    public static final String DATE = "date";

    public static final String GOLD_TYPE = "goldType";

    public static final String OPERATION_TYPE = "operationType";

    public static final String QUANTITY = "quantity";

    public static final String WEIGHT = "weight";

    public static final String WORKER = "worker";

    public static final String INSPECTION_STATUS = "inspectionStatus";

    public static final String STATUS = "status";

    public static final String PRODUCTION_ORDER_CONTEXT = "productionOrderContext";

    public static final String NOTE = "note";

    public static final class GoldType {

        private GoldType() {}

        public static final String VANG_TAY = "01VANG_TAY";
        public static final String VANG_TA_DUC = "02VANG_TA_DUC";
        public static final String VANG_TA_NANO = "03VANG_TA_NANO";
        public static final String VANG_3D = "04VANG_3D";
    }

    public static final class OperationType {

        private OperationType() {}

        public static final String SAP = "01SAP";
        public static final String DUC = "02DUC";
        public static final String XUAT = "03XUAT";
        public static final String NHAP = "04NHAP";
    }

    public static final class InspectionStatus {

        private InspectionStatus() {}

        public static final String CHUA_CAN = "01CHUA_CAN";
    }

    public static final class Status {

        private Status() {}

        public static final String CHO_XU_LY = "01CHO_XU_LY";
        public static final String DANG_XU_LY = "02DANG_XU_LY";
        public static final String HOAN_THANH = "03HOAN_THANH";
    }
}
