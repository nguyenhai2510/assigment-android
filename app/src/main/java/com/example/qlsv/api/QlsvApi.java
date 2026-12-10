package com.example.qlsv.api;

import com.example.qlsv.api.dto.ApiDtos;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Multipart;
import retrofit2.http.Part;
import okhttp3.MultipartBody;

/** Typed endpoints whose response shapes were checked with the Manager account. */
public interface QlsvApi {
    @POST("api/TaiKhoan/login")
    Call<ApiDtos.LoginResponse> login(@Body ApiDtos.LoginRequest request);

    @POST("api/TaiKhoan/doi-mat-khau")
    Call<Void> changePassword(@Body ApiDtos.ChangePasswordRequest request);

    @GET("api/TaiKhoan/danh-sach")
    Call<List<ApiDtos.Account>> getAccounts();
    @POST("api/TaiKhoan/cap-tai-khoan")
    Call<Void> createAccount(@Body ApiDtos.AccountCreateRequest body);
    @DELETE("api/TaiKhoan/{maGV}/thu-hoi")
    Call<Void> revokeAccount(@Path("maGV") String teacherId);

    @GET("api/GiaoVien")
    Call<List<ApiDtos.Teacher>> getTeachers();

    @GET("api/GiaoVien/{maGV}") Call<ApiDtos.Teacher> getTeacher(@Path("maGV") String id);
    @POST("api/GiaoVien") Call<Void> createTeacher(@Body ApiDtos.TeacherRequest body);
    @PUT("api/GiaoVien/{maGV}") Call<Void> updateTeacher(@Path("maGV") String id, @Body ApiDtos.TeacherRequest body);
    @DELETE("api/GiaoVien/{maGV}") Call<Void> deleteTeacher(@Path("maGV") String id);
    @Multipart @POST("api/GiaoVien/{maGV}/upload-avatar")
    Call<Void> uploadTeacherAvatar(@Path("maGV") String id, @Part MultipartBody.Part file);

    @GET("api/Lop")
    Call<List<ApiDtos.SchoolClass>> getClasses();
    @POST("api/Lop") Call<Void> createClass(@Body ApiDtos.ClassCreate body);
    @DELETE("api/Lop/{lop}") Call<Void> deleteClass(@Path("lop") String id);
    @PUT("api/Lop/{lop}/phan-cong-gvcn") Call<Void> assignHomeroom(@Path("lop") String id, @Body ApiDtos.HomeroomAssignment body);

    @GET("api/SinhVien")
    Call<List<ApiDtos.Student>> getStudents();

    @GET("api/SinhVien/{maSV}")
    Call<ApiDtos.Student> getStudent(@Path("maSV") String maSV);
    @POST("api/SinhVien") Call<Void> createStudent(@Body ApiDtos.StudentRequest body);
    @DELETE("api/SinhVien/{maSV}") Call<Void> deleteStudent(@Path("maSV") String id);
    @Multipart @POST("api/SinhVien/{maSV}/upload-avatar")
    Call<Void> uploadStudentAvatar(@Path("maSV") String id, @Part MultipartBody.Part file);

    @PUT("api/SinhVien/{maSV}")
    Call<Void> updateStudent(@Path("maSV") String maSV, @Body ApiDtos.StudentUpdate request);
    @PUT("api/SinhVien/{maSV}") Call<Void> updateStudentFull(@Path("maSV") String id, @Body ApiDtos.StudentRequest body);

    @GET("api/MonHoc")
    Call<List<ApiDtos.Subject>> getSubjects();
    @GET("api/MonHoc/{maMH}") Call<ApiDtos.Subject> getSubject(@Path("maMH") String id);
    @POST("api/MonHoc") Call<Void> createSubject(@Body ApiDtos.SubjectRequest body);
    @PUT("api/MonHoc/{maMH}") Call<Void> updateSubject(@Path("maMH") String id, @Body ApiDtos.SubjectRequest body);
    @DELETE("api/MonHoc/{maMH}") Call<Void> deleteSubject(@Path("maMH") String id);

    @GET("api/DiemThi")
    Call<List<ApiDtos.Grade>> getGrades();
    @GET("api/DiemThi/{maSV}/{maMH}")
    Call<ApiDtos.Grade> getGrade(@Path("maSV") String studentId, @Path("maMH") String subjectId);
    @POST("api/DiemThi") Call<Void> createGrade(@Body ApiDtos.GradeRequest body);
    @PUT("api/DiemThi/{maSV}/{maMH}")
    Call<Void> updateGrade(@Path("maSV") String studentId, @Path("maMH") String subjectId,
                           @Body ApiDtos.GradeRequest body);
    @DELETE("api/DiemThi/{maSV}/{maMH}")
    Call<Void> deleteGrade(@Path("maSV") String studentId, @Path("maMH") String subjectId);

    @GET("api/PhanCongGD")
    Call<List<ApiDtos.TeachingAssignment>> getTeachingAssignments();
    @GET("api/PhanCongGD/{id}") Call<ApiDtos.TeachingAssignment> getTeachingAssignment(@Path("id") int id);
    @POST("api/PhanCongGD") Call<Void> createTeachingAssignment(@Body ApiDtos.TeachingAssignmentRequest body);
    @PUT("api/PhanCongGD/{id}")
    Call<Void> updateTeachingAssignment(@Path("id") int id, @Body ApiDtos.TeachingAssignmentRequest body);
    @DELETE("api/PhanCongGD/{id}") Call<Void> deleteTeachingAssignment(@Path("id") int id);
}
