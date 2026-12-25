package com.example.spendwise.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AccountUtilsTest {

    @Test
    public void hoTenKhacHoaThuongVaThuaDauCachVanKhop() {
        assertTrue(AccountUtils.cungHoTen("Nguyễn Văn A", "  nguyễn   văn a "));
    }

    @Test
    public void hoTenKhacDauThiKhongKhop() {
        assertFalse(AccountUtils.cungHoTen("Nguyễn Văn A", "Nguyen Van A"));
    }

    @Test
    public void hoTenTrongThiKhongKhop() {
        assertFalse(AccountUtils.cungHoTen("", ""));
    }

    @Test
    public void kiemTraMatKhauDatLai() {
        assertEquals("Mật khẩu tối thiểu 8 ký tự !", AccountUtils.kiemTraMatKhauDatLai("1234567", "1234567"));
        assertEquals("Mật khẩu nhập lại không khớp !", AccountUtils.kiemTraMatKhauDatLai("12345678", "12345679"));
        assertNull(AccountUtils.kiemTraMatKhauDatLai("12345678", "12345678"));
    }
}
