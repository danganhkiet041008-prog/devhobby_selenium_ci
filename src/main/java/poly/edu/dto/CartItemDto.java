package poly.edu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {
    private Integer productId;
    private String productName;
    private String image;
    private Double price;
    private Integer quantity;
    private Integer staffId;
    private String staffName;
    private LocalDate deliveryDate;
    private String deliverySlot;

    public Double getSubtotal() {
        double p = price != null ? price : 0.0;
        int q = quantity != null ? quantity : 0;
        return p * q;
    }
}
