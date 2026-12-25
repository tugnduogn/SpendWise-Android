package com.example.spendwise.util;

import java.text.Normalizer;

//kiem tra du lieu cho chuc nang quen mat khau
public class AccountUtils {

    //so sanh ho ten: khong phan biet hoa thuong va dau cach thua
    public static boolean cungHoTen(String a, String b) {
        String name = chuanHoa(a);
        return !name.equals("") && name.equalsIgnoreCase(chuanHoa(b));
    }

    private static String chuanHoa(String name) {
        //gop dau tieng Viet go roi (to hop) ve cung mot dang
        return Normalizer.normalize(name, Normalizer.Form.NFC).trim().replaceAll("\\s+", " ");
    }

    //tra ve null neu hop le
    public static String kiemTraMatKhauDatLai(String password, String confirm) {
        if (password.length() < 8) {
            return "Mật khẩu tối thiểu 8 ký tự !";
        }
        if (!password.equals(confirm)) {
            return "Mật khẩu nhập lại không khớp !";
        }
        return null;
    }
}
