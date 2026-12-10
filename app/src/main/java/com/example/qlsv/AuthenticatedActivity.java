package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.qlsv.api.ApiClient;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.AuthClaims;

/** Shared session guard and 401 navigation for signed-in screens. */
public abstract class AuthenticatedActivity extends AppCompatActivity {
    @Override
    protected void onStart() {
        super.onStart();
        if (ApiClient.getSession().getToken() == null
                || ApiClient.getSession().getClaims() == null) {
            returnToLogin();
        }
    }

    protected AuthClaims identity() {
        return ApiClient.getSession().getClaims();
    }

    protected void showApiError(@Nullable ApiError error) {
        if (error != null && error.kind == ApiError.Kind.UNAUTHORIZED) {
            returnToLogin();
            return;
        }
        Toast.makeText(this, error == null ? "Có lỗi xảy ra." : error.message,
                Toast.LENGTH_LONG).show();
    }

    protected void returnToLogin() {
        ApiClient.getSession().clear();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
