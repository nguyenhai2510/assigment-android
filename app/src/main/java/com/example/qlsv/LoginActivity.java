package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.example.qlsv.api.ApiClient;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.databinding.ActivityLoginBinding;

public final class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (ApiClient.getSession().getToken() != null
                && ApiClient.getSession().getClaims() != null) {
            openHome();
            return;
        }
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnLogin.setOnClickListener(v -> login());
        TextWatcher clearErrors = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilUsername.setError(null);
                binding.tilPassword.setError(null);
                binding.tvError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        binding.etUsername.addTextChangedListener(clearErrors);
        binding.etPassword.addTextChangedListener(clearErrors);
    }

    private void login() {
        String username = binding.etUsername.getText() == null ? ""
                : binding.etUsername.getText().toString().trim();
        String password = binding.etPassword.getText() == null ? ""
                : binding.etPassword.getText().toString();
        if (username.isEmpty()) {
            binding.tilUsername.setError("Nhập tên đăng nhập");
            return;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError("Nhập mật khẩu");
            return;
        }
        setLoading(true);
        repository.login(username, password, result -> {
            if (isFinishing() || isDestroyed()) return;
            setLoading(false);
            if (result.isSuccess()) {
                openHome();
            } else {
                binding.tvError.setText(result.error.message);
                binding.tvError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
    }

    private void openHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
