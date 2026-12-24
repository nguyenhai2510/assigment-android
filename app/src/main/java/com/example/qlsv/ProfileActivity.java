package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.databinding.ActivityProfileBinding;

/** Displays signed-in user identity from JWT claims and provides password change and sign-out. */
public final class ProfileActivity extends AuthenticatedActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        AuthClaims claims = identity();
        if (claims == null) {
            returnToLogin();
            return;
        }
        ActivityProfileBinding binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());

        String name = claims.fullName == null || claims.fullName.trim().isEmpty()
                ? roleLabel(claims.role) : claims.fullName;
        binding.tvFullName.setText(name);
        binding.tvRole.setText("Tài khoản " + roleLabel(claims.role));
        AvatarSupport.show(binding.ivAvatar, claims.avatar);

        binding.btnChangePassword.setOnClickListener(
                view -> startActivity(new Intent(this, ChangePasswordActivity.class)));
        binding.btnLogout.setOnClickListener(view -> returnToLogin());
    }

    private String roleLabel(AuthClaims.Role role) {
        switch (role) {
            case ADMIN: return "Admin";
            case MANAGER: return "Manager";
            default: return "Giáo viên chủ nhiệm";
        }
    }
}
