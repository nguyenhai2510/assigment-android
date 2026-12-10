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
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityStudentDetailBinding;

public final class StudentDetailActivity extends AuthenticatedActivity {
    public static final String EXTRA_STUDENT_ID = "student_id";

    private ActivityStudentDetailBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();
    private String maSV;
    private final ActivityResultLauncher<String> chooseAvatar = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                try {
                    binding.btnAvatar.setEnabled(false);
                    repository.uploadStudentAvatar(maSV, AvatarSupport.part(this, uri), result -> {
                        if (isFinishing() || isDestroyed()) return;
                        binding.btnAvatar.setEnabled(true);
                        if (result.isSuccess()) { Toast.makeText(this, "Đã cập nhật ảnh", Toast.LENGTH_SHORT).show(); load(); }
                        else showApiError(result.error);
                    });
                } catch (Exception e) {
                    binding.btnAvatar.setEnabled(true);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        maSV = getIntent().getStringExtra(EXTRA_STUDENT_ID);
        if (maSV == null || maSV.isEmpty()) {
            finish();
            return;
        }
        binding = ActivityStudentDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        boolean manager = identity() != null
                && identity().role != com.example.qlsv.api.AuthClaims.Role.USER;
        binding.btnEdit.setText("Sửa hồ sơ");
        binding.btnEdit.setOnClickListener(view -> startActivity(createEditIntent(this, maSV)));
        binding.btnDelete.setVisibility(manager ? View.VISIBLE : View.GONE);
        binding.btnDelete.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle("Xóa sinh viên?")
                .setMessage("Xóa hồ sơ " + maSV + ". Thao tác này không thể hoàn tác.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    binding.btnDelete.setEnabled(false);
                    repository.deleteStudent(maSV, result -> {
                        if (isFinishing() || isDestroyed()) return;
                        binding.btnDelete.setEnabled(true);
                        if (result.isSuccess()) {
                            Toast.makeText(this, "Đã xóa sinh viên", Toast.LENGTH_SHORT).show();
                            finish();
                        } else showApiError(result.error);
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
        binding.btnEdit.setEnabled(false);
        binding.btnAvatar.setEnabled(false);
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
            if (result.data == null) {
                binding.tvError.setText("Không tìm thấy sinh viên.");
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            showStudent(result.data);
        });
    }

    private void showStudent(ApiDtos.Student student) {
        binding.tvName.setText(value(student.hoTen));
        binding.tvId.setText(value(student.maSV));
        binding.tvClass.setText(value(student.lop));
        binding.tvFullName.setText(value(student.hoTen));
        binding.tvClassValue.setText(value(student.lop));
        String birth = student.ngaySinh;
        binding.tvBirth.setText(birth == null || birth.isEmpty() ? "Chưa cập nhật"
                : birth.length() >= 10 ? birth.substring(0, 10) : birth);
        binding.tvPhone.setText(value(student.dienThoai));
        binding.tvEmail.setText(value(student.email));
        AvatarSupport.show(binding.avatar, student.anhURI);
        binding.content.setVisibility(View.VISIBLE);
        binding.btnEdit.setEnabled(true);
        binding.btnAvatar.setEnabled(true);
    }

    static Intent createEditIntent(android.content.Context context, String maSV) {
        Intent intent = new Intent(context, RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.STUDENT);
        intent.putExtra(RecordFormActivity.EXTRA_ID, maSV);
        return intent;
    }

    private String value(String value) {
        return value == null || value.trim().isEmpty() ? "Chưa cập nhật" : value;
    }
}
