package com.example.qlsv;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.databinding.ActivityChangePasswordBinding;

public final class ChangePasswordActivity extends AuthenticatedActivity {
    private ActivityChangePasswordBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnSave.setOnClickListener(view -> changePassword());
        TextWatcher clearErrors = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilOldPassword.setError(null);
                binding.tilNewPassword.setError(null);
                binding.tilConfirmPassword.setError(null);
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        binding.etOldPassword.addTextChangedListener(clearErrors);
        binding.etNewPassword.addTextChangedListener(clearErrors);
        binding.etConfirmPassword.addTextChangedListener(clearErrors);
    }

    private void changePassword() {
        String oldPassword = text(binding.etOldPassword.getText());
        String newPassword = text(binding.etNewPassword.getText());
        String confirm = text(binding.etConfirmPassword.getText());
        binding.tilOldPassword.setError(null);
        binding.tilNewPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
        if (oldPassword.isEmpty()) {
            binding.tilOldPassword.setError("Nhập mật khẩu hiện tại");
            return;
        }
        if (newPassword.isEmpty()) {
            binding.tilNewPassword.setError("Nhập mật khẩu mới");
            return;
        }
        if (!newPassword.equals(confirm)) {
            binding.tilConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            return;
        }
        setLoading(true);
        repository.changePassword(oldPassword, newPassword, result -> {
            if (isFinishing() || isDestroyed()) return;
            setLoading(false);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                showApiError(result.error);
            }
        });
    }

    private String text(CharSequence value) {
        return value == null ? "" : value.toString();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!loading);
    }
}
