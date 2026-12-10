package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityGradeDetailBinding;

/** The grade identity is the student and subject pair supplied by the API. */
public final class GradeDetailActivity extends AuthenticatedActivity {
    public static final String EXTRA_STUDENT_ID = "grade_student_id";
    public static final String EXTRA_SUBJECT_ID = "grade_subject_id";
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivityGradeDetailBinding binding;
    private String studentId, subjectId;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        studentId = getIntent().getStringExtra(EXTRA_STUDENT_ID);
        subjectId = getIntent().getStringExtra(EXTRA_SUBJECT_ID);
        if (studentId == null || studentId.trim().isEmpty() || subjectId == null
                || subjectId.trim().isEmpty() || identity() == null
                || identity().role == AuthClaims.Role.USER) { finish(); return; }
        binding = ActivityGradeDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnEdit.setOnClickListener(view -> {
            Intent intent = new Intent(this, GradeFormActivity.class);
            intent.putExtra(EXTRA_STUDENT_ID, studentId);
            intent.putExtra(EXTRA_SUBJECT_ID, subjectId);
            startActivity(intent);
        });
        binding.btnDelete.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle("Xóa điểm thi?")
                .setMessage("Xóa điểm của " + studentId + " trong môn " + subjectId
                        + ". Thao tác này không thể hoàn tác.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> delete()).show());
    }

    @Override protected void onResume() {
        super.onResume();
        if (binding != null && identity() != null) load();
    }

    private void load() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.content.setVisibility(View.GONE);
        binding.errorPanel.setVisibility(View.GONE);
        binding.btnEdit.setEnabled(false);
        binding.btnDelete.setEnabled(false);
        repository.getGrade(studentId, subjectId, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess() || result.data == null) {
                if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error); return;
                }
                binding.tvError.setText(result.isSuccess() ? "Không tìm thấy điểm thi." : result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            ApiDtos.Grade grade = result.data;
            binding.tvStudent.setText("Sinh viên: " + grade.maSV);
            binding.tvSubject.setText("Môn học: " + grade.maMH);
            binding.tvFirst.setText("Điểm lần 1: " + score(grade.diemLan1));
            binding.tvSecond.setText("Điểm lần 2: " + score(grade.diemLan2));
            binding.content.setVisibility(View.VISIBLE);
            binding.btnEdit.setEnabled(true);
            binding.btnDelete.setEnabled(true);
        });
    }

    static String score(Double value) { return value == null ? "Chưa nhập" : String.valueOf(value); }

    private void delete() {
        binding.btnDelete.setEnabled(false);
        repository.deleteGrade(studentId, subjectId, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.btnDelete.setEnabled(true);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã xóa điểm thi", Toast.LENGTH_SHORT).show();
                finish();
            } else showApiError(result.error);
        });
    }
}
