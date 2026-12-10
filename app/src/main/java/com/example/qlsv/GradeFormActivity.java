package com.example.qlsv;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityGradeFormBinding;
import java.util.ArrayList;
import java.util.List;

/** Grade editor. The composite identity is immutable after creation. */
public final class GradeFormActivity extends AuthenticatedActivity {
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivityGradeFormBinding binding;
    private String studentId, subjectId;
    private String selectedStudentId, selectedSubjectId;
    private String selectedStudentLabel, selectedSubjectLabel;
    private boolean studentsLoaded, subjectsLoaded, gradeLoaded;
    private List<ApiDtos.Student> students = new ArrayList<>();
    private List<ApiDtos.Subject> subjects = new ArrayList<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (identity() == null || identity().role == AuthClaims.Role.USER) { finish(); return; }
        studentId = getIntent().getStringExtra(GradeDetailActivity.EXTRA_STUDENT_ID);
        subjectId = getIntent().getStringExtra(GradeDetailActivity.EXTRA_SUBJECT_ID);
        if ((studentId == null) != (subjectId == null)
                || (studentId != null && (studentId.trim().isEmpty() || subjectId.trim().isEmpty()))) {
            finish(); return;
        }
        binding = ActivityGradeFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        boolean editing = studentId != null;
        binding.toolbar.setTitle(editing ? "Sửa điểm thi" : "Thêm điểm thi");
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnSave.setOnClickListener(view -> save());
        binding.btnRetry.setOnClickListener(view -> {
            if (editing) loadGrade(); else loadDirectories();
        });
        if (editing) {
            binding.tilStudent.setEndIconMode(com.google.android.material.textfield.TextInputLayout.END_ICON_NONE);
            binding.tilSubject.setEndIconMode(com.google.android.material.textfield.TextInputLayout.END_ICON_NONE);
            binding.inputStudent.setText(studentId);
            binding.inputSubject.setText(subjectId);
            binding.inputStudent.setEnabled(false);
            binding.inputSubject.setEnabled(false);
            if (state == null || !state.getBoolean("grade_loaded")) loadGrade();
            else { gradeLoaded = true; binding.btnSave.setEnabled(true); }
        } else {
            if (state != null) {
                selectedStudentId = state.getString("selected_student");
                selectedSubjectId = state.getString("selected_subject");
            }
            loadDirectories();
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("grade_loaded", gradeLoaded);
        outState.putString("selected_student", selectedStudentId);
        outState.putString("selected_subject", selectedSubjectId);
    }

    static String validateScore(String raw) {
        if (raw.isEmpty()) return null;
        try {
            double value = Double.parseDouble(raw);
            if (Double.isFinite(value)) return null;
        } catch (NumberFormatException ignored) { }
        return "Nhập điểm dạng số hợp lệ";
    }

