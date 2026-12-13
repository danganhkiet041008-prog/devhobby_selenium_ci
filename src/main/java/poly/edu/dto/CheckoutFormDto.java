package poly.edu.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CheckoutFormDto {

    @NotBlank(message = "Họ và tên người nhận không được để trống")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String receiverName;

    @NotBlank(message = "Số điện thoại nhận hàng không được để trống")
    @Pattern(regexp = "^(0|\\+84)(3|5|7|8|9)[0-9]{8}$",
            message = "Số điện thoại Việt Nam không hợp lệ (VD: 0912345678)")
    private String receiverPhone;

    @Email(message = "Email không hợp lệ")
    @Pattern(regexp = "^$|^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email phải đúng chuẩn (VD: name@gmail.com)")
    private String receiverEmail;

    @NotBlank(message = "Địa chỉ nhận hàng không được để trống")
    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String shippingAddress;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String note;

    @Size(max = 50)
    private String voucherCode;

    @NotBlank(message = "Vui lòng chọn phương thức thanh toán")
    private String paymentMethod = "COD"; // COD hoặc VIETQR_BIDV
}