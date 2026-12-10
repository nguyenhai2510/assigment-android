package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.databinding.ActivityHomeBinding;
import com.example.qlsv.databinding.ItemModuleBinding;

/** Role-aware entry screen. Manager uses the approved six equal module tiles. */
public final class HomeActivity extends AuthenticatedActivity {
    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        AuthClaims claims = identity();
        if (claims == null) {
            returnToLogin();
            return;
        }
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        String name = claims.fullName == null || claims.fullName.trim().isEmpty()
                ? roleLabel(claims.role) : claims.fullName;
        binding.tvGreeting.setText("Xin chào, " + name);
        binding.tvRole.setText("Tài khoản " + roleLabel(claims.role));
        binding.btnChangePassword.setOnClickListener(
                view -> startActivity(new Intent(this, ChangePasswordActivity.class)));
        binding.btnLogout.setOnClickListener(view -> returnToLogin());

        if (claims.role == AuthClaims.Role.USER) {
            addSingleModule("Sinh viên", "Hồ sơ lớp chủ nhiệm", "students");
        } else {
            addPair("Giáo viên", "Hồ sơ và ảnh", "teachers",
                    "Lớp", "Chủ nhiệm", "classes");
            addPair("Sinh viên", "Hồ sơ", "students",
                    "Môn học", "Danh mục", "subjects");
            addPair("Điểm thi", "Lần 1 và lần 2", "grades",
                    "Phân công giảng dạy", "Giáo viên · môn · lớp", "assignments");
            if (claims.role == AuthClaims.Role.ADMIN) {
                addSingleModule("Tài khoản", "Cấp và thu hồi", "accounts");
            }
        }
    }

    private void addPair(String titleA, String subtitleA, String keyA,
                         String titleB, String subtitleB, String keyB) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(12);
        binding.moduleContainer.addView(row, rowParams);
        addTile(row, titleA, subtitleA, keyA, true);
        addTile(row, titleB, subtitleB, keyB, true);
    }

    private void addSingleModule(String title, String subtitle, String key) {
        LinearLayout row = new LinearLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(12);
        binding.moduleContainer.addView(row, params);
        addTile(row, title, subtitle, key, false);
    }

    private void addTile(LinearLayout row, String title, String subtitle,
                         String key, boolean weighted) {
        ItemModuleBinding tile = ItemModuleBinding.inflate(LayoutInflater.from(this), row, false);
        tile.tvModuleTitle.setText(title);
        tile.tvModuleSubtitle.setText(subtitle);
        LinearLayout.LayoutParams params = weighted
                ? new LinearLayout.LayoutParams(0, dp(112), 1f)
                : new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(112));
        params.leftMargin = dp(6);
        params.rightMargin = dp(6);
        row.addView(tile.getRoot(), params);
        tile.getRoot().setContentDescription(title + ", " + subtitle);
        tile.getRoot().setOnClickListener(view -> openModule(key));
    }

    private void openModule(String key) {
        if ("students".equals(key)) {
            startActivity(new Intent(this, StudentListActivity.class));
        } else if ("teachers".equals(key)) {
            startActivity(new Intent(this, TeacherListActivity.class));
        } else if ("accounts".equals(key)) {
            startActivity(new Intent(this, AccountListActivity.class));
        } else {
            Intent intent = new Intent(this, ModuleListActivity.class);
            intent.putExtra(ModuleListActivity.EXTRA_MODULE, key);
            startActivity(intent);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private String roleLabel(AuthClaims.Role role) {
        switch (role) {
            case ADMIN: return "Admin";
            case MANAGER: return "Manager";
            default: return "Giáo viên chủ nhiệm";
        }
    }
}
