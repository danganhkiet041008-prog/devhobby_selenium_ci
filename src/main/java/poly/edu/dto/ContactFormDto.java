package poly.edu.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ContactFormDto {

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

    @NotBlank(message = "Vui lòng chọn chủ đề liên hệ")
    private String subject;

    @NotBlank(message = "Nội dung liên hệ không được để trống")
    @Size(max = 500, message = "Nội dung tối đa 500 ký tự")
    private String message;
}