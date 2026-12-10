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
import com.example.qlsv.databinding.ActivityAssignmentDetailBinding;

/** Assignment detail and mutations use the server-generated id, not its three foreign keys. */
public final class AssignmentDetailActivity extends AuthenticatedActivity {
    public static final String EXTRA_ID = "assignment_id";
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivityAssignmentDetailBinding binding;
    private int id;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getIntExtra(EXTRA_ID, -1);
        if (id <= 0 || identity() == null || identity().role == AuthClaims.Role.USER) {
            finish(); return;
        }
        binding = ActivityAssignmentDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnEdit.setOnClickListener(view -> {
            Intent intent = new Intent(this, AssignmentFormActivity.class);
            intent.putExtra(EXTRA_ID, id);
            startActivity(intent);
        });
        binding.btnDelete.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle("Xóa phân công?")
                .setMessage("Xóa phân công giảng dạy #" + id + ". Thao tác này không thể hoàn tác.")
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
        repository.getTeachingAssignment(id, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess() || result.data == null) {
                if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error); return;
                }
                binding.tvError.setText(result.isSuccess() ? "Không tìm thấy phân công." : result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            ApiDtos.TeachingAssignment assignment = result.data;
            binding.tvTeacher.setText("Giáo viên: " + assignment.maGV);
            binding.tvSubject.setText("Môn học: " + assignment.maMH);
            binding.tvClass.setText("Lớp: " + assignment.lop);
            binding.content.setVisibility(View.VISIBLE);
            binding.btnEdit.setEnabled(true);
            binding.btnDelete.setEnabled(true);
        });
    }

    private void delete() {
        binding.btnDelete.setEnabled(false);
        repository.deleteTeachingAssignment(id, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.btnDelete.setEnabled(true);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã xóa phân công", Toast.LENGTH_SHORT).show();
                finish();
            } else showApiError(result.error);
        });
    }
}
