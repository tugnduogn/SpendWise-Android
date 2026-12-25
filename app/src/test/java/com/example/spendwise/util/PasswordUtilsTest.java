package com.example.spendwise.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class PasswordUtilsTest {

    @Test
    public void oNhapSaiTroDungO() {
        assertEquals(0, PasswordUtils.oNhapSai("", "matkhau123", "matkhau123"));
        assertEquals(1, PasswordUtils.oNhapSai("cu123456", "123", "123"));
        assertEquals(1, PasswordUtils.oNhapSai("cu123456", "cu123456", "cu123456"));
        assertEquals(2, PasswordUtils.oNhapSai("cu123456", "moi12345", "moi12346"));
    }

    @Test
    public void thieuMatKhauCu() {
        assertEquals("Bạn cần nhập mật khẩu cũ !",
                PasswordUtils.kiemTraMatKhauMoi("", "matkhau123", "matkhau123"));
    }

    @Test
    public void matKhauMoiQuaNgan() {
        assertEquals("Mật khẩu tối thiểu 8 ký tự !",
                PasswordUtils.kiemTraMatKhauMoi("cu123456", "1234567", "1234567"));
    }

    @Test
    public void matKhauMoiTrungMatKhauCu() {
        assertEquals("Mật khẩu mới phải khác mật khẩu cũ !",
                PasswordUtils.kiemTraMatKhauMoi("cu123456", "cu123456", "cu123456"));
    }

    @Test
    public void nhapLaiKhongKhop() {
        assertEquals("Mật khẩu nhập lại không khớp !",
                PasswordUtils.kiemTraMatKhauMoi("cu123456", "moi12345", "moi12346"));
    }

    @Test
    public void hopLeKeCaDauNhayVaDauCach() {
        assertNull(PasswordUtils.kiemTraMatKhauMoi("cu123456", "a' b 1234", "a' b 1234"));
    }
}