    private static String text(android.widget.TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private void loadGrade() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);
        binding.btnRetry.setVisibility(View.GONE);
        binding.tvError.setVisibility(View.GONE);
        repository.getGrade(studentId, subjectId, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess() || result.data == null) {
                if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error); return;
                }
                showLoadError(result.isSuccess() ? "Không tìm thấy điểm thi." : result.error.message);
                return;
            }
            ApiDtos.Grade grade = result.data;
            binding.inputFirst.setText(grade.diemLan1 == null ? "" : String.valueOf(grade.diemLan1));
            binding.inputSecond.setText(grade.diemLan2 == null ? "" : String.valueOf(grade.diemLan2));
            gradeLoaded = true;
            binding.btnSave.setEnabled(true);
        });
    }

    private void loadDirectories() {
        studentsLoaded = false;
        subjectsLoaded = false;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);
        binding.btnRetry.setVisibility(View.GONE);
        binding.tvError.setVisibility(View.GONE);
        repository.getStudents(result -> {
            if (isFinishing() || isDestroyed()) return;
            if (!result.isSuccess()) { directoryError(result.error); return; }
            students = result.data == null ? new ArrayList<>() : result.data;
            studentsLoaded = true;
            String[] labels = new String[students.size()];
            for (int i = 0; i < students.size(); i++) labels[i] = studentLabel(students.get(i));
            binding.inputStudent.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, labels));
            binding.inputStudent.setOnItemClickListener((parent, view, position, id) -> {
                String chosen = (String) parent.getItemAtPosition(position);
                for (ApiDtos.Student item : students) {
                    if (chosen.equals(studentLabel(item))) {
                        selectedStudentId = item.maSV;
                        selectedStudentLabel = chosen;
                        break;
                    }
                }
                binding.tilStudent.setError(null);
            });
            if (selectedStudentId != null) {
                for (int i = 0; i < students.size(); i++) {
                    if (selectedStudentId.equals(students.get(i).maSV)) {
                        selectedStudentLabel = labels[i];
                        binding.inputStudent.setText(labels[i], false);
                        break;
                    }
                }
            }
            updateDirectoryReady();
        });
        repository.getSubjects(result -> {
            if (isFinishing() || isDestroyed()) return;
            if (!result.isSuccess()) { directoryError(result.error); return; }
            subjects = result.data == null ? new ArrayList<>() : result.data;
            subjectsLoaded = true;
            String[] labels = new String[subjects.size()];
            for (int i = 0; i < subjects.size(); i++) labels[i] = subjectLabel(subjects.get(i));
            binding.inputSubject.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, labels));
            binding.inputSubject.setOnItemClickListener((parent, view, position, id) -> {
                String chosen = (String) parent.getItemAtPosition(position);
                for (ApiDtos.Subject item : subjects) {
                    if (chosen.equals(subjectLabel(item))) {
                        selectedSubjectId = item.maMH;
                        selectedSubjectLabel = chosen;
                        break;
                    }
                }
                binding.tilSubject.setError(null);
            });
            if (selectedSubjectId != null) {
                for (int i = 0; i < subjects.size(); i++) {
                    if (selectedSubjectId.equals(subjects.get(i).maMH)) {
                        selectedSubjectLabel = labels[i];
                        binding.inputSubject.setText(labels[i], false);
                        break;
                    }
                }
            }
            updateDirectoryReady();
        });
    }

    private void directoryError(ApiError error) {
        if (error.kind == ApiError.Kind.UNAUTHORIZED) showApiError(error);
        else showLoadError(error.message);
    }

    private void showLoadError(String message) {
        binding.progressBar.setVisibility(View.GONE);
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
        binding.btnRetry.setVisibility(View.VISIBLE);
    }

    private void updateDirectoryReady() {
        if (!studentsLoaded || !subjectsLoaded) return;
        binding.progressBar.setVisibility(View.GONE);
        if (students.isEmpty() || subjects.isEmpty()) {
            showLoadError("Cần có sinh viên và môn học trước khi thêm điểm thi.");
        } else binding.btnSave.setEnabled(true);
    }

    static String studentLabel(ApiDtos.Student item) {
        return item.maSV + " · " + (item.hoTen == null ? "" : item.hoTen);
    }

    static String subjectLabel(ApiDtos.Subject item) {
        return item.maMH + " · " + (item.tenMon == null ? "" : item.tenMon);
    }

    private void save() {
        binding.tilStudent.setError(null);
        binding.tilSubject.setError(null);
        binding.tilFirst.setError(null);
        binding.tilSecond.setError(null);
        binding.tvError.setVisibility(View.GONE);
        boolean editing = studentId != null;
        if (!editing) {
            if (selectedStudentId == null || !text(binding.inputStudent).equals(selectedStudentLabel))
                binding.tilStudent.setError("Chọn sinh viên từ danh sách");
            if (selectedSubjectId == null || !text(binding.inputSubject).equals(selectedSubjectLabel))
                binding.tilSubject.setError("Chọn môn học từ danh sách");
        }
        String first = text(binding.inputFirst), second = text(binding.inputSecond);
        binding.tilFirst.setError(validateScore(first));
        binding.tilSecond.setError(validateScore(second));
        if (binding.tilStudent.getError() != null || binding.tilSubject.getError() != null
                || binding.tilFirst.getError() != null || binding.tilSecond.getError() != null) return;
        String student = editing ? studentId : selectedStudentId;
        String subject = editing ? subjectId : selectedSubjectId;
        ApiDtos.GradeRequest body = new ApiDtos.GradeRequest(student, subject,
                first.isEmpty() ? null : Double.valueOf(first),
                second.isEmpty() ? null : Double.valueOf(second));
        binding.btnSave.setEnabled(false);
        ApiRepository.ResultCallback<Void> callback = result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.btnSave.setEnabled(true);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã lưu điểm thi", Toast.LENGTH_SHORT).show();
                finish();
            } else if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                showApiError(result.error);
            } else {
                binding.tvError.setText(result.error.message);
                binding.tvError.setVisibility(View.VISIBLE);
            }
        };
        if (editing) repository.updateGrade(student, subject, body, callback);
        else repository.createGrade(body, callback);
    }
}
