package com.example.qlsv;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;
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
        binding.tvGreeting.setText(name);
        binding.tvRole.setText("Tài khoản " + roleLabel(claims.role));
        binding.tvRoleBadge.setText(claims.role.name());
        AvatarSupport.show(binding.ivAvatar, claims.avatar);
        binding.profileCard.setOnClickListener(
                view -> startActivity(new Intent(this, ProfileActivity.class)));

        if (claims.role == AuthClaims.Role.USER) {
            binding.tvModuleCount.setText("1 chức năng");
            addSingleModule("Sinh viên", "Hồ sơ lớp chủ nhiệm", "students");
        } else {
            binding.tvModuleCount.setText(claims.role == AuthClaims.Role.ADMIN
                    ? "7 chức năng" : "6 chức năng");
            addPair("Giáo viên", "Hồ sơ và ảnh", "teachers",
                    "Lớp", "Chủ nhiệm", "classes");
            addPair("Sinh viên", "Hồ sơ học tập", "students",
                    "Môn học", "Danh mục tín chỉ", "subjects");
            addPair("Điểm thi", "Lần 1 và lần 2", "grades",
                    "Phân công giảng dạy", "GV · môn · lớp", "assignments");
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
        applyModuleVisual(tile, key);
        LinearLayout.LayoutParams params = weighted
                ? new LinearLayout.LayoutParams(0, dp(134), 1f)
                : new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(124));
        params.leftMargin = dp(6);
        params.rightMargin = dp(6);
        row.addView(tile.getRoot(), params);
        tile.getRoot().setContentDescription(title + ", " + subtitle);
        tile.getRoot().setOnClickListener(view -> openModule(key));
    }

    private void applyModuleVisual(ItemModuleBinding tile, String key) {
        int iconRes;
        int bgColorRes;
        int fgColorRes;
        switch (key) {
            case "teachers":
                iconRes = R.drawable.ic_teacher;
                bgColorRes = R.color.module_teacher_bg;
                fgColorRes = R.color.module_teacher_fg;
                break;
            case "classes":
                iconRes = R.drawable.ic_class;
                bgColorRes = R.color.module_class_bg;
                fgColorRes = R.color.module_class_fg;
                break;
            case "students":
                iconRes = R.drawable.ic_student;
                bgColorRes = R.color.module_student_bg;
                fgColorRes = R.color.module_student_fg;
                break;
            case "subjects":
                iconRes = R.drawable.ic_subject;
                bgColorRes = R.color.module_subject_bg;
                fgColorRes = R.color.module_subject_fg;
                break;
            case "grades":
                iconRes = R.drawable.ic_grade;
                bgColorRes = R.color.module_grade_bg;
                fgColorRes = R.color.module_grade_fg;
                break;
            case "assignments":
                iconRes = R.drawable.ic_assignment;
                bgColorRes = R.color.module_assignment_bg;
                fgColorRes = R.color.module_assignment_fg;
                break;
            default:
                iconRes = R.drawable.ic_account;
                bgColorRes = R.color.module_account_bg;
                fgColorRes = R.color.module_account_fg;
                break;
        }
        tile.ivModuleIcon.setImageResource(iconRes);
        tile.ivModuleIcon.setImageTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, fgColorRes)));
        tile.iconBox.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, bgColorRes)));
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
