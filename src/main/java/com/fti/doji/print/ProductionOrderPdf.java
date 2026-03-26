package com.fti.doji.print;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.qcadoo.model.api.DataDefinitionService;
import com.qcadoo.report.api.FontUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.lowagie.text.pdf.PdfWriter;
import com.qcadoo.localization.api.TranslationService;
import com.qcadoo.model.api.Entity;
import com.qcadoo.report.api.pdf.ReportPdfView;

@Component(value = "productionOrderPdf")
public class ProductionOrderPdf extends ReportPdfView{

    // ===== TITLES =====
    private static final String TITLE_ORDER = "PHIẾU CÔNG ĐOẠN SẢN XUẤT";
    private static final String TITLE_PRODUCT = "THÔNG TIN SẢN PHẨM";
    private static final String TITLE_PRODUCT_ORDER = "THÔNG TIN ĐƠN HÀNG";
    private static final String TITLE_NOTE = "GHI CHÚ";

    // ===== COMPANY INFO =====
    private static final String COMPANY_NAME = "CÔNG TY VÀNG BẠC DOJI";
    private static final String COMPANY_ADDRESS = "Địa chỉ: 319 Võ Văn Tần, P.5, Q.3, TP.HCM";
    private static final String COMPANY_CONTACT = "Điện thoại: (028) 3930 3456 | Email: info@doji.vn";

    // ===== ORDER INFO LABEL =====
    private static final String LABEL_PO_NUMBER = "Số đơn hàng:";
    private static final String LABEL_CUSTOMER = "Khách hàng:";
    private static final String LABEL_RECEIVE_DATE = "Ngày nhận:";
    private static final String LABEL_DUE_DATE = "Ngày trả:";
    private static final String LABEL_ORDER_STATUS = "Trạng thái:";
    private static final String LABEL_PRIORITY = "Độ ưu tiên:";

    // ===== PRODUCT INFO LABEL =====
    private static final String LABEL_PRODUCT_CODE = "Mã hàng:";
    private static final String LABEL_OPERATION = "Công đoạn:";
    private static final String LABEL_PRODUCTION_DATE = "Ngày sản xuất:";
    private static final String LABEL_WORKER = "Thợ phụ trách:";
    private static final String LABEL_WEIGHT = "Khối lượng ban đầu:";
    private static final String LABEL_PRODUCT_STATUS = "Trạng thái:";

    // ===== SIGNATURE =====
    private static final String SIGN_CREATOR = "Người lập phiếu";
    private static final String SIGN_WORKER = "Thợ phụ trách";
    private static final String SIGN_MANAGER = "Quản đốc xưởng";
    private static final String SIGN_NOTE = "(Ký và ghi rõ họ tên)";

    // ===== FOOTER =====
    private static final String PRINT_DATE_LABEL = "Ngày in: ";
    private static final String FOOTER_NOTE = "Phiếu này chỉ có giá trị khi có đầy đủ chữ ký xác nhận";

    // ===== OTHER =====
    private static final String WEIGHT_UNIT = " chỉ";

    @Autowired
    private TranslationService translationService;

    @Autowired
    private DataDefinitionService dataDefinitionService;

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    @Override
    protected String addContent(Document document, Map<String, Object> model, Locale locale, PdfWriter writer)
            throws DocumentException, IOException {

        Long id = Long.valueOf(model.get("id").toString());

        Entity productionOrder = dataDefinitionService
                .get("doji", "productionOrder")
                .get(id);

        // ===== HEADER + QR =====
        PdfPTable headerTable = new PdfPTable(3);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{3, 5, 2});

        String currentTime = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());

        PdfPCell leftCell = new PdfPCell(new Phrase(currentTime, FontUtils.getDejavuRegular9Dark()));
        leftCell.setBorder(PdfPCell.NO_BORDER);

        PdfPCell centerCell = new PdfPCell(new Phrase(
                "Phiếu công đoạn - " + productionOrder.getStringField("productCode"),
                FontUtils.getDejavuBold10Dark()));
        centerCell.setBorder(PdfPCell.NO_BORDER);
        centerCell.setHorizontalAlignment(Element.ALIGN_CENTER);

        // ===== QR =====
        Image qrImage = null;
        try {
            String qrText = "Ma don: " + productionOrder.getStringField("productCode");

            qrImage = generateQRCode(qrText);
            qrImage.scaleAbsolute(60, 60);
        } catch (Exception e) {
            e.printStackTrace();
        }

        PdfPCell rightCell;

        if (qrImage != null) {
            rightCell = new PdfPCell(qrImage);
        } else {
            rightCell = new PdfPCell(new Phrase(""));
        }
        rightCell.setBorder(PdfPCell.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        headerTable.addCell(leftCell);
        headerTable.addCell(centerCell);
        headerTable.addCell(rightCell);

        document.add(headerTable);
        document.add(new Paragraph(" "));

        addCompanyInfo(document);
        addProductionOrderInfo(document, productionOrder, locale);
        addProductInfo(document, productionOrder, locale);
        addNote(document, productionOrder);
        addSignatures(document);
        addFooter(document);

        return "productionOrder.pdf";
    }

    // ===== QR GENERATOR =====
    private Image generateQRCode(String text) throws Exception {

        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, 150, 150);

        int width = matrix.getWidth();
        int height = matrix.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }

        return Image.getInstance(image, null);
    }

    private void addCompanyInfo(Document document) throws DocumentException {

        // COMPANY NAME
        Paragraph company = new Paragraph(COMPANY_NAME, FontUtils.getDejavuBold10Dark());
        company.setSpacingAfter(5);
        document.add(company);

        // ADDRESS
        Paragraph address = new Paragraph(COMPANY_ADDRESS, FontUtils.getDejavuRegular9Dark());
        document.add(address);

        // CONTACT
        Paragraph contact = new Paragraph(COMPANY_CONTACT, FontUtils.getDejavuRegular9Dark()
        );
        contact.setSpacingAfter(15);

        document.add(contact);
    }

    private void addProductionOrderInfo(Document document, Entity productionOrder, Locale locale) throws DocumentException {

        // ===== TITLE =====
        Paragraph title = new Paragraph(TITLE_ORDER, FontUtils.getDejavuBold10Dark());
        title.setSpacingAfter(10);
        document.add(title);

        // ===== ORDER INFO HEADER =====
        Paragraph orderHeader = new Paragraph(TITLE_PRODUCT_ORDER, FontUtils.getDejavuBold10Dark());
        orderHeader.setSpacingAfter(8);
        document.add(orderHeader);

        // ===== ORDER INFO TABLE =====
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setSpacingAfter(10);

        addRow(table, LABEL_PO_NUMBER, productionOrder.getStringField("poNumber"));
        addRow(table, LABEL_CUSTOMER, productionOrder.getStringField("customerName"));
        addRow(table, LABEL_RECEIVE_DATE, DATE_FORMAT.format(productionOrder.getDateField("receiveDate")));
        addRow(table, LABEL_DUE_DATE, DATE_FORMAT.format(productionOrder.getDateField("dueDate")));
        addRow(table, LABEL_ORDER_STATUS, translationService.translate("doji.productionOrder.orderStatus.value." + productionOrder.getStringField("orderStatus"), locale));
        addRow(table, LABEL_PRIORITY, translationService.translate("doji.productionOrder.priority.value." + productionOrder.getStringField("priority"), locale));

        document.add(table);
    }

    private void addProductInfo(Document document, Entity productionOrder, Locale locale) throws DocumentException {

        // ===== TITLE =====
        Paragraph productHeader = new Paragraph(TITLE_PRODUCT, FontUtils.getDejavuBold10Dark());
        productHeader.setSpacingBefore(10);
        productHeader.setSpacingAfter(8);

        document.add(productHeader);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);

        addRow(table, LABEL_PRODUCT_CODE, productionOrder.getStringField("productCode"));
        addRow(table, LABEL_OPERATION, translationService.translate("doji.productionOrder.operationType.value." + productionOrder.getStringField("operationType"), locale));
        addRow(table, LABEL_PRODUCTION_DATE, DATE_FORMAT.format(productionOrder.getDateField("date")));
        addRow(table, LABEL_WORKER, productionOrder.getStringField("worker"));
        BigDecimal weight = productionOrder.getDecimalField("weight");

        String weightText = weight != null ? weight.stripTrailingZeros().toPlainString() + WEIGHT_UNIT : "";

        addRow(table, LABEL_WEIGHT, weightText);
        addRow(table, LABEL_PRODUCT_STATUS, translationService.translate("doji.productionOrder.status.value." + productionOrder.getStringField("status"), locale));

        document.add(table);
    }

    private void addRow(PdfPTable table, String label, String value) {

        PdfPCell labelCell = new PdfPCell(new Phrase(label, FontUtils.getDejavuBold8Dark()));
        labelCell.setBorder(PdfPCell.NO_BORDER);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value : "", FontUtils.getDejavuRegular9Dark()));
        valueCell.setBorder(PdfPCell.NO_BORDER);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void addNote(Document document, Entity productionOrder) throws DocumentException {

        Paragraph noteHeader = new Paragraph(TITLE_NOTE, FontUtils.getDejavuBold10Dark());
        noteHeader.setSpacingBefore(15);
        noteHeader.setSpacingAfter(5);

        document.add(noteHeader);

        String note = productionOrder.getStringField("note");

        if (note == null) {
            note = "";
        }

        Paragraph noteContent = new Paragraph(note, FontUtils.getDejavuRegular9Dark());

        noteContent.setSpacingAfter(15);

        document.add(noteContent);
    }

    private void addSignatures(Document document) throws DocumentException {

        PdfPTable signTable = new PdfPTable(3);
        signTable.setWidthPercentage(100);

        signTable.setSpacingBefore(20);

        addSignatureCell(signTable, SIGN_CREATOR);
        addSignatureCell(signTable, SIGN_WORKER);
        addSignatureCell(signTable, SIGN_MANAGER);

        document.add(signTable);
    }

    private void addSignatureCell(PdfPTable table, String title) {

        PdfPCell cell = new PdfPCell();
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph role = new Paragraph(title, FontUtils.getDejavuBold9Dark());
        role.setAlignment(Element.ALIGN_CENTER);

        Paragraph signLine = new Paragraph(SIGN_NOTE, FontUtils.getDejavuRegular9Dark());
        signLine.setAlignment(Element.ALIGN_CENTER);
        signLine.setSpacingBefore(5);

        Paragraph space = new Paragraph(" ");
        space.setSpacingBefore(40); // khoảng trống ký

        cell.addElement(role);
        cell.addElement(signLine);
        cell.addElement(space);

        table.addCell(cell);
    }

    private void addFooter(Document document) throws DocumentException {

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd/MM/yyyy");

        String printTime = sdf.format(new Date());

        Paragraph printDate = new Paragraph(PRINT_DATE_LABEL + printTime, FontUtils.getDejavuRegular9Dark());

        printDate.setSpacingBefore(20);

        Paragraph note = new Paragraph(FOOTER_NOTE, FontUtils.getDejavuRegular9Dark());

        document.add(printDate);
        document.add(note);
    }

    @Override
    protected void addTitle(Document document, Locale locale) {
        document.addTitle(translationService.translate("doji.report.title", locale));
    }
}
