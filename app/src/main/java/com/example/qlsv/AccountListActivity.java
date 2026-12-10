package com.example.qlsv;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityModuleListBinding;
import com.example.qlsv.databinding.DialogAccountCreateBinding;
import java.util.ArrayList;
import java.util.List;

/** Admin-only account listing, grant and revoke. The server is the final permission authority. */
public final class AccountListActivity extends AuthenticatedActivity {
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivityModuleListBinding binding;
    private List<ApiDtos.Account> accounts = new ArrayList<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (identity() == null || identity().role != AuthClaims.Role.ADMIN) {
            finish();
            return;
        }
        binding = ActivityModuleListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setTitle("Quản lý tài khoản");
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnAdd.setVisibility(View.VISIBLE);
        binding.btnAdd.setText("Cấp tài khoản");
        binding.btnAdd.setOnClickListener(view -> showCreateDialog());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.swipeRefresh.setOnRefreshListener(this::load);
        binding.list.setOnItemClickListener((parent, view, position, id) -> confirmRevoke(accounts.get(position)));
    }

    @Override protected void onResume() {
        super.onResume();
        if (binding != null && identity() != null) load();
    }

    private void load() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.errorPanel.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.GONE);
        binding.list.setVisibility(View.GONE);
        repository.getAccounts(result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
            if (!result.isSuccess()) {
                if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error);
                    return;
                }
                binding.tvError.setText(result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            accounts = result.data == null ? new ArrayList<>() : result.data;
            if (accounts.isEmpty()) {
                binding.tvEmpty.setText("Chưa có tài khoản");
                binding.tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            List<String> labels = new ArrayList<>();
            for (ApiDtos.Account account : accounts) {
                labels.add(account.userName + "  ·  " + account.maGV + "\n" + account.vaiTro);
            }
            binding.list.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, labels));
            binding.list.setVisibility(View.VISIBLE);
        });
    }

    private void showCreateDialog() {
        DialogAccountCreateBinding form = DialogAccountCreateBinding.inflate(getLayoutInflater());
        String[] roles = {"user", "manager", "admin"};
        form.role.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, roles));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Cấp tài khoản")
                .setView(form.getRoot())
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Cấp", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String teacherId = value(form.teacherId.getText());
                    String username = value(form.username.getText());
                    String password = value(form.password.getText());
                    form.teacherIdLayout.setError(teacherId.isEmpty() ? "Nhập mã giáo viên" : null);
                    form.usernameLayout.setError(username.isEmpty() ? "Nhập tên đăng nhập" : null);
                    form.passwordLayout.setError(password.isEmpty() ? "Nhập mật khẩu" : null);
                    if (teacherId.isEmpty() || username.isEmpty() || password.isEmpty()) return;
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    repository.createAccount(new ApiDtos.AccountCreateRequest(
                            teacherId, username, password, roles[form.role.getSelectedItemPosition()]), result -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (result.isSuccess()) {
                            dialog.dismiss();
                            Toast.makeText(this, "Đã cấp tài khoản", Toast.LENGTH_SHORT).show();
                            load();
                        } else {
                            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                            showApiError(result.error);
                        }
                    });
                }));
        dialog.show();
    }

    private void confirmRevoke(ApiDtos.Account account) {
        if (account.maGV == null || account.maGV.trim().isEmpty()) return;
        new AlertDialog.Builder(this)
                .setTitle("Thu hồi tài khoản?")
                .setMessage("Thu hồi " + account.userName + " (" + account.maGV + ")?")
                .setNegativeButton("Giữ lại", null)
                .setPositiveButton("Thu hồi", (dialog, which) ->
                        repository.revokeAccount(account.maGV, result -> {
                            if (isFinishing() || isDestroyed()) return;
                            if (result.isSuccess()) {
                                Toast.makeText(this, "Đã thu hồi tài khoản", Toast.LENGTH_SHORT).show();
                                load();
                            } else {
                                showApiError(result.error);
                            }
                        }))
                .show();
    }

    private static String value(CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }
}
