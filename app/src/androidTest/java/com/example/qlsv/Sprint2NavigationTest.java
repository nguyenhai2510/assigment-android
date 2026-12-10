package com.example.qlsv;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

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
public class Sprint2NavigationTest {
    @After
    public void clearSession() {
        ApiClient.getSession().clear();
    }

    @Test
    public void userRoleSeesOnlyStudentModule() {
        signInForTest("user", token("user"));
        try (ActivityScenario<HomeActivity> ignored = ActivityScenario.launch(HomeActivity.class)) {
            onView(withText("Sinh viên")).check(matches(isDisplayed()));
            onView(withText("Giáo viên")).check(doesNotExist());
            onView(withText("Môn học")).check(doesNotExist());
            onView(withText("Tài khoản")).check(doesNotExist());
        }
    }

    @Test
    public void managerRoleSeesSixEqualModules() {
        signInForTest("manager", token("manager"));
        try (ActivityScenario<HomeActivity> ignored = ActivityScenario.launch(HomeActivity.class)) {
            onView(withText("Giáo viên")).check(matches(isDisplayed()));
            onView(withText("Lớp")).check(matches(isDisplayed()));
            onView(withText("Sinh viên")).check(matches(isDisplayed()));
            onView(withText("Môn học")).check(matches(isDisplayed()));
            onView(withText("Điểm thi")).check(matches(isDisplayed()));
            onView(withText("Phân công giảng dạy")).check(matches(isDisplayed()));
            onView(withText("Tài khoản")).check(doesNotExist());
        }
    }

    @Test
    public void adminRoleUsesSixModuleHub() {
        signInForTest("admin", token("admin"));
        try (ActivityScenario<HomeActivity> ignored = ActivityScenario.launch(HomeActivity.class)) {
            onView(withText("Giáo viên")).check(matches(isDisplayed()));
            onView(withText("Sinh viên")).check(matches(isDisplayed()));
            onView(withText("Phân công giảng dạy")).check(matches(isDisplayed()));
            onView(withText("Tài khoản")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void unauthorizedModuleRequestReturnsToLogin() throws InterruptedException {
        signInForTest("manager", "invalid-token-for-401-test");
        try (ActivityScenario<HomeActivity> ignored = ActivityScenario.launch(HomeActivity.class)) {
            onView(withText("Giáo viên")).perform(click());
            long deadline = System.currentTimeMillis() + 20000;
            while (System.currentTimeMillis() < deadline) {
                try {
                    onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
                    return;
                } catch (AssertionError | RuntimeException notYet) {
                    Thread.sleep(300);
                }
            }
            onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
        }
    }

    private static void signInForTest(String role, String sessionToken) {
        ApiClient.getSession().clear();
        ApiClient.getSession().setToken(sessionToken);
        ApiClient.getSession().setClaims(AuthClaims.fromJwt(token(role)));
    }

    private static String token(String role) {
        String json = "{\"http://schemas.microsoft.com/ws/2008/06/identity/claims/role\":\""
                + role + "\",\"exp\":4102444800}";
        return "header." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8)) + ".signature";
    }
}
