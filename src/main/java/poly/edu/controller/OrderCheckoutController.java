package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.config.AppProperties;
import poly.edu.dto.CartItemDto;
import poly.edu.dto.CheckoutFormDto;
import poly.edu.entity.Account;
import poly.edu.entity.Invoice;
import poly.edu.entity.InvoiceDetail;
import poly.edu.interceptor.AuthInterceptor;
import poly.edu.repository.InvoiceDetailRepository;
import poly.edu.repository.InvoiceRepository;
import poly.edu.service.CartService;
import poly.edu.service.InvoiceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class OrderCheckoutController {

    private final CartService cartService;
    private final InvoiceService invoiceService;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;
    private final AppProperties appProperties;

    private Account currentUser(HttpSession session) {
        return (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
    }

    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model, RedirectAttributes ra) {
        List<CartItemDto> items = cartService.getItems(session);
        if (items.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Giỏ hàng đang trống, hãy chọn sản phẩm trước khi đặt mua.");
            return "redirect:/catalog";
        }
        Account user = currentUser(session);
        CheckoutFormDto form = new CheckoutFormDto();
        if (user != null) {
            form.setReceiverName(user.getFullname());
            form.setReceiverPhone(user.getPhone());
            form.setReceiverEmail(user.getEmail());
        }
        String voucher = (String) session.getAttribute(ApiStoreController.SESSION_VOUCHER_KEY);
        form.setVoucherCode(voucher);

        double rawTotal = cartService.getTotalAmount(session);
        double discount = ApiStoreController.calculateDiscount(voucher, rawTotal);

        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", rawTotal);
        model.addAttribute("voucherDiscount", discount);
        model.addAttribute("finalTotal", Math.max(0.0, rawTotal - discount));
        model.addAttribute("checkoutForm", form);
        model.addAttribute("bank", appProperties.getBank());
        model.addAttribute("viewName", "booking/checkout");
        return "layout/main";
    }

    @PostMapping("/checkout")
    public String processCheckout(@Valid @ModelAttribute("checkoutForm") CheckoutFormDto form,
                                  BindingResult bindingResult,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes ra) {
        List<CartItemDto> items = cartService.getItems(session);
        if (items.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Giỏ hàng đang trống.");
            return "redirect:/catalog";
        }
        double rawTotal = cartService.getTotalAmount(session);
        String voucher = (form.getVoucherCode() != null && !form.getVoucherCode().isBlank())
                ? form.getVoucherCode().trim().toUpperCase()
                : (String) session.getAttribute(ApiStoreController.SESSION_VOUCHER_KEY);
        double discount = ApiStoreController.calculateDiscount(voucher, rawTotal);

        if (bindingResult.hasErrors()) {
            model.addAttribute("cartItems", items);
            model.addAttribute("cartTotal", rawTotal);
            model.addAttribute("voucherDiscount", discount);
            model.addAttribute("finalTotal", Math.max(0.0, rawTotal - discount));
            model.addAttribute("bank", appProperties.getBank());
            model.addAttribute("viewName", "booking/checkout");
            return "layout/main";
        }

        try {
            Account user = currentUser(session);
            boolean paid = "VIETQR_BIDV".equalsIgnoreCase(form.getPaymentMethod());
            StringBuilder fullNote = new StringBuilder();
            fullNote.append("Người nhận: ").append(form.getReceiverName().trim())
                    .append(" | SĐT: ").append(form.getReceiverPhone().trim());
            if (form.getReceiverEmail() != null && !form.getReceiverEmail().isBlank()) {
                fullNote.append(" | Email: ").append(form.getReceiverEmail().trim());
            }
            if (discount > 0) {
                fullNote.append(" | Voucher ").append(voucher).append(" (-").append((long) discount).append("đ)");
            }
            if (form.getNote() != null && !form.getNote().isBlank()) {
                fullNote.append(" | Ghi chú: ").append(form.getNote().trim());
            }
            String safeNote = fullNote.length() > 255 ? fullNote.substring(0, 255) : fullNote.toString();

            Invoice saved = invoiceService.createFromCart(
                    user, items, form.getShippingAddress().trim(), safeNote, paid);
            cartService.clear(session);
            session.removeAttribute(ApiStoreController.SESSION_VOUCHER_KEY);
            ra.addFlashAttribute("successMsg", "Đặt hàng thành công! Mã hóa đơn #" + saved.getId());
            return "redirect:/orders/" + saved.getId();
        } catch (Exception e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("cartItems", items);
            model.addAttribute("cartTotal", rawTotal);
            model.addAttribute("voucherDiscount", discount);
            model.addAttribute("finalTotal", Math.max(0.0, rawTotal - discount));
            model.addAttribute("bank", appProperties.getBank());
            model.addAttribute("viewName", "booking/checkout");
            return "layout/main";
        }
    }

    @GetMapping("/orders")
    public String listOrders(HttpSession session, Model model) {
        Account user = currentUser(session);
        boolean isAdminOrStaff = "ADMIN".equalsIgnoreCase(user.getRole()) || "STAFF".equalsIgnoreCase(user.getRole());
        List<Invoice> invoices = isAdminOrStaff
                ? invoiceRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                : invoiceRepository.findByAccount_IdOrderByInvoiceDateDesc(user.getId());

        Map<Long, Double> orderTotals = new LinkedHashMap<>();
        Map<Long, Integer> orderQuantities = new LinkedHashMap<>();
        for (Invoice inv : invoices) {
            double sum = 0.0;
            int qty = 0;
            for (InvoiceDetail d : invoiceDetailRepository.findByInvoice_Id(inv.getId())) {
                int q = d.getQuantity() != null ? d.getQuantity() : 0;
                double p = d.getPrice() != null ? d.getPrice() : 0.0;
                sum += p * q;
                qty += q;
            }
            orderTotals.put(inv.getId(), sum);
            orderQuantities.put(inv.getId(), qty);
        }

        model.addAttribute("invoices", invoices);
        model.addAttribute("orderTotals", orderTotals);
        model.addAttribute("orderQuantities", orderQuantities);
        model.addAttribute("viewName", "booking/list");
        return "layout/main";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable("id") Long id, HttpSession session, Model model, RedirectAttributes ra) {
        Account user = currentUser(session);
        Invoice invoice = invoiceRepository.findById(id).orElse(null);
        if (invoice == null) {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy hóa đơn #" + id);
            return "redirect:/orders";
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        boolean isOwner = invoice.getAccount() != null && invoice.getAccount().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            return "redirect:/auth/access-denied";
        }
        List<InvoiceDetail> details = invoiceDetailRepository.findByInvoice_Id(id);
        double orderTotal = details.stream()
                .mapToDouble(d -> (d.getPrice() != null ? d.getPrice() : 0.0) * (d.getQuantity() != null ? d.getQuantity() : 0))
                .sum();
        model.addAttribute("invoice", invoice);
        model.addAttribute("details", details);
        model.addAttribute("orderTotal", orderTotal);
        model.addAttribute("viewName", "booking/detail");
        return "layout/main";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable("id") Long id, HttpSession session, RedirectAttributes ra) {
        try {
            invoiceService.cancelInvoice(id, currentUser(session));
            ra.addFlashAttribute("successMsg", "Đã hủy hóa đơn #" + id + " và hoàn lại tồn kho.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/orders";
    }
    @GetMapping("/orders/{id}/export/pdf")
    public ResponseEntity<byte[]> exportOrderPdf(@PathVariable("id") Long id, HttpSession session) {
        Account user = currentUser(session);
        Invoice invoice = invoiceRepository.findById(id).orElse(null);
        if (invoice == null) {
            return ResponseEntity.notFound().build();
        }
        boolean isAdminOrStaff = user != null && ("ADMIN".equalsIgnoreCase(user.getRole()) || "STAFF".equalsIgnoreCase(user.getRole()));
        boolean isOwner = user != null && invoice.getAccount() != null && invoice.getAccount().getId().equals(user.getId());
        if (!isAdminOrStaff && !isOwner) {
            return ResponseEntity.status(403).build();
        }

        List<InvoiceDetail> details = invoiceDetailRepository.findByInvoice_Id(id);
        double orderTotal = 0.0;
        for (InvoiceDetail d : details) {
            orderTotal += (d.getPrice() != null ? d.getPrice() : 0.0) * (d.getQuantity() != null ? d.getQuantity() : 0);
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);

        StringBuilder st = new StringBuilder();
        // Banner
        ordRectFill(st, 0, 762, 595, 80, "0.06 0.09 0.16");
        ordRectFill(st, 0, 758, 595, 4, "0.15 0.39 0.92");
        ordText(st, "/F2", 18, 40, 804, "1 1 1", "DEVHOBBY GUNDAM STORE");
        ordText(st, "/F1", 10, 40, 784, "0.80 0.86 0.95", "HOA DON BAN HANG & PHIEU GIAO MO HINH");
        ordText(st, "/F2", 13, 415, 804, "0.98 0.75 0.14", "HOA DON #" + invoice.getId());
        ordText(st, "/F1", 9.5, 415, 784, "0.80 0.86 0.95", "Trang thai: " + invoice.getStatus());

        // Info card
        ordRectFill(st, 40, 650, 515, 92, "0.97 0.98 0.99");
        ordRectStroke(st, 40, 650, 515, 92, "0.82 0.86 0.92");
        ordText(st, "/F2", 9.5, 52, 722, "0.12 0.23 0.37", "THONG TIN KHACH HANG & GIAO NHAN");
        ordText(st, "/F1", 9.5, 52, 703, "0.10 0.13 0.18", "Tai khoan: @" + ordAscii(invoice.getUsername()));
        ordText(st, "/F1", 9.5, 320, 703, "0.10 0.13 0.18", "Ngay lap: " + invoice.getInvoiceDate());
        ordText(st, "/F1", 9.5, 52, 684, "0.10 0.13 0.18", "Dia chi nhan: " + ordTrunc(ordAscii(invoice.getShippingAddress()), 68));
        ordText(st, "/F1", 9.5, 52, 665, "0.35 0.40 0.48", "Ghi chu: " + ordTrunc(ordAscii(invoice.getNote() != null ? invoice.getNote() : "Khong co"), 74));

        // Items Table
        int y = 620;
        ordText(st, "/F2", 11, 40, y, "0.12 0.23 0.37", "CHI TIET SAN PHAM TRONG DON HANG");
        y -= 10;
        ordRectFill(st, 40, y - 22, 515, 22, "0.12 0.23 0.37");
        ordText(st, "/F2", 9, 46, y - 15, "1 1 1", "STT");
        ordText(st, "/F2", 9, 76, y - 15, "1 1 1", "San pham");
        ordText(st, "/F2", 9, 275, y - 15, "1 1 1", "Nhan vien");
        ordText(st, "/F2", 9, 375, y - 15, "1 1 1", "Lich giao");
        ordText(st, "/F2", 9, 462, y - 15, "1 1 1", "SL");
        ordText(st, "/F2", 9, 490, y - 15, "1 1 1", "Thanh tien");
        y -= 22;

        int stt = 1;
        for (InvoiceDetail d : details) {
            if (y < 210) break;
            if (stt % 2 == 0) {
                ordRectFill(st, 40, y - 22, 515, 22, "0.97 0.98 0.99");
            }
            ordRectStroke(st, 40, y - 22, 515, 22, "0.85 0.89 0.93");
            int q = d.getQuantity() != null ? d.getQuantity() : 0;
            double p = d.getPrice() != null ? d.getPrice() : 0.0;
            double sub = p * q;
            ordText(st, "/F1", 9, 48, y - 14, "0.10 0.13 0.18", String.valueOf(stt));
            ordText(st, "/F2", 9, 76, y - 14, "0.10 0.13 0.18", ordTrunc(ordAscii(d.getProduct() != null ? d.getProduct().getName() : ""), 32));
            ordText(st, "/F1", 8.5, 275, y - 14, "0.25 0.30 0.38", ordTrunc(ordAscii(d.getStaff() != null ? d.getStaff().getFullName() : ""), 17));
            ordText(st, "/F1", 8, 375, y - 14, "0.25 0.30 0.38", d.getDeliveryDate() + " " + ordTrunc(ordAscii(d.getDeliverySlot()), 11));
            ordText(st, "/F2", 9, 465, y - 14, "0.10 0.13 0.18", String.valueOf(q));
            ordText(st, "/F2", 9, 490, y - 14, "0.06 0.45 0.32", nf.format(Math.round(sub)) + "d");
            y -= 22;
            stt++;
        }

        // Total Box
        y -= 14;
        ordRectFill(st, 315, y - 34, 240, 34, "0.93 0.96 1.00");
        ordRectStroke(st, 315, y - 34, 240, 34, "0.15 0.39 0.92");
        ordText(st, "/F2", 10, 326, y - 21, "0.12 0.23 0.37", "TONG THANH TOAN:");
        ordText(st, "/F2", 12, 435, y - 21, "0.78 0.12 0.12", nf.format(Math.round(orderTotal)) + " VND");

        // Payment & Signature box
        y -= 70;
        ordRectFill(st, 40, y - 48, 320, 48, "0.98 0.99 1.00");
        ordRectStroke(st, 40, y - 48, 320, 48, "0.85 0.89 0.93");
        ordText(st, "/F2", 9, 50, y - 16, "0.12 0.23 0.37", "THONG TIN THANH TOAN VIETQR BIDV");
        ordText(st, "/F1", 8.5, 50, y - 30, "0.25 0.30 0.38", "STK: 5811768908 - Chu TK: LE THANH HAI (BIDV)");
        ordText(st, "/F1", 8.5, 50, y - 42, "0.25 0.30 0.38", "Noi dung CK: DEVHOBBY #" + invoice.getId());

        ordText(st, "/F2", 9.5, 420, y - 16, "0.12 0.23 0.37", "XAC NHAN CUA HANG");
        ordText(st, "/F1", 8.5, 415, y - 42, "0.45 0.50 0.58", "(DEVHOBBY Hangar Quy Nhon)");

        // Footer
        ordRectFill(st, 40, 48, 515, 1, "0.80 0.84 0.90");
        ordText(st, "/F1", 8.5, 40, 34, "0.40 0.45 0.55",
                "Cam on quy khach da mua sam tai DEVHOBBY Gundam Store | Hotline/Zalo: 0584477051");

        byte[] pdfBytes = ordCompilePdf(st.toString());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"hoa-don-devhobby-" + invoice.getId() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    private void ordRectFill(StringBuilder st, int x, int y, int w, int h, String rgb) {
        st.append(rgb).append(" rg ").append(x).append(" ").append(y).append(" ").append(w).append(" ").append(h).append(" re f\n");
    }

    private void ordRectStroke(StringBuilder st, int x, int y, int w, int h, String rgb) {
        st.append("0.6 w ").append(rgb).append(" RG ").append(x).append(" ").append(y).append(" ").append(w).append(" ").append(h).append(" re S\n");
    }

    private void ordText(StringBuilder st, String font, double size, int x, int y, String rgb, String text) {
        String safe = ordAscii(text).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        st.append(rgb).append(" rg BT ").append(font).append(" ").append(size).append(" Tf 1 0 0 1 ")
                .append(x).append(" ").append(y).append(" Tm (").append(safe).append(") Tj ET\n");
    }

    private String ordTrunc(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String ordAscii(String input) {
        if (input == null) return "";
        String norm = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd').replace('Đ', 'D');
        return norm.replaceAll("[^\\x20-\\x7E]", "");
    }

    private byte[] ordCompilePdf(String streamContent) {
        byte[] contentBytes = streamContent.getBytes(StandardCharsets.US_ASCII);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        ordWriteAscii(baos, "%PDF-1.4\n");
        offsets.add(baos.size());
        ordWriteAscii(baos, "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");
        offsets.add(baos.size());
        ordWriteAscii(baos, "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");
        offsets.add(baos.size());
        ordWriteAscii(baos, "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >> endobj\n");
        offsets.add(baos.size());
        ordWriteAscii(baos, "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");
        offsets.add(baos.size());
        ordWriteAscii(baos, "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >> endobj\n");
        offsets.add(baos.size());
        ordWriteAscii(baos, "6 0 obj << /Length " + contentBytes.length + " >> stream\n");
        baos.writeBytes(contentBytes);
        ordWriteAscii(baos, "endstream endobj\n");
        int xrefPos = baos.size();
        ordWriteAscii(baos, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int off : offsets) {
            ordWriteAscii(baos, String.format("%010d 00000 n \n", off));
        }
        ordWriteAscii(baos, "trailer << /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF");
        return baos.toByteArray();
    }

    private void ordWriteAscii(ByteArrayOutputStream baos, String text) {
        baos.writeBytes(text.getBytes(StandardCharsets.US_ASCII));
    }
}