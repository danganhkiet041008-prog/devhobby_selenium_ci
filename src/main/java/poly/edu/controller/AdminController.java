package poly.edu.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.config.AppProperties;
import poly.edu.dto.CategoryRevenueStat;
import poly.edu.dto.ProductFormDto;
import poly.edu.entity.Account;
import poly.edu.entity.Category;
import poly.edu.entity.Invoice;
import poly.edu.entity.Product;
import poly.edu.repository.*;
import poly.edu.service.StoreContentService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final AccountRepository accountRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;
    private final AppProperties appProperties;
    private final StoreContentService contentService;

    /* ==================== 1. QUẢN LÝ LOẠI SẢN PHẨM ==================== */

    @GetMapping("/categories")
    public String categories(@RequestParam(name = "editId", required = false) String editId, Model model) {
        Category form = (editId != null && !editId.isBlank())
                ? categoryRepository.findById(editId).orElse(new Category())
                : new Category();
        model.addAttribute("categoryForm", form);
        model.addAttribute("categoryList", categoryRepository.findAll());
        model.addAttribute("viewName", "admin/categories");
        return "layout/main";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute("categoryForm") Category form, RedirectAttributes ra) {
        if (form.getId() == null || form.getId().isBlank() || form.getName() == null || form.getName().isBlank()) {
            ra.addFlashAttribute("errorMsg", "Mã loại và tên loại sản phẩm không được để trống.");
            return "redirect:/admin/categories";
        }
        form.setId(form.getId().trim().toUpperCase());
        form.setName(form.getName().trim());
        categoryRepository.save(form);
        ra.addFlashAttribute("successMsg", "Đã lưu loại sản phẩm: " + form.getId());
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable("id") String id, RedirectAttributes ra) {
        try {
            categoryRepository.deleteById(id);
            ra.addFlashAttribute("successMsg", "Đã xóa loại sản phẩm: " + id);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Không thể xóa loại đang có sản phẩm.");
        }
        return "redirect:/admin/categories";
    }

    /* ==================== 2. QUẢN LÝ SẢN PHẨM ==================== */

    @GetMapping("/products")
    public String products(
            @RequestParam(name = "editId", required = false) Integer editId,
            @RequestParam(name = "sort", defaultValue = "id,desc") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model) {
        ProductFormDto form = new ProductFormDto();
        if (editId != null) {
            productRepository.findById(editId).ifPresent(p -> {
                form.setId(p.getId());
                form.setName(p.getName());
                form.setImage(p.getImage());
                form.setPrice(p.getPrice());
                form.setStockQuantity(p.getStockQuantity());
                form.setDescription(p.getDescription());
                form.setActive(p.getActive());
                form.setCategoryId(p.getCategory().getId());
            });
        }

        String[] parts = sort.split(",");
        String prop = switch (parts[0]) {
            case "name" -> "name";
            case "price" -> "price";
            case "stockQuantity" -> "stockQuantity";
            default -> "id";
        };
        Sort.Direction dir = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1]))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(Math.max(0, page), 6, Sort.by(dir, prop));
        Page<Product> productPage = productRepository.findAll(pageable);

        model.addAttribute("productForm", form);
        model.addAttribute("productPage", productPage);
        model.addAttribute("sort", sort);
        model.addAttribute("viewName", "admin/products");
        return "layout/main";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("productForm") ProductFormDto form,
                              BindingResult bindingResult,
                              @RequestParam(name = "sort", defaultValue = "id,desc") String sort,
                              @RequestParam(name = "page", defaultValue = "0") int page,
                              Model model,
                              RedirectAttributes ra) throws IOException {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMsg", "Dữ liệu sản phẩm chưa hợp lệ, vui lòng kiểm tra lại.");
            model.addAttribute("productPage", productRepository.findAll(PageRequest.of(Math.max(0, page), 6)));
            model.addAttribute("sort", sort);
            model.addAttribute("viewName", "admin/products");
            return "layout/main";
        }

        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục: " + form.getCategoryId()));

        Product entity = (form.getId() != null)
                ? productRepository.findById(form.getId()).orElse(new Product())
                : new Product();

        entity.setName(form.getName().trim());
        entity.setPrice(form.getPrice());
        entity.setStockQuantity(form.getStockQuantity());
        entity.setDescription(form.getDescription());
        entity.setActive(form.getActive() != null ? form.getActive() : true);
        entity.setCategory(category);

        MultipartFile file = form.getImageFile();
        if (file != null && !file.isEmpty()) {
            Path uploadDir = Paths.get(appProperties.getUpload().getDir()).toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);
            String original = Path.of(file.getOriginalFilename() != null ? file.getOriginalFilename() : "img.png")
                    .getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = UUID.randomUUID().toString().substring(0, 8) + "_" + original;
            Files.copy(file.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            entity.setImage("/uploads/" + fileName);
        } else if (form.getImage() != null && !form.getImage().isBlank()) {
            entity.setImage(form.getImage().trim());
        } else if (entity.getImage() == null || entity.getImage().isBlank()) {
            entity.setImage("/images/logo.png");
        }

        productRepository.save(entity);
        ra.addFlashAttribute("successMsg", "Đã lưu sản phẩm: " + entity.getName());
        return "redirect:/admin/products?sort=" + sort + "&page=" + page;
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            productRepository.deleteById(id);
            ra.addFlashAttribute("successMsg", "Đã xóa sản phẩm #" + id);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Không thể xóa sản phẩm đã xuất hiện trong hóa đơn.");
        }
        return "redirect:/admin/products";
    }

    /* ==================== 3. QUẢN LÝ KHO HÀNG ==================== */

    @GetMapping("/inventory")
    public String inventory(Model model) {
        model.addAttribute("products", productRepository.findAll(Sort.by(Sort.Direction.ASC, "id")));
        model.addAttribute("viewName", "admin/inventory");
        return "layout/main";
    }

    @PostMapping("/inventory/adjust")
    public String adjustInventory(@RequestParam("productId") Integer productId,
                                  @RequestParam("delta") int delta,
                                  RedirectAttributes ra) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm #" + productId));
        int next = Math.max(0, (p.getStockQuantity() != null ? p.getStockQuantity() : 0) + delta);
        p.setStockQuantity(next);
        productRepository.save(p);
        ra.addFlashAttribute("successMsg", "Đã cập nhật tồn kho \"" + p.getName() + "\" -> " + next);
        return "redirect:/admin/inventory";
    }

    /* ==================== 4. QUẢN LÝ TÀI KHOẢN ==================== */

    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("accounts", accountRepository.findAll());
        model.addAttribute("viewName", "admin/accounts");
        return "layout/main";
    }

    @PostMapping("/accounts/{id}/update")
    public String updateAccountRoleStatus(@PathVariable("id") Integer id,
                                          @RequestParam("role") String role,
                                          @RequestParam("active") Boolean active,
                                          RedirectAttributes ra) {
        Account acc = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản #" + id));
        String cleanRole = "ADMIN".equalsIgnoreCase(role) ? "ADMIN"
                : ("STAFF".equalsIgnoreCase(role) ? "STAFF" : "CUSTOMER");
        acc.setRole(cleanRole);
        acc.setActive(Boolean.TRUE.equals(active));
        accountRepository.save(acc);
        ra.addFlashAttribute("successMsg", "Đã cập nhật tài khoản " + acc.getUsername());
        return "redirect:/admin/accounts";
    }

    /* ==================== 5. QUẢN LÝ HÓA ĐƠN ==================== */

    @GetMapping("/invoices")
    public String invoices(@RequestParam(name = "status", required = false) String status, Model model) {
        var list = (status != null && !status.isBlank())
                ? invoiceRepository.findByStatusOrderByInvoiceDateDesc(status.trim().toUpperCase())
                : invoiceRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        model.addAttribute("invoices", list);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("viewName", "admin/invoices");
        return "layout/main";
    }

    @PostMapping("/invoices/{id}/status")
    public String updateInvoiceStatus(@PathVariable("id") Long id,
                                      @RequestParam("status") String status,
                                      RedirectAttributes ra) {
        Invoice inv = invoiceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn #" + id));
        inv.setStatus(status.trim().toUpperCase());
        invoiceRepository.save(inv);
        ra.addFlashAttribute("successMsg", "Đã cập nhật trạng thái hóa đơn #" + id + " -> " + inv.getStatus());
        return "redirect:/admin/invoices";
    }

    /* ==================== 6. KHUYẾN MÃI & BÀI VIẾT ==================== */

    @GetMapping("/promotions")
    public String promotions(Model model) {
        model.addAttribute("promotions", contentService.getPromotions());
        model.addAttribute("viewName", "admin/promotions");
        return "layout/main";
    }

    @PostMapping("/promotions/save")
    public String savePromotion(@RequestParam("code") String code,
                                @RequestParam("type") String type,
                                @RequestParam("discountLabel") String discountLabel,
                                @RequestParam("title") String title,
                                @RequestParam("expiresAt") String expiresAt,
                                RedirectAttributes ra) {
        contentService.addPromotion(code, type, discountLabel, title, expiresAt);
        ra.addFlashAttribute("successMsg", "Đã kích hoạt khuyến mãi: " + code.toUpperCase());
        return "redirect:/admin/promotions";
    }

    @PostMapping("/promotions/toggle")
    public String togglePromotion(@RequestParam("code") String code, RedirectAttributes ra) {
        contentService.togglePromotion(code);
        ra.addFlashAttribute("successMsg", "Đã đổi trạng thái mã " + code);
        return "redirect:/admin/promotions";
    }

    @GetMapping("/articles")
    public String articles(Model model) {
        model.addAttribute("articles", contentService.getArticles("Tất cả"));
        model.addAttribute("viewName", "admin/articles");
        return "layout/main";
    }

    @PostMapping("/articles/save")
    public String saveArticle(@RequestParam("title") String title,
                              @RequestParam("category") String category,
                              @RequestParam("excerpt") String excerpt,
                              @RequestParam("content") String content,
                              @RequestParam(name = "image", required = false) String image,
                              RedirectAttributes ra) {
        contentService.addArticle(title, category, excerpt, content, image);
        ra.addFlashAttribute("successMsg", "Đã đăng bài viết mới: " + title);
        return "redirect:/admin/articles";
    }

    @PostMapping("/articles/delete")
    public String deleteArticle(@RequestParam("id") String id, RedirectAttributes ra) {
        contentService.deleteArticle(id);
        ra.addFlashAttribute("successMsg", "Đã xóa bài viết.");
        return "redirect:/admin/articles";
    }

    /* ==================== 7. BÁO CÁO THỐNG KÊ & EXPORT PDF ==================== */

    @GetMapping("/reports")
    public String reports(Model model) {
        List<CategoryRevenueStat> stats = invoiceDetailRepository.getRevenueStatsByCategory();
        double totalRev = 0.0;
        long totalQty = 0L;
        long totalLines = 0L;
        double maxRev = 1.0;
        List<String> chartLabels = new ArrayList<>();
        List<Double> chartRevenues = new ArrayList<>();

        for (CategoryRevenueStat s : stats) {
            double r = s.getTotalRevenue() != null ? s.getTotalRevenue() : 0.0;
            long q = s.getTotalQuantity() != null ? s.getTotalQuantity() : 0L;
            long c = s.getDetailCount() != null ? s.getDetailCount() : 0L;
            totalRev += r;
            totalQty += q;
            totalLines += c;
            if (r > maxRev) maxRev = r;
            chartLabels.add(s.getCategoryName());
            chartRevenues.add(r);
        }

        List<Invoice> allInvoices = invoiceRepository.findAll();
        long newCount = allInvoices.stream().filter(i -> "NEW".equalsIgnoreCase(i.getStatus())).count();
        long confirmedCount = allInvoices.stream().filter(i -> "CONFIRMED".equalsIgnoreCase(i.getStatus())).count();
        long doneCount = allInvoices.stream().filter(i -> "DONE".equalsIgnoreCase(i.getStatus())).count();
        long cancelledCount = allInvoices.stream().filter(i -> "CANCELLED".equalsIgnoreCase(i.getStatus())).count();

        List<Product> lowStockProducts = productRepository.findAll(Sort.by(Sort.Direction.ASC, "stockQuantity"))
                .stream()
                .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() <= 10)
                .toList();

        model.addAttribute("stats", stats);
        model.addAttribute("totalRev", totalRev);
        model.addAttribute("totalQty", totalQty);
        model.addAttribute("totalLines", totalLines);
        model.addAttribute("maxRev", maxRev);
        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("chartRevenues", chartRevenues);
        model.addAttribute("totalOrders", allInvoices.size());
        model.addAttribute("newCount", newCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("doneCount", doneCount);
        model.addAttribute("cancelledCount", cancelledCount);
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("topCustomers", invoiceRepository.findTopVipCustomers());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalAccounts", accountRepository.count());
        model.addAttribute("viewName", "admin/reports");
        return "layout/main";
    }

    @GetMapping("/reports/export/pdf")
    public ResponseEntity<byte[]> exportReportPdf() {
        List<CategoryRevenueStat> stats = invoiceDetailRepository.getRevenueStatsByCategory();
        List<Object[]> topCustomers = invoiceRepository.findTopVipCustomers();
        List<Invoice> allInvoices = invoiceRepository.findAll();
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);

        double grandTotal = 0.0;
        long totalSoldQty = 0L;
        for (CategoryRevenueStat s : stats) {
            grandTotal += s.getTotalRevenue() != null ? s.getTotalRevenue() : 0.0;
            totalSoldQty += s.getTotalQuantity() != null ? s.getTotalQuantity() : 0L;
        }
        long activeOrders = allInvoices.stream()
                .filter(i -> !"CANCELLED".equalsIgnoreCase(i.getStatus()))
                .count();

        StringBuilder st = new StringBuilder();
        // Header Banner
        pdfRectFill(st, 0, 762, 595, 80, "0.06 0.09 0.16");
        pdfRectFill(st, 0, 758, 595, 4, "0.15 0.39 0.92");
        pdfText(st, "/F2", 18, 40, 804, "1 1 1", "DEVHOBBY GUNDAM STORE");
        pdfText(st, "/F1", 10, 40, 784, "0.80 0.86 0.95", "BAO CAO THONG KE DOANH THU & DON HANG");
        pdfText(st, "/F1", 9, 415, 804, "0.80 0.86 0.95", "Ngay xuat: " + java.time.LocalDate.now());
        pdfText(st, "/F1", 9, 415, 784, "0.80 0.86 0.95", "Quy Nhon, Gia Lai");

        // 4 KPI Cards
        drawKpiCard(st, 40, 672, 122, 64, "0.15 0.39 0.92", "DOANH THU HOP LE", nf.format(Math.round(grandTotal)) + " d");
        drawKpiCard(st, 171, 672, 122, 64, "0.06 0.72 0.51", "DON HOP LE / TONG", activeOrders + " / " + allInvoices.size());
        drawKpiCard(st, 302, 672, 122, 64, "0.96 0.62 0.04", "TONG SAN PHAM", String.valueOf(productRepository.count()));
        drawKpiCard(st, 433, 672, 122, 64, "0.39 0.40 0.95", "TAI KHOAN", String.valueOf(accountRepository.count()));

        // Section 1: Category Revenue Table
        int y = 636;
        pdfText(st, "/F2", 12, 40, y, "0.12 0.23 0.37", "1. DOANH THU THEO DANH MUC (LOAI TRU DON CANCELLED)");
        y -= 10;
        pdfRectFill(st, 40, y - 22, 515, 22, "0.12 0.23 0.37");
        pdfText(st, "/F2", 9.5, 48, y - 15, "1 1 1", "Danh muc");
        pdfText(st, "/F2", 9.5, 275, y - 15, "1 1 1", "Luot mua");
        pdfText(st, "/F2", 9.5, 355, y - 15, "1 1 1", "SL ban");
        pdfText(st, "/F2", 9.5, 435, y - 15, "1 1 1", "Doanh thu (VND)");
        y -= 22;

        int rowIdx = 0;
        for (CategoryRevenueStat s : stats) {
            if (y < 230) break;
            if (rowIdx % 2 == 1) {
                pdfRectFill(st, 40, y - 20, 515, 20, "0.97 0.98 0.99");
            }
            pdfRectStroke(st, 40, y - 20, 515, 20, "0.85 0.89 0.93");
            double rev = s.getTotalRevenue() != null ? s.getTotalRevenue() : 0.0;
            pdfText(st, "/F1", 9.5, 48, y - 14, "0.10 0.13 0.18", truncateAscii(toAscii(s.getCategoryName()), 36));
            pdfText(st, "/F1", 9.5, 285, y - 14, "0.10 0.13 0.18", String.valueOf(s.getDetailCount() != null ? s.getDetailCount() : 0L));
            pdfText(st, "/F1", 9.5, 362, y - 14, "0.10 0.13 0.18", String.valueOf(s.getTotalQuantity() != null ? s.getTotalQuantity() : 0L));
            pdfText(st, "/F2", 9.5, 435, y - 14, "0.06 0.45 0.32", nf.format(Math.round(rev)) + " VND");
            y -= 20;
            rowIdx++;
        }
        // Summary row
        pdfRectFill(st, 40, y - 22, 515, 22, "0.93 0.96 1.00");
        pdfRectStroke(st, 40, y - 22, 515, 22, "0.15 0.39 0.92");
        pdfText(st, "/F2", 10, 48, y - 15, "0.12 0.23 0.37", "TONG CONG");
        pdfText(st, "/F2", 10, 362, y - 15, "0.12 0.23 0.37", String.valueOf(totalSoldQty));
        pdfText(st, "/F2", 10, 435, y - 15, "0.75 0.15 0.15", nf.format(Math.round(grandTotal)) + " VND");
        y -= 48;

        // Section 2: Top VIP Customers Table
        pdfText(st, "/F2", 12, 40, y, "0.12 0.23 0.37", "2. TOP KHACH HANG VIP");
        y -= 10;
        pdfRectFill(st, 40, y - 22, 515, 22, "0.12 0.23 0.37");
        pdfText(st, "/F2", 9.5, 48, y - 15, "1 1 1", "Tai khoan");
        pdfText(st, "/F2", 9.5, 165, y - 15, "1 1 1", "Ho va ten");
        pdfText(st, "/F2", 9.5, 355, y - 15, "1 1 1", "So don");
        pdfText(st, "/F2", 9.5, 435, y - 15, "1 1 1", "Tong chi tieu (VND)");
        y -= 22;

        rowIdx = 0;
        for (Object[] tc : topCustomers) {
            if (y < 90) break;
            if (rowIdx % 2 == 1) {
                pdfRectFill(st, 40, y - 20, 515, 20, "0.97 0.98 0.99");
            }
            pdfRectStroke(st, 40, y - 20, 515, 20, "0.85 0.89 0.93");
            double spent = tc[3] != null ? ((Number) tc[3]).doubleValue() : 0.0;
            pdfText(st, "/F2", 9.5, 48, y - 14, "0.15 0.39 0.92", "@" + truncateAscii(toAscii(String.valueOf(tc[0])), 18));
            pdfText(st, "/F1", 9.5, 165, y - 14, "0.10 0.13 0.18", truncateAscii(toAscii(String.valueOf(tc[1])), 28));
            pdfText(st, "/F1", 9.5, 365, y - 14, "0.10 0.13 0.18", String.valueOf(tc[2]));
            pdfText(st, "/F2", 9.5, 435, y - 14, "0.10 0.13 0.18", nf.format(Math.round(spent)) + " VND");
            y -= 20;
            rowIdx++;
        }

        // Footer
        pdfRectFill(st, 40, 48, 515, 1, "0.80 0.84 0.90");
        pdfText(st, "/F1", 8.5, 40, 34, "0.40 0.45 0.55",
                "DEVHOBBY Gundam Store | Hotline/Zalo: 0584477051 | VietQR BIDV: 5811768908 (LE THANH HAI)");

        byte[] pdfBytes = compilePdfStream(st.toString());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bao-cao-thong-ke-devhobby.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    private void drawKpiCard(StringBuilder st, int x, int y, int w, int h, String accentRgb, String label, String val) {
        pdfRectFill(st, x, y, w, h, "0.98 0.99 1.00");
        pdfRectStroke(st, x, y, w, h, "0.82 0.86 0.92");
        pdfRectFill(st, x, y + h - 4, w, 4, accentRgb);
        pdfText(st, "/F2", 8, x + 10, y + h - 22, "0.40 0.45 0.55", label);
        pdfText(st, "/F2", 12, x + 10, y + 16, "0.06 0.09 0.16", val);
    }

    private void pdfRectFill(StringBuilder st, int x, int y, int w, int h, String rgb) {
        st.append(rgb).append(" rg ").append(x).append(" ").append(y).append(" ").append(w).append(" ").append(h).append(" re f\n");
    }

    private void pdfRectStroke(StringBuilder st, int x, int y, int w, int h, String rgb) {
        st.append("0.6 w ").append(rgb).append(" RG ").append(x).append(" ").append(y).append(" ").append(w).append(" ").append(h).append(" re S\n");
    }

    private void pdfText(StringBuilder st, String font, double size, int x, int y, String rgb, String text) {
        String safe = toAscii(text).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        st.append(rgb).append(" rg BT ").append(font).append(" ").append(size).append(" Tf 1 0 0 1 ")
                .append(x).append(" ").append(y).append(" Tm (").append(safe).append(") Tj ET\n");
    }

    private String truncateAscii(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String toAscii(String input) {
        if (input == null) return "";
        String norm = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd').replace('Đ', 'D');
        return norm.replaceAll("[^\\x20-\\x7E]", "");
    }

    private byte[] compilePdfStream(String streamContent) {
        byte[] contentBytes = streamContent.getBytes(StandardCharsets.US_ASCII);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(baos, "%PDF-1.4\n");

        offsets.add(baos.size());
        writeAscii(baos, "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");

        offsets.add(baos.size());
        writeAscii(baos, "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");

        offsets.add(baos.size());
        writeAscii(baos, "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >> endobj\n");

        offsets.add(baos.size());
        writeAscii(baos, "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");

        offsets.add(baos.size());
        writeAscii(baos, "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >> endobj\n");

        offsets.add(baos.size());
        writeAscii(baos, "6 0 obj << /Length " + contentBytes.length + " >> stream\n");
        baos.writeBytes(contentBytes);
        writeAscii(baos, "endstream endobj\n");

        int xrefPos = baos.size();
        writeAscii(baos, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int off : offsets) {
            writeAscii(baos, String.format("%010d 00000 n \n", off));
        }
        writeAscii(baos, "trailer << /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF");
        return baos.toByteArray();
    }

    private void writeAscii(ByteArrayOutputStream baos, String text) {
        baos.writeBytes(text.getBytes(StandardCharsets.US_ASCII));
    }
}