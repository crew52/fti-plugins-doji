package com.fti.doji.print;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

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
    @Autowired
    private TranslationService translationService;

    @Autowired
    private DataDefinitionService dataDefinitionService;

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    @Override
    protected String addContent(Document document, Map<String, Object> model, Locale locale, PdfWriter writer)
            throws DocumentException, IOException {

        Long id = Long.valueOf(model.get("id").toString());

        Entity productionOrderEntity = dataDefinitionService
                .get("doji", "productionOrder")
                .get(id);

        // ====== 1. HEADER TIME + DOCUMENT ======

        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);

        SimpleDateFormat sdf = new SimpleDateFormat("M/d/yy, h:mm a");
        String currentTime = sdf.format(new Date());

        PdfPCell leftCell = new PdfPCell(new Phrase(currentTime, FontUtils.getDejavuRegular9Dark()));
        leftCell.setBorder(PdfPCell.NO_BORDER);
        leftCell.setHorizontalAlignment(Element.ALIGN_LEFT);

        PdfPCell rightCell = new PdfPCell(
                new Phrase("Phiếu công đoạn - " + productionOrderEntity.getStringField("productCode"), FontUtils.getDejavuBold10Dark()
                )
        );
        rightCell.setBorder(PdfPCell.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        headerTable.addCell(leftCell);
        headerTable.addCell(rightCell);

        document.add(headerTable);

        document.add(new Paragraph(" "));

        // company info
        addCompanyInfo(document);
        addProductionOrderInfo(document, productionOrderEntity, locale);
        addProductInfo(document, productionOrderEntity, locale);
        addNote(document, productionOrderEntity);
        addSignatures(document);
        addFooter(document);

        return "productionOrder.pdf";
    }

    private void addCompanyInfo(Document document) throws DocumentException {

        // COMPANY NAME
        Paragraph company = new Paragraph("CÔNG TY VÀNG BẠC DOJI", FontUtils.getDejavuBold10Dark());
        company.setSpacingAfter(5);
        document.add(company);

        // ADDRESS
        Paragraph address = new Paragraph("Địa chỉ: 319 Võ Văn Tần, P.5, Q.3, TP.HCM", FontUtils.getDejavuRegular9Dark());
        document.add(address);

        // CONTACT
        Paragraph contact = new Paragraph("Điện thoại: (028) 3930 3456 | Email: info@doji.vn", FontUtils.getDejavuRegular9Dark()
        );
        contact.setSpacingAfter(15);

        document.add(contact);
    }

    private void addProductionOrderInfo(Document document, Entity productionOrder, Locale locale) throws DocumentException {

        // ===== TITLE =====
        Paragraph title = new Paragraph("PHIẾU CÔNG ĐOẠN SẢN XUẤT", FontUtils.getDejavuBold10Dark());
        title.setSpacingAfter(10);
        document.add(title);

        // ===== ORDER INFO HEADER =====
        Paragraph orderHeader = new Paragraph("THÔNG TIN ĐƠN HÀNG", FontUtils.getDejavuBold10Dark());
        orderHeader.setSpacingAfter(8);
        document.add(orderHeader);

        // ===== ORDER INFO TABLE =====
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setSpacingAfter(10);

        addRow(table, "Số đơn hàng:", productionOrder.getStringField("poNumber"));
        addRow(table, "Khách hàng:", productionOrder.getStringField("customerName"));
        addRow(table, "Ngày nhận:", DATE_FORMAT.format(productionOrder.getDateField("receiveDate")));
        addRow(table, "Ngày trả:", DATE_FORMAT.format(productionOrder.getDateField("dueDate")));
        addRow(table, "Trạng thái:", translationService.translate("doji.productionOrder.orderStatus.value." + productionOrder.getStringField("orderStatus"), locale));
        addRow(table, "Độ ưu tiên:", translationService.translate("doji.productionOrder.priority.value." + productionOrder.getStringField("priority"), locale));

        document.add(table);
    }

    private void addProductInfo(Document document, Entity productionOrder, Locale locale) throws DocumentException {

        // ===== TITLE =====
        Paragraph productHeader = new Paragraph("THÔNG TIN SẢN PHẨM", FontUtils.getDejavuBold10Dark());
        productHeader.setSpacingBefore(10);
        productHeader.setSpacingAfter(8);

        document.add(productHeader);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);

        addRow(table, "Mã hàng:", productionOrder.getStringField("productCode"));
        addRow(table, "Công đoạn:", translationService.translate("doji.productionOrder.operationType.value." + productionOrder.getStringField("operationType"), locale));
        addRow(table, "Ngày sản xuất:", DATE_FORMAT.format(productionOrder.getDateField("date")));
        addRow(table, "Thợ phụ trách:", productionOrder.getStringField("worker"));
        BigDecimal weight = productionOrder.getDecimalField("weight");

        String weightText = weight != null ? weight.stripTrailingZeros().toPlainString() + " chỉ" : "";

        addRow(table, "Khối lượng ban đầu:", weightText);
        addRow(table, "Trạng thái:", translationService.translate("doji.productionOrder.status.value." + productionOrder.getStringField("status"), locale));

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

        Paragraph noteHeader = new Paragraph("GHI CHÚ", FontUtils.getDejavuBold10Dark());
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

        addSignatureCell(signTable, "Người lập phiếu");
        addSignatureCell(signTable, "Thợ phụ trách");
        addSignatureCell(signTable, "Quản đốc xưởng");

        document.add(signTable);
    }

    private void addSignatureCell(PdfPTable table, String title) {

        PdfPCell cell = new PdfPCell();
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph role = new Paragraph(title, FontUtils.getDejavuBold9Dark());
        role.setAlignment(Element.ALIGN_CENTER);

        Paragraph signLine = new Paragraph("(Ký và ghi rõ họ tên)", FontUtils.getDejavuRegular9Dark());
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

        Paragraph printDate = new Paragraph("Ngày in: " + printTime, FontUtils.getDejavuRegular9Dark());

        printDate.setSpacingBefore(20);

        Paragraph note = new Paragraph("Phiếu này chỉ có giá trị khi có đầy đủ chữ ký xác nhận", FontUtils.getDejavuRegular9Dark());

        document.add(printDate);
        document.add(note);
    }

    @Override
    protected void addTitle(Document document, Locale locale) {
        document.addTitle(translationService.translate("doji.report.title", locale));
    }
}
