package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import poly.edu.dto.CartItemDto;
import poly.edu.entity.Account;
import poly.edu.entity.Product;
import poly.edu.interceptor.AuthInterceptor;
import poly.edu.interceptor.LogInterceptor;
import poly.edu.repository.CategoryRepository;
import poly.edu.repository.ProductRepository;
import poly.edu.service.CartService;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiStoreController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartService cartService;

    public static final String SESSION_VOUCHER_KEY = "APPLIED_VOUCHER";

    private static final Map<String, Double[]> VOUCHER_RULES = Map.of(
            "DEVHOBBY100", new Double[]{0.0, 100000.0},   // fixed 100k
            "GUNDAM50",    new Double[]{0.0, 50000.0},    // fixed 50k
            "TET2026",     new Double[]{0.0, 150000.0},   // fixed 150k
            "FLASH-RGHINU",new Double[]{1.0, 13.0}        // 13% off
    );

    /* ==================== 1. JSON PRODUCT SEARCH ==================== */
    @GetMapping("/products/search")
    public List<Map<String, Object>> searchProducts(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "categoryId", required = false) String categoryId) {
        List<Product> list = productRepository.searchAdvanced(
                keyword != null && !keyword.isBlank() ? keyword.trim() : null,
                categoryId != null && !categoryId.isBlank() ? categoryId.trim() : null,
                null, null, true, PageRequest.of(0, 8)).getContent();

        List<Map<String, Object>> out = new ArrayList<>();
        for (Product p : list) {
            out.add(toProductJson(p));
        }
        return out;
    }

    /* ==================== 2. AUTOMATIC AI CHATBOX (DB-BACKED JSON) ==================== */
    @PostMapping("/chat")
    public Map<String, Object> aiChat(@RequestBody Map<String, String> payload) {
        String query = payload.getOrDefault("message", "").trim();
        String lower = query.toLowerCase(Locale.ROOT);

        List<Product> allActive = productRepository.findByActiveTrue(PageRequest.of(0, 30)).getContent();
        List<Product> matched = new ArrayList<>();

        for (Product p : allActive) {
            String pName = p.getName() != null ? p.getName().toLowerCase(Locale.ROOT) : "";
            String pCat = (p.getCategory() != null && p.getCategory().getName() != null)
                    ? p.getCategory().getName().toLowerCase(Locale.ROOT) : "";
            if (!lower.isBlank() && (pName.contains(lower) || pCat.contains(lower))) {
                matched.add(p);
            }
        }

        StringBuilder reply = new StringBuilder();
        if (lower.contains("dưới 1") || lower.contains("under 1") || lower.contains("beginner") || lower.contains("người mới") || lower.contains("rẻ")) {
            matched = allActive.stream()
                    .filter(p -> p.getPrice() != null && p.getPrice() <= 1_000_000)
                    .limit(4)
                    .toList();
            reply.append("Với ngân sách dưới 1.000.000đ cho người mới, kho DEVHOBBY hiện có ")
                    .append(matched.size()).append(" mẫu phù hợp bên dưới (dòng HG/dụng cụ dễ lắp, khớp chắc):");
        } else if (lower.contains("pg") || lower.contains("mgex") || lower.contains("mg") || lower.contains("rg") || lower.contains("hg") || lower.contains("motor")) {
            String token = lower.contains("mgex") ? "mgex" : lower.contains("pg") ? "pg" : lower.contains("rg") ? "rg" : lower.contains("mg") ? "mg" : lower.contains("hg") ? "hg" : "motor";
            matched = allActive.stream()
                    .filter(p -> p.getName() != null && p.getName().toLowerCase(Locale.ROOT).contains(token))
                    .limit(4)
                    .toList();
            reply.append("Mình đã lọc trực tiếp từ database các mẫu thuộc dòng ").append(token.toUpperCase()).append(" đang có sẵn:");
        } else if (lower.contains("kìm") || lower.contains("sơn") || lower.contains("gaia") || lower.contains("tool") || lower.contains("dụng cụ")) {
            matched = allActive.stream()
                    .filter(p -> p.getName() != null && (p.getName().toLowerCase(Locale.ROOT).contains("kìm")
                            || p.getName().toLowerCase(Locale.ROOT).contains("sơn")
                            || p.getName().toLowerCase(Locale.ROOT).contains("tamiya")
                            || (p.getCategory() != null && "TOOLS".equalsIgnoreCase(p.getCategory().getId()))))
                    .limit(4)
                    .toList();
            reply.append("Đây là các dụng cụ lắp ráp, kìm cắt & sơn chuyên dụng đang sẵn hàng tại kho:");
        } else if (lower.contains("ship") || lower.contains("vận chuyển") || lower.contains("vietqr") || lower.contains("mã") || lower.contains("voucher") || lower.contains("flash")) {
            reply.append("Đơn từ 1.000.000đ được Freeship toàn quốc. Bạn có thể thanh toán COD hoặc VietQR BIDV (STK: 5811768908 - LE THANH HAI). ")
                    .append("Mã ưu đãi đang mở: DEVHOBBY100 (-100k), GUNDAM50 (-50k), FLASH-RGHINU (-13%).");
        } else if (lower.contains("zalo") || lower.contains("liên hệ") || lower.contains("địa chỉ") || lower.contains("hotline")) {
            reply.append("Hangar DEVHOBBY tại Quy Nhơn Nam / Phù Mỹ, Gia Lai. Hotline/Zalo kỹ thuật: 0584477051 (mở cửa 08:30 - 21:00 hằng ngày).");
        } else {
            if (matched.isEmpty()) {
                for (String word : lower.split("\\s+")) {
                    if (word.length() < 2) continue;
                    for (Product p : allActive) {
                        if (p.getName() != null && p.getName().toLowerCase(Locale.ROOT).contains(word) && !matched.contains(p)) {
                            matched.add(p);
                        }
                    }
                }
            }
            if (!matched.isEmpty()) {
                matched = matched.stream().limit(4).toList();
                reply.append("Mình tìm thấy ").append(matched.size()).append(" sản phẩm khớp với yêu cầu \"").append(query).append("\" trong kho:");
            } else {
                matched = allActive.stream().limit(3).toList();
                reply.append("Kho DEVHOBBY hiện có ").append(allActive.size()).append(" mẫu đang bán thuộc ")
                        .append(categoryRepository.count()).append(" danh mục. Bạn có thể hỏi mình về PG, MGEX, RG, HG, dụng cụ Tamiya hoặc mã Flash Sale!");
            }
        }

        List<Map<String, Object>> productCards = matched.stream().map(this::toProductJson).toList();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("reply", reply.toString());
        res.put("products", productCards);
        return res;
    }

    /* ==================== 3. JSON CART & VOUCHER API ==================== */
    @GetMapping("/cart")
    public Map<String, Object> getCartJson(HttpSession session) {
        return buildCartPayload(session);
    }

    @PostMapping("/cart/add")
    public Map<String, Object> addCartJson(@RequestBody Map<String, Object> body, HttpSession session) {
        Integer productId = Integer.valueOf(String.valueOf(body.get("productId")));
        int qty = body.get("quantity") != null ? Integer.parseInt(String.valueOf(body.get("quantity"))) : 1;
        cartService.addProduct(session, productId, Math.max(1, qty));
        return buildCartPayload(session);
    }

    @PostMapping("/cart/update")
    public Map<String, Object> updateCartJson(@RequestBody Map<String, Object> body, HttpSession session) {
        Integer productId = Integer.valueOf(String.valueOf(body.get("productId")));
        int qty = Integer.parseInt(String.valueOf(body.get("quantity")));
        if (qty <= 0) {
            cartService.removeItem(session, productId);
        } else {
            cartService.updateItem(session, productId, qty, null, null, null);
        }
        return buildCartPayload(session);
    }

    @PostMapping("/cart/remove/{productId}")
    public Map<String, Object> removeCartJson(@PathVariable("productId") Integer productId, HttpSession session) {
        cartService.removeItem(session, productId);
        return buildCartPayload(session);
    }

    @PostMapping("/voucher/validate")
    public Map<String, Object> validateVoucher(@RequestBody Map<String, String> body, HttpSession session) {
        String code = body.getOrDefault("code", "").trim().toUpperCase(Locale.ROOT);
        double subtotal = cartService.getTotalAmount(session);

        Map<String, Object> res = new LinkedHashMap<>();
        if (code.isBlank()) {
            session.removeAttribute(SESSION_VOUCHER_KEY);
            res.put("valid", true);
            res.put("code", "");
            res.put("discount", 0.0);
            res.put("finalTotal", subtotal);
            res.put("message", "Đã bỏ mã giảm giá.");
            return res;
        }
        Double[] rule = VOUCHER_RULES.get(code);
        if (rule == null) {
            res.put("valid", false);
            res.put("message", "Mã ưu đãi không hợp lệ. Thử: DEVHOBBY100, GUNDAM50, FLASH-RGHINU");
            return res;
        }
        session.setAttribute(SESSION_VOUCHER_KEY, code);
        double discount = calculateDiscount(code, subtotal);
        res.put("valid", true);
        res.put("code", code);
        res.put("discount", discount);
        res.put("finalTotal", Math.max(0.0, subtotal - discount));
        res.put("message", "Áp dụng thành công mã " + code);
        return res;
    }

    /* ==================== 4. ADMIN INVENTORY & LOGS JSON API ==================== */
    @PostMapping("/admin/inventory/adjust")
    public ResponseEntity<Map<String, Object>> adjustInventory(@RequestBody Map<String, Object> body, HttpSession session) {
        Account user = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body(Map.of("error", "Không có quyền Admin"));
        }
        Integer productId = Integer.valueOf(String.valueOf(body.get("productId")));
        int delta = Integer.parseInt(String.valueOf(body.get("delta")));
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
        int nextStock = Math.max(0, (p.getStockQuantity() != null ? p.getStockQuantity() : 0) + delta);
        p.setStockQuantity(nextStock);
        productRepository.save(p);
        return ResponseEntity.ok(Map.of("ok", true, "productId", p.getId(), "stockQuantity", p.getStockQuantity()));
    }

    @GetMapping("/admin/logs")
    public ResponseEntity<List<Map<String, String>>> getLogs(HttpSession session) {
        Account user = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(LogInterceptor.getRecentLogs());
    }

    /* ==================== HELPERS ==================== */
    private Map<String, Object> buildCartPayload(HttpSession session) {
        List<CartItemDto> items = cartService.getItems(session);
        double subtotal = cartService.getTotalAmount(session);
        String voucher = (String) session.getAttribute(SESSION_VOUCHER_KEY);
        double discount = calculateDiscount(voucher, subtotal);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("items", items);
        res.put("count", cartService.getTotalQuantity(session));
        res.put("subtotal", subtotal);
        res.put("voucherCode", voucher != null ? voucher : "");
        res.put("discount", discount);
        res.put("finalTotal", Math.max(0.0, subtotal - discount));
        return res;
    }

    public static double calculateDiscount(String code, double subtotal) {
        if (code == null || code.isBlank() || subtotal <= 0) return 0.0;
        Double[] rule = VOUCHER_RULES.get(code.toUpperCase(Locale.ROOT));
        if (rule == null) return 0.0;
        if (rule[0] == 0.0) {
            return Math.min(rule[1], subtotal);
        }
        return Math.round(subtotal * rule[1] / 100.0);
    }

    private Map<String, Object> toProductJson(Product p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("price", p.getPrice());
        m.put("stockQuantity", p.getStockQuantity());
        m.put("image", p.getImage() != null ? p.getImage() : "/images/hero-gundam-hangar.jpg");
        m.put("categoryName", p.getCategory() != null ? p.getCategory().getName() : "GUNPLA");
        return m;
    }
}