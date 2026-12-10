package com.example.qlsv;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.qlsv.api.ApiClient;
import com.example.qlsv.api.AuthClaims;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SubjectFormTest {
    @After public void clear() { ApiClient.getSession().clear(); }

    @Test public void managerCanOpenSubjectFormAndSeeValidation() {
        signIn("manager");
        try (ActivityScenario<SubjectFormActivity> scenario = ActivityScenario.launch(SubjectFormActivity.class)) {
            onView(withId(R.id.btnSave)).perform(scrollTo(), click());
            onView(withText("Nhập mã môn học")).check(matches(isDisplayed()));
            onView(withText("Thêm môn học")).check(matches(isDisplayed()));
        }
    }

    @Test public void userCannotOpenSubjectForm() {
        signIn("user");
        try (ActivityScenario<SubjectFormActivity> scenario = ActivityScenario.launch(SubjectFormActivity.class)) {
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
