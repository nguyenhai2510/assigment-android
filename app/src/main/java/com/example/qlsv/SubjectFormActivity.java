package com.example.qlsv;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivitySubjectFormBinding;

/** Create or edit a subject, retaining entered values when a request fails. */
public final class SubjectFormActivity extends AuthenticatedActivity {
    public static final String EXTRA_ID = "subject_id";
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivitySubjectFormBinding binding;
    private String id;
    private boolean loaded;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (identity() == null || identity().role == AuthClaims.Role.USER) { finish(); return; }
        id = getIntent().getStringExtra(EXTRA_ID);
        binding = ActivitySubjectFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setTitle(id == null ? "Thêm môn học" : "Sửa môn học");
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnSave.setOnClickListener(view -> save());
        binding.btnRetry.setOnClickListener(view -> load());
        loaded = id == null;
        if (id != null) {
            binding.inputCode.setEnabled(false);
            if (state == null || !state.getBoolean("subject_loaded")) load();
            else loaded = true;
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("subject_loaded", loaded);
    }

    static String validateCode(String value) {
        if (value.isEmpty()) return "Nhập mã môn học";
        if (value.contains("/")) return "Mã môn học không được chứa ký tự /";
        return null;
    }

    static String validateName(String value) {
        return value.isEmpty() ? "Nhập tên môn học" : null;
    }

    static String validateCredits(String value) {
        if (!value.matches("\\d+")) return "Nhập số tín chỉ hợp lệ";
        try {
            int credits = Integer.parseInt(value);
            return credits > 0 ? null : "Số tín chỉ phải lớn hơn 0";
        } catch (NumberFormatException ignored) {
            return "Nhập số tín chỉ hợp lệ";
        }
    }

    private static String text(android.widget.TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private void load() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);
        binding.btnRetry.setVisibility(View.GONE);
        binding.tvError.setVisibility(View.GONE);
        repository.getSubject(id, result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            if (!result.isSuccess() || result.data == null) {
                if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error); return;
                }
                binding.tvError.setText(result.isSuccess() ? "Không tìm thấy môn học." : result.error.message);
                binding.tvError.setVisibility(View.VISIBLE);
                binding.btnRetry.setVisibility(View.VISIBLE);
                return;
            }
            ApiDtos.Subject item = result.data;
            binding.inputCode.setText(item.maMH);
            binding.inputName.setText(item.tenMon);
            binding.inputCredits.setText(item.soTinchi == null ? "" : String.valueOf(item.soTinchi));
            loaded = true;
            binding.btnSave.setEnabled(true);
        });
    }

    private void save() {
        binding.tilCode.setError(null);
        binding.tilName.setError(null);
        binding.tilCredits.setError(null);
        binding.tvError.setVisibility(View.GONE);
        String code = text(binding.inputCode);
        String name = text(binding.inputName);
        String creditsText = text(binding.inputCredits);
        String codeError = validateCode(code);
        String nameError = validateName(name);
        String creditsError = validateCredits(creditsText);
        binding.tilCode.setError(codeError);
        binding.tilName.setError(nameError);
        binding.tilCredits.setError(creditsError);
        if (codeError != null || nameError != null || creditsError != null) return;
        binding.btnSave.setEnabled(false);
        ApiDtos.SubjectRequest body = new ApiDtos.SubjectRequest(code, name, Integer.parseInt(creditsText));
        ApiRepository.ResultCallback<Void> callback = result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.btnSave.setEnabled(true);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã lưu môn học", Toast.LENGTH_SHORT).show();
                finish();
            } else if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                showApiError(result.error);
            } else {
                binding.tvError.setText(result.error.message);
                binding.tvError.setVisibility(View.VISIBLE);
            }
        };
        if (id == null) repository.createSubject(body, callback);
        else repository.updateSubject(id, body, callback);
    }
}
