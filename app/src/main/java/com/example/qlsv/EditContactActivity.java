package com.example.qlsv;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityEditContactBinding;

public final class EditContactActivity extends AuthenticatedActivity {
    private ActivityEditContactBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();
    private ApiDtos.Student student;
    private String maSV;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        maSV = getIntent().getStringExtra(StudentDetailActivity.EXTRA_STUDENT_ID);
        if (maSV == null || maSV.isEmpty()) {
            finish();
            return;
        }
        binding = ActivityEditContactBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnCancel.setOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnSave.setOnClickListener(view -> save());
        TextWatcher clearErrors = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilPhone.setError(null);
                binding.tilEmail.setError(null);
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        binding.etPhone.addTextChangedListener(clearErrors);
        binding.etEmail.addTextChangedListener(clearErrors);
        load();
    }

    private void load() {
        student = null;
        binding.btnSave.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.form.setVisibility(View.GONE);
        binding.errorPanel.setVisibility(View.GONE);
        repository.getStudent(maSV, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess()) {
                if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error);
                    return;
                }
                binding.tvError.setText(result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            student = result.data;
            if (student == null) {
                binding.tvError.setText("Không tìm thấy sinh viên.");
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            binding.tvStudentName.setText(student.hoTen);
            binding.tvStudentInfo.setText(student.maSV + "  ·  " + student.lop);
            binding.etPhone.setText(student.dienThoai);
            binding.etEmail.setText(student.email);
            binding.btnSave.setEnabled(true);
            binding.form.setVisibility(View.VISIBLE);
        });
    }

    private void save() {
        if (student == null) return;
        String phone = binding.etPhone.getText() == null ? ""
                : binding.etPhone.getText().toString().trim();
        String email = binding.etEmail.getText() == null ? ""
                : binding.etEmail.getText().toString().trim();
        binding.tilPhone.setError(null);
        binding.tilEmail.setError(null);
        if (!phone.matches("[+0-9() .-]{8,20}")) {
            binding.tilPhone.setError("Nhập số điện thoại hợp lệ");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Nhập email hợp lệ");
            return;
        }
        setSaving(true);
        repository.updateStudent(maSV, new ApiDtos.StudentUpdate(student, phone, email), result -> {
            if (isFinishing() || isDestroyed()) return;
            setSaving(false);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã cập nhật thông tin liên hệ", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                showApiError(result.error);
            }
        });
    }

    private void setSaving(boolean saving) {
        binding.progressBar.setVisibility(saving ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!saving);
        binding.btnCancel.setEnabled(!saving);
    }
}
