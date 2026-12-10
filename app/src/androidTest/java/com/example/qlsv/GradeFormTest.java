package com.example.qlsv;

import static org.junit.Assert.*;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import com.google.android.material.textfield.TextInputLayout;
import com.example.qlsv.api.ApiClient;
import com.example.qlsv.api.AuthClaims;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class GradeFormTest {
    @After public void clear() { ApiClient.getSession().clear(); }

    @Test public void scoreValidationAcceptsNullableFiniteNumbers() {
        assertNull(GradeFormActivity.validateScore(""));
        assertNull(GradeFormActivity.validateScore("0"));
        assertNull(GradeFormActivity.validateScore("8.5"));
        assertNull(GradeFormActivity.validateScore("10"));
        assertNull(GradeFormActivity.validateScore("-0.1"));
        assertNull(GradeFormActivity.validateScore("10.1"));
        assertNotNull(GradeFormActivity.validateScore("abc"));
    }

    @Test public void userCannotOpenGradeForm() {
        signIn("user");
        try (ActivityScenario<GradeFormActivity> scenario = ActivityScenario.launch(GradeFormActivity.class)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test public void createFormLayoutShowsStudentSubjectAndBothScores() {
        signIn("manager");
        try (ActivityScenario<ChangePasswordActivity> scenario = ActivityScenario.launch(ChangePasswordActivity.class)) {
            scenario.onActivity(activity -> {
                View layout = LayoutInflater.from(activity).inflate(R.layout.activity_grade_form, null);
                assertNotNull(layout.findViewById(R.id.inputStudent));
                assertNotNull(layout.findViewById(R.id.inputSubject));
                assertNotNull(layout.findViewById(R.id.inputFirst));
                assertNotNull(layout.findViewById(R.id.inputSecond));
                assertEquals("Sinh viên *", ((TextInputLayout) layout.findViewById(R.id.tilStudent)).getHint());
            });
        }
    }

    @Test public void editRequiresBothIdentityParts() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), GradeFormActivity.class);
        intent.putExtra(GradeDetailActivity.EXTRA_STUDENT_ID, "SV1");
        try (ActivityScenario<GradeFormActivity> scenario = ActivityScenario.launch(intent)) {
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
