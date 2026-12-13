package poly.edu.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PreorderFormDto {

    @NotBlank(message = "Tên sản phẩm đặt trước không được để trống")
    private String productTitle;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)(3|5|7|8|9)[0-9]{8}$",
            message = "Số điện thoại Việt Nam không hợp lệ (VD: 0912345678)")
    private String phone;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email phải đúng chuẩn (VD: name@gmail.com)")
    private String email;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    @Max(value = 20, message = "Số lượng tối đa là 20")
    private Integer quantity = 1;

    @Size(max = 300, message = "Ghi chú tối đa 300 ký tự")
    private String note;
}