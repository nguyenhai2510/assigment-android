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
import com.example.qlsv.databinding.ActivitySubjectDetailBinding;

/** Shows one subject from the server; edit and delete operate on its immutable maMH. */
public final class SubjectDetailActivity extends AuthenticatedActivity {
    public static final String EXTRA_ID = "subject_id";
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivitySubjectDetailBinding binding;
    private String id;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null || id.trim().isEmpty() || identity() == null
                || identity().role == AuthClaims.Role.USER) { finish(); return; }
        binding = ActivitySubjectDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnEdit.setOnClickListener(view -> {
            Intent intent = new Intent(this, SubjectFormActivity.class);
            intent.putExtra(SubjectFormActivity.EXTRA_ID, id);
            startActivity(intent);
        });
        binding.btnDelete.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle("Xóa môn học " + id + "?")
                .setMessage("Thao tác này không thể hoàn tác. Server có thể từ chối nếu môn học đã được sử dụng.")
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
        repository.getSubject(id, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess() || result.data == null) {
                if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error); return;
                }
                binding.tvError.setText(result.isSuccess() ? "Không tìm thấy môn học." : result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            ApiDtos.Subject subject = result.data;
            binding.tvName.setText(subject.tenMon == null ? "Chưa có tên" : subject.tenMon);
            binding.tvCode.setText("Mã môn học: " + subject.maMH);
            binding.tvCredits.setText("Số tín chỉ: " + (subject.soTinchi == null ? "Chưa cập nhật" : subject.soTinchi));
            binding.content.setVisibility(View.VISIBLE);
            binding.btnEdit.setEnabled(true);
            binding.btnDelete.setEnabled(true);
        });
    }

    private void delete() {
        binding.btnDelete.setEnabled(false);
        repository.deleteSubject(id, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.btnDelete.setEnabled(true);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã xóa môn học", Toast.LENGTH_SHORT).show();
                finish();
            } else showApiError(result.error);
        });
    }
}
