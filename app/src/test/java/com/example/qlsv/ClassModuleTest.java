package com.example.qlsv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.qlsv.api.dto.ApiDtos;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;

public class ClassModuleTest {
    @Test
    public void validatesClassCodeAndIntakeYear() {
        assertEquals("Nhập mã lớp", ModuleListActivity.validateClassCode(""));
        assertEquals("Nhập mã lớp", ModuleListActivity.validateClassCode("   "));
        assertEquals("Mã lớp không được chứa ký tự /", ModuleListActivity.validateClassCode("CNTT/01"));
        assertNull(ModuleListActivity.validateClassCode("CNTT01"));

        assertEquals("Nhập năm gồm 4 chữ số", ModuleListActivity.validateIntakeYear("202"));
        assertEquals("Nhập năm gồm 4 chữ số", ModuleListActivity.validateIntakeYear("abcd"));
        assertEquals("Năm không hợp lệ", ModuleListActivity.validateIntakeYear("1899"));
        assertEquals("Năm không hợp lệ", ModuleListActivity.validateIntakeYear("2101"));
        assertNull(ModuleListActivity.validateIntakeYear("2026"));
    }

    @Test
    public void formatsClassLabelsAndTeacherChoices() {
        ApiDtos.SchoolClass assigned = new ApiDtos.SchoolClass();
        assigned.maLop = "CNTT01";
        assigned.namNhapHoc = 2024;
        assigned.maGV = "GV01";
        Map<String, String> names = Collections.singletonMap("GV01", "Nguyễn Văn A");
        assertEquals("CNTT01  ·  Khóa 2024  ·  GVCN: GV01 (Nguyễn Văn A)",
                ModuleListActivity.formatClassLabel(assigned, names));

        ApiDtos.SchoolClass unassigned = new ApiDtos.SchoolClass();
        unassigned.maLop = "CNTT02";
        unassigned.namNhapHoc = null;
        unassigned.maGV = "  ";
        assertEquals("CNTT02  ·  Chưa rõ khóa  ·  Chưa phân công GVCN",
                ModuleListActivity.formatClassLabel(unassigned, names));

        ApiDtos.Teacher current = new ApiDtos.Teacher();
        current.maGV = "GV01";
        current.hoTen = "Nguyễn Văn A";
        assertEquals("GV01 · Nguyễn Văn A (Hiện tại)",
                ModuleListActivity.formatTeacherChoice(current, "GV01"));
        assertEquals("GV01 · Nguyễn Văn A",
                ModuleListActivity.formatTeacherChoice(current, "GV02"));
    }
}
