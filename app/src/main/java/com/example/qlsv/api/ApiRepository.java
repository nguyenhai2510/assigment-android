package com.example.qlsv.api;

import androidx.annotation.NonNull;
import com.example.qlsv.api.dto.ApiDtos;
import java.util.List;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Async entry point for the verified API operations. UI receives mapped results. */
public final class ApiRepository {
    public interface ResultCallback<T> {
        void onResult(ApiResult<T> result);
    }

    private final QlsvApi api;
    private final SessionManager session;

    public ApiRepository(QlsvApi api, SessionManager session) {
        this.api = api;
        this.session = session;
    }

    public static ApiRepository createDefault() {
        return new ApiRepository(ApiClient.getQlsvApi(), ApiClient.getSession());
    }

    public void login(String userName, String password,
                      ResultCallback<ApiDtos.LoginResponse> callback) {
        session.clear();
        api.login(new ApiDtos.LoginRequest(userName, password))
                .enqueue(new Callback<ApiDtos.LoginResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiDtos.LoginResponse> call,
                                           @NonNull Response<ApiDtos.LoginResponse> response) {
                        if (!response.isSuccessful()) {
                            callback.onResult(ApiResult.failure(
                                    ApiError.fromHttp(response.code(), response.errorBody())));
                            return;
                        }
                        ApiDtos.LoginResponse body = response.body();
                        if (body == null || body.token == null || body.token.trim().isEmpty()) {
                            callback.onResult(ApiResult.failure(ApiError.invalidResponse()));
                            return;
                        }
                        AuthClaims claims = AuthClaims.fromJwt(body.token);
                        if (claims == null) {
                            callback.onResult(ApiResult.failure(ApiError.invalidResponse()));
                            return;
                        }
                        session.setToken(body.token);
                        session.setClaims(claims);
                        callback.onResult(ApiResult.success(body));
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiDtos.LoginResponse> call,
                                          @NonNull Throwable failure) {
                        callback.onResult(ApiResult.failure(ApiError.fromFailure(failure)));
                    }
                });
    }

    public void getTeachers(ResultCallback<List<ApiDtos.Teacher>> callback) {
        enqueue(api.getTeachers(), callback);
    }

    public void getTeacher(String id, ResultCallback<ApiDtos.Teacher> callback) { enqueue(api.getTeacher(id), callback); }
    public void createTeacher(ApiDtos.TeacherRequest body, ResultCallback<Void> callback) { enqueue(api.createTeacher(body), callback); }
    public void updateTeacher(String id, ApiDtos.TeacherRequest body, ResultCallback<Void> callback) { enqueue(api.updateTeacher(id, body), callback); }
    public void deleteTeacher(String id, ResultCallback<Void> callback) { enqueue(api.deleteTeacher(id), callback); }
    public void uploadTeacherAvatar(String id, MultipartBody.Part file, ResultCallback<Void> callback) { enqueue(api.uploadTeacherAvatar(id, file), callback); }

    public void getClasses(ResultCallback<List<ApiDtos.SchoolClass>> callback) {
        enqueue(api.getClasses(), callback);
    }
    public void createClass(ApiDtos.ClassCreate body, ResultCallback<Void> callback) { enqueue(api.createClass(body), callback); }
    public void deleteClass(String id, ResultCallback<Void> callback) { enqueue(api.deleteClass(id), callback); }
    public void assignHomeroom(String id, ApiDtos.HomeroomAssignment body, ResultCallback<Void> callback) { enqueue(api.assignHomeroom(id, body), callback); }

    public void getStudents(ResultCallback<List<ApiDtos.Student>> callback) {
        enqueue(api.getStudents(), callback);
    }

    public void getStudent(String maSV, ResultCallback<ApiDtos.Student> callback) {
        enqueue(api.getStudent(maSV), callback);
    }
    public void createStudent(ApiDtos.StudentRequest body, ResultCallback<Void> callback) { enqueue(api.createStudent(body), callback); }
    public void updateStudentFull(String id, ApiDtos.StudentRequest body, ResultCallback<Void> callback) { enqueue(api.updateStudentFull(id, body), callback); }
    public void deleteStudent(String id, ResultCallback<Void> callback) { enqueue(api.deleteStudent(id), callback); }
    public void uploadStudentAvatar(String id, MultipartBody.Part file, ResultCallback<Void> callback) { enqueue(api.uploadStudentAvatar(id, file), callback); }

    public void updateStudent(String maSV, ApiDtos.StudentUpdate request,
                              ResultCallback<Void> callback) {
        enqueue(api.updateStudent(maSV, request), callback);
    }

    public void changePassword(String oldPassword, String newPassword,
                               ResultCallback<Void> callback) {
        enqueue(api.changePassword(new ApiDtos.ChangePasswordRequest(
                oldPassword, newPassword, newPassword)), callback);
    }

    public void getAccounts(ResultCallback<List<ApiDtos.Account>> callback) {
        enqueue(api.getAccounts(), callback);
    }
    public void createAccount(ApiDtos.AccountCreateRequest body, ResultCallback<Void> callback) {
        enqueue(api.createAccount(body), callback);
    }
    public void revokeAccount(String teacherId, ResultCallback<Void> callback) {
        enqueue(api.revokeAccount(teacherId), callback);
    }

    public void getSubjects(ResultCallback<List<ApiDtos.Subject>> callback) {
        enqueue(api.getSubjects(), callback);
    }
    public void getSubject(String id, ResultCallback<ApiDtos.Subject> callback) { enqueue(api.getSubject(id), callback); }
    public void createSubject(ApiDtos.SubjectRequest body, ResultCallback<Void> callback) { enqueue(api.createSubject(body), callback); }
    public void updateSubject(String id, ApiDtos.SubjectRequest body, ResultCallback<Void> callback) { enqueue(api.updateSubject(id, body), callback); }
    public void deleteSubject(String id, ResultCallback<Void> callback) { enqueue(api.deleteSubject(id), callback); }

    public void getGrades(ResultCallback<List<ApiDtos.Grade>> callback) {
        enqueue(api.getGrades(), callback);
    }
    public void getGrade(String studentId, String subjectId, ResultCallback<ApiDtos.Grade> callback) {
        enqueue(api.getGrade(studentId, subjectId), callback);
    }
    public void createGrade(ApiDtos.GradeRequest body, ResultCallback<Void> callback) {
        enqueue(api.createGrade(body), callback);
    }
    public void updateGrade(String studentId, String subjectId, ApiDtos.GradeRequest body,
                            ResultCallback<Void> callback) {
        enqueue(api.updateGrade(studentId, subjectId, body), callback);
    }
    public void deleteGrade(String studentId, String subjectId, ResultCallback<Void> callback) {
        enqueue(api.deleteGrade(studentId, subjectId), callback);
    }

    public void getTeachingAssignments(
            ResultCallback<List<ApiDtos.TeachingAssignment>> callback) {
        enqueue(api.getTeachingAssignments(), callback);
    }
    public void getTeachingAssignment(int id, ResultCallback<ApiDtos.TeachingAssignment> callback) {
        enqueue(api.getTeachingAssignment(id), callback);
    }
    public void createTeachingAssignment(ApiDtos.TeachingAssignmentRequest body, ResultCallback<Void> callback) {
        enqueue(api.createTeachingAssignment(body), callback);
    }
    public void updateTeachingAssignment(int id, ApiDtos.TeachingAssignmentRequest body, ResultCallback<Void> callback) {
        enqueue(api.updateTeachingAssignment(id, body), callback);
    }
    public void deleteTeachingAssignment(int id, ResultCallback<Void> callback) {
        enqueue(api.deleteTeachingAssignment(id), callback);
    }

    public void logout() {
        session.clear();
    }

    private static <T> void enqueue(Call<T> call, ResultCallback<T> callback) {
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (response.isSuccessful()) {
                    callback.onResult(ApiResult.success(response.body()));
                } else {
                    callback.onResult(ApiResult.failure(
                            ApiError.fromHttp(response.code(), response.errorBody())));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable failure) {
                callback.onResult(ApiResult.failure(ApiError.fromFailure(failure)));
            }
        });
    }
}
