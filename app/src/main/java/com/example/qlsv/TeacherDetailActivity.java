package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityTeacherDetailBinding;

public final class TeacherDetailActivity extends AuthenticatedActivity {
    public static final String EXTRA_ID = "teacher_id";
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivityTeacherDetailBinding binding;
    private String id;
    private final ActivityResultLauncher<String> chooseAvatar = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                try {
                    binding.btnAvatar.setEnabled(false);
                    repository.uploadTeacherAvatar(id, AvatarSupport.part(this, uri), result -> {
                        if (isFinishing() || isDestroyed()) return;
                        binding.btnAvatar.setEnabled(true);
                        if (result.isSuccess()) {
                            Toast.makeText(this, "Đã cập nhật ảnh", Toast.LENGTH_SHORT).show();
                            load();
                        } else {
                            showApiError(result.error);
                        }
                    });
                } catch (Exception e) {
                    binding.btnAvatar.setEnabled(true);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null || id.trim().isEmpty() || identity() == null
                || identity().role == AuthClaims.Role.USER) {
            finish();
            return;
        }
        binding = ActivityTeacherDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnEdit.setOnClickListener(view -> {
            Intent intent = new Intent(this, RecordFormActivity.class);
            intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
            intent.putExtra(RecordFormActivity.EXTRA_ID, id);
            startActivity(intent);
        });
        binding.btnDelete.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle("Xóa giáo viên?")
                .setMessage("Xóa hồ sơ " + id + ". Thao tác này không thể hoàn tác.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    binding.btnDelete.setEnabled(false);
                    repository.deleteTeacher(id, result -> {
                        if (isFinishing() || isDestroyed()) return;
                        binding.btnDelete.setEnabled(true);
                        if (result.isSuccess()) {
                            Toast.makeText(this, "Đã xóa giáo viên", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            showApiError(result.error);
                        }
                    });
                }).show());
        binding.btnAvatar.setOnClickListener(view -> chooseAvatar.launch("image/*"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding != null && identity() != null) load();
    }

    private void load() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.content.setVisibility(View.GONE);
        binding.errorPanel.setVisibility(View.GONE);
        binding.btnEdit.setEnabled(false);
        binding.btnAvatar.setEnabled(false);
        repository.getTeacher(id, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess() || result.data == null) {
                if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error);
                    return;
                }
                binding.tvError.setText(result.isSuccess()
                        ? "Không tìm thấy giáo viên." : result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            ApiDtos.Teacher item = result.data;
            binding.tvName.setText(value(item.hoTen));
            binding.tvCode.setText(value(item.maGV));
            binding.tvRank.setText("Học hàm: " + value(item.hocHam));
            binding.tvDegree.setText("Học vị: " + value(item.hocVi));
            binding.tvPhone.setText("Điện thoại: " + value(item.dienThoai));
            binding.tvEmail.setText("Email: " + value(item.email));
            AvatarSupport.show(binding.avatar, item.anhURI);
            binding.content.setVisibility(View.VISIBLE);
            binding.btnEdit.setEnabled(true);
            binding.btnAvatar.setEnabled(true);
        });
    }

    private String value(String value) {
        return value == null || value.trim().isEmpty() ? "Chưa cập nhật" : value;
    }
}
