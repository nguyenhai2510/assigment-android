package com.example.qlsv.api.dto;

/** JSON transport shapes. Nullable fields use reference types. */
public final class ApiDtos {
    private ApiDtos() {
    }

    public static final class LoginRequest {
        public String userName;
        public String passWord;

        public LoginRequest(String userName, String passWord) {
            this.userName = userName;
            this.passWord = passWord;
        }
    }

    public static final class LoginResponse {
        public String message;
        public String token;
    }

    public static final class ChangePasswordRequest {
        public String oldPassword;
        public String newPassword;
        public String confirmPassword;

        public ChangePasswordRequest(String oldPassword, String newPassword,
                                     String confirmPassword) {
            this.oldPassword = oldPassword;
            this.newPassword = newPassword;
            this.confirmPassword = confirmPassword;
        }
    }

    public static final class Account {
        public String maGV;
        public String userName;
        public String vaiTro;
    }

    public static final class AccountCreateRequest {
        public String maGV;
        public String userName;
        public String passWord;
        public String vaiTro;

        public AccountCreateRequest(String maGV, String userName, String passWord, String vaiTro) {
            this.maGV = maGV;
            this.userName = userName;
            this.passWord = passWord;
            this.vaiTro = vaiTro;
        }
    }

    public static final class Teacher {
        public String maGV;
        public String hoTen;
        public String hocHam;
        public String hocVi;
        public String email;
        public String dienThoai;
        public String anhURI;
        public String ngayTao;
    }

    public static final class TeacherRequest {
        public String maGV, hoTen, hocHam, hocVi, email, dienThoai;
        public TeacherRequest(String maGV, String hoTen, String hocHam, String hocVi, String email, String dienThoai) {
            this.maGV = maGV; this.hoTen = hoTen; this.hocHam = hocHam; this.hocVi = hocVi;
            this.email = email; this.dienThoai = dienThoai;
        }
    }

    public static final class SchoolClass {
        public String maLop;
        public Integer namNhapHoc;
        public String maGV;
        public String ngayTao;
    }

    public static final class ClassCreate {
        public String lop;
        public int namNhapHoc;
        public ClassCreate(String lop, int namNhapHoc) { this.lop = lop; this.namNhapHoc = namNhapHoc; }
    }

    public static final class HomeroomAssignment {
        public String maGV;
        public HomeroomAssignment(String maGV) { this.maGV = maGV; }
    }

    public static final class Student {
        public String maSV;
        public String hoTen;
        public String ngaySinh;
        public String lop;
        public String dienThoai;
        public String email;
        public String anhURI;
        public String ngayTao;
    }

    public static final class StudentRequest {
        public String maSV, hoTen, ngaySinh, lop, dienThoai, email, anhURI;
        public StudentRequest(String maSV, String hoTen, String ngaySinh, String lop,
                              String dienThoai, String email, String anhURI) {
            this.maSV = maSV; this.hoTen = hoTen; this.ngaySinh = ngaySinh; this.lop = lop;
            this.dienThoai = dienThoai; this.email = email; this.anhURI = anhURI;
        }
    }

    /** PUT body preserves identity and academic fields while changing contact details. */
    public static final class StudentUpdate {
        public String maSV;
        public String hoTen;
        public String ngaySinh;
        public String lop;
        public String dienThoai;
        public String email;
        public String anhURI;

        public StudentUpdate(Student source, String dienThoai, String email) {
            this.maSV = source.maSV;
            this.hoTen = source.hoTen;
            this.ngaySinh = source.ngaySinh;
            this.lop = source.lop;
            this.dienThoai = dienThoai;
            this.email = email;
            this.anhURI = source.anhURI;
        }
    }

    public static final class Subject {
        public String maMH;
        public String tenMon;
        public Integer soTinchi;
        public String ngayTao;
    }

    public static final class SubjectRequest {
        public String maMH;
        public String tenMon;
        public int soTinchi;

        public SubjectRequest(String maMH, String tenMon, int soTinchi) {
            this.maMH = maMH;
            this.tenMon = tenMon;
            this.soTinchi = soTinchi;
        }
    }

    public static final class Grade {
        public String maSV;
        public String maMH;
        public Double diemLan1;
        public Double diemLan2;
        public String ngayCapNhat;
    }

    public static final class GradeRequest {
        public String maSV;
        public String maMH;
        public Double diemLan1;
        public Double diemLan2;

        public GradeRequest(String maSV, String maMH, Double diemLan1, Double diemLan2) {
            this.maSV = maSV;
            this.maMH = maMH;
            this.diemLan1 = diemLan1;
            this.diemLan2 = diemLan2;
        }
    }

    public static final class TeachingAssignment {
        public Integer id;
        public String maGV;
        public String maMH;
        public String lop;
        public String ngayPhanCong;
    }

    public static final class TeachingAssignmentRequest {
        public String maGV;
        public String maMH;
        public String lop;

        public TeachingAssignmentRequest(String maGV, String maMH, String lop) {
            this.maGV = maGV;
            this.maMH = maMH;
            this.lop = lop;
        }
    }
}
