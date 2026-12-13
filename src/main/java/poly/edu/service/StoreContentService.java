package poly.edu.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;
import poly.edu.dto.ContactFormDto;
import poly.edu.dto.PreorderFormDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class StoreContentService {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleItem {
        private String id;
        private String category;
        private String date;
        private String title;
        private String excerpt;
        private String image;
        private String content;
        private Double estimatedPrice;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PromotionItem {
        private String code;
        private String type; // VOUCHER or FLASH_SALE
        private String discountLabel;
        private String title;
        private String expiresAt;
        private boolean active;
    }

    private final List<ArticleItem> articles = new CopyOnWriteArrayList<>(List.of(
            new ArticleItem("pg-unleashed-restock", "Hàng mới về", "15/04/2026",
                    "PG Unleashed 1/60 RX-78-2 Gundam đợt Restock 2026",
                    "Phiên bản Perfect Grade Unleashed huyền thoại đã cập bến kho DEVHOBBY với số lượng giới hạn.",
                    "/images/Pg_cu.webp",
                    "Phiên bản Perfect Grade Unleashed 1/60 RX-78-2 Gundam tiếp tục là đỉnh cao kỹ thuật Gunpla của Bandai Spirits với khung xương đa tầng kim loại, hệ thống LED tích hợp ở đầu và lò phản ứng ngực, cùng hơn 90 điểm khớp linh hoạt.",
                    5890000.0),
            new ArticleItem("mgex-strike-freedom", "Hàng mới về", "12/04/2026",
                    "Về hàng MGEX 1/100 Strike Freedom & Combo Decal Nước",
                    "Bộ kit mạ vàng 3 sắc độ đẹp nhất phân khúc 1/100 đã sẵn hàng kèm ưu đãi decal.",
                    "/images/MNP-XH15-lubu.jpg",
                    "MGEX 1/100 Strike Freedom Gundam nổi bật với kết cấu khung Extreme Metallic Combination gồm 3 tông vàng mạ tĩnh điện, chi tiết khắc chìm sắc nét và bộ cánh Super Dragoon hoành tráng.",
                    3450000.0),
            new ArticleItem("mg-gundam-vidar", "Sắp mở bán", "20/04/2026",
                    "MG 1/100 Gundam Vidar (Iron-Blooded Orphans) bản cập nhật khung Gundam Frame",
                    "Mẫu Master Grade được chờ đón nhất từ IBO với khung xương mới và bộ súng đôi Burst Saber.",
                    "/images/rg-star-build-strike.webp",
                    "Sau thành công của MG Barbatos, Bandai tiếp tục tung ra MG 1/100 Gundam Vidar với bộ khung Gundam Frame nâng cấp xi-lanh thủy lực kim loại cực kỳ chắc chắn.",
                    1580000.0),
            new ArticleItem("tokusatsu-csm-preorder", "Pre Order", "25/04/2026",
                    "Mở đặt trước Complete Selection Modification (CSM) & DX Sentai Robo",
                    "Nhận cọc các dòng Belt Kamen Rider CSM bản 2026 và Super Sentai Mecha chính hãng Bandai.",
                    "/images/logo2.png",
                    "DEVHOBBY mở cổng Pre-order các dòng Tokusatsu cao cấp: DX Boonboomger Robo, CSM Faiz Gear Ver.2 và các mẫu Figure-rise Standard Kamen Rider.",
                    2150000.0)
    ));

    private final List<PromotionItem> promotions = new CopyOnWriteArrayList<>(List.of(
            new PromotionItem("DEVHOBBY100", "Mã Voucher", "-100.000đ", "Giảm 100.000đ cho đơn từ 1.000.000đ", "2026-12-31", true),
            new PromotionItem("GUNDAM50", "Mã Voucher", "-50.000đ", "Ưu đãi thành viên mới DEVHOBBY", "2026-12-31", true),
            new PromotionItem("FLASH-RGHINU", "Flash Sale SP", "-13%", "Flash Sale RG Hi-Nu & Kit 1/144", "2026-12-31", true),
            new PromotionItem("TET2026", "Mã Voucher", "-150.000đ", "Siêu Sale Mùa Lễ Hội Gunpla", "2026-12-31", true)
    ));

    private final List<Map<String, String>> preorderLogs = new CopyOnWriteArrayList<>();
    private final List<Map<String, String>> contactLogs = new CopyOnWriteArrayList<>();

    public List<ArticleItem> getArticles(String category) {
        if (category == null || category.isBlank() || "Tất cả".equalsIgnoreCase(category)) {
            return articles;
        }
        return articles.stream()
                .filter(a -> a.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    public ArticleItem getArticleById(String id) {
        return articles.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(articles.get(0));
    }

    public void addArticle(String title, String category, String excerpt, String content, String image) {
        String id = "art-" + UUID.randomUUID().toString().substring(0, 6);
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        articles.add(0, new ArticleItem(
                id,
                category != null && !category.isBlank() ? category : "Hàng mới về",
                date,
                title,
                excerpt,
                image != null && !image.isBlank() ? image : "/images/hero-gundam-hangar.jpg",
                content,
                1500000.0));
    }

    public void deleteArticle(String id) {
        articles.removeIf(a -> a.getId().equals(id));
    }

    public List<PromotionItem> getPromotions() {
        return promotions;
    }

    public void addPromotion(String code, String type, String discountLabel, String title, String expiresAt) {
        String clean = code.trim().toUpperCase(Locale.ROOT);
        promotions.removeIf(p -> p.getCode().equalsIgnoreCase(clean));
        promotions.add(0, new PromotionItem(clean, type, discountLabel, title, expiresAt, true));
    }

    public void togglePromotion(String code) {
        for (PromotionItem p : promotions) {
            if (p.getCode().equalsIgnoreCase(code)) {
                p.setActive(!p.isActive());
            }
        }
    }

    public void savePreorder(PreorderFormDto dto) {
        preorderLogs.add(0, Map.of(
                "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")),
                "product", dto.getProductTitle(),
                "fullName", dto.getFullName(),
                "phone", dto.getPhone(),
                "email", dto.getEmail(),
                "quantity", String.valueOf(dto.getQuantity())
        ));
    }

    public void saveContact(ContactFormDto dto) {
        contactLogs.add(0, Map.of(
                "time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")),
                "fullName", dto.getFullName(),
                "phone", dto.getPhone(),
                "email", dto.getEmail(),
                "subject", dto.getSubject(),
                "message", dto.getMessage()
        ));
    }

    public List<Map<String, String>> getPreorderLogs() {
        return preorderLogs;
    }

    public List<Map<String, String>> getContactLogs() {
        return contactLogs;
    }
}