package com.example.qlsv;

import static org.junit.Assert.*;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.qlsv.api.ApiClient;
import com.example.qlsv.api.AuthClaims;
import com.google.android.material.textfield.TextInputLayout;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AssignmentFormTest {
    @After public void clear() { ApiClient.getSession().clear(); }

    @Test public void formLayoutShowsThreeSelectors() {
        signIn("manager");
        try (ActivityScenario<ChangePasswordActivity> scenario = ActivityScenario.launch(ChangePasswordActivity.class)) {
            scenario.onActivity(activity -> {
                View layout = LayoutInflater.from(activity).inflate(R.layout.activity_assignment_form, null);
                assertEquals("Giáo viên *", ((TextInputLayout) layout.findViewById(R.id.tilTeacher)).getHint());
                assertEquals("Môn học *", ((TextInputLayout) layout.findViewById(R.id.tilSubject)).getHint());
                assertEquals("Lớp *", ((TextInputLayout) layout.findViewById(R.id.tilClass)).getHint());
                assertFalse(layout.findViewById(R.id.btnSave).isEnabled());
            });
        }
    }

    @Test public void userCannotOpenAssignmentForm() {
        signIn("user");
        try (ActivityScenario<AssignmentFormActivity> scenario = ActivityScenario.launch(AssignmentFormActivity.class)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test public void invalidServerIdCannotOpenEditForm() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), AssignmentFormActivity.class);
        intent.putExtra(AssignmentDetailActivity.EXTRA_ID, 0);
        try (ActivityScenario<AssignmentFormActivity> scenario = ActivityScenario.launch(intent)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    private static void signIn(String role) {
        String json = "{\"role\":\"" + role + "\",\"exp\":4102444800}";
        String token = "header." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8)) + ".signature";
        ApiClient.getSession().setToken(token);
        ApiClient.getSession().setClaims(AuthClaims.fromJwt(token));
    }
}
