package com.example.ecommerce.service;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderDetail;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final Locale locale = new Locale("vi", "VN");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);

    public ByteArrayInputStream generateOrdersExcelReport(List<Order> orders) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("BaoCaoDonHang");

            // Tạo Header
            String[] headers = {"Mã ĐH", "Tên Khách Hàng", "Ngày Đặt", "Sản phẩm", "Tổng Tiền", "Trạng Thái"};
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < headers.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(headers[col]);
            }

            // Điền dữ liệu
            int rowIdx = 1;
            for (Order order : orders) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue("#" + order.getId());
                row.createCell(1).setCellValue(order.getCustomerName());
                row.createCell(2).setCellValue(order.getCreatedAt().format(formatter));

                String productsStr = order.getOrderDetails().stream()
                        .map(d -> d.getProduct().getName() + " (x" + d.getQuantity() + ")")
                        .reduce((s1, s2) -> s1 + ", " + s2).orElse("");
                row.createCell(3).setCellValue(productsStr);

                row.createCell(4).setCellValue(currencyFormatter.format(order.getTotalPrice()));
                row.createCell(5).setCellValue(order.getStatus().toString());
            }
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    public ByteArrayInputStream generateOrdersPdfReport(List<Order> orders) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            font.setSize(18);
            font.setColor(Color.BLUE);
            document.add(new Paragraph("Báo cáo Doanh thu Đơn hàng", font));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100f);
            table.setWidths(new float[] {1f, 3f, 2.5f, 5f, 2.5f, 2f});
            table.setSpacingBefore(10);

            // Table Header
            String[] headers = {"Mã ĐH", "Tên Khách Hàng", "Ngày Đặt", "Sản phẩm", "Tổng Tiền", "Trạng Thái"};
            for(String header : headers){
                PdfPCell cell = new PdfPCell(new Phrase(header));
                cell.setBackgroundColor(Color.LIGHT_GRAY);
                table.addCell(cell);
            }

            // Table Data
            for (Order order : orders) {
                table.addCell("#" + order.getId());
                table.addCell(order.getCustomerName());
                table.addCell(order.getCreatedAt().format(formatter));
                String productsStr = order.getOrderDetails().stream()
                        .map(d -> d.getProduct().getName() + " (x" + d.getQuantity() + ")")
                        .reduce((s1, s2) -> s1 + ", " + s2).orElse("");
                table.addCell(productsStr);
                table.addCell(currencyFormatter.format(order.getTotalPrice()));
                table.addCell(order.getStatus().toString());
            }

            document.add(table);
            document.close();
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}