package com.example.spendwise.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtils {

    //kiem tra du lieu doi mat khau, tra ve null neu hop le
    public static String kiemTraMatKhauMoi(String oldPassword, String newPassword, String confirm) {
        if (oldPassword.equals("")) {
            return "Bạn cần nhập mật khẩu cũ !";
        }
        if (newPassword.length() < 8) {
            return "Mật khẩu tối thiểu 8 ký tự !";
        }
        if (newPassword.equals(oldPassword)) {
            return "Mật khẩu mới phải khác mật khẩu cũ !";
        }
        if (!newPassword.equals(confirm)) {
            return "Mật khẩu nhập lại không khớp !";
        }
        return null;
    }

    //bam mat khau bang SHA-256, tra ve chuoi hex 64 ky tu
    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
