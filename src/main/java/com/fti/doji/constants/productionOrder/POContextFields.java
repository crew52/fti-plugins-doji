package com.fti.doji.constants.productionOrder;

public final class POContextFields {
    private POContextFields() {
    }

    public static final String GOLD_TYPE = "goldType";

    public static final String OPERATION_TYPE = "operationType";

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

    public static final String CONFIRMED = "confirmed";
}
