package poly.edu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRevenueStat {
    private String categoryId;
    private String categoryName;
    private Long detailCount;
    private Long totalQuantity;
    private Double totalRevenue;
    private Double avgPrice;
    private Double maxPrice;
    private Double minPrice;
}