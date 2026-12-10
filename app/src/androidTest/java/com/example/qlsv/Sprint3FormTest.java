package com.example.qlsv;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.widget.LinearLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.qlsv.api.ApiClient;
import com.example.qlsv.api.AuthClaims;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class Sprint3FormTest {
    @After public void clear() { ApiClient.getSession().clear(); }

    @Test public void managerCanOpenStudentCreationWithContractFields() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.STUDENT);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                assertEquals(6, fields.getChildCount());
                TextInputLayout birthLayout = (TextInputLayout) fields.getChildAt(2);
                TextInputLayout classLayout = (TextInputLayout) fields.getChildAt(3);
                assertEquals("Ngày sinh (YYYY-MM-DD) *", birthLayout.getHint());
                assertTrue(birthLayout.isEndIconVisible());
                assertEquals("Mã lớp *", classLayout.getHint());
                assertTrue(classLayout.getEditText() instanceof MaterialAutoCompleteTextView);
            });
            onView(withId(R.id.btnSave)).perform(scrollTo(), click());
            onView(withText("Nhập mã")).check(matches(isDisplayed()));
        }
    }

    @Test public void studentFormValidatesBirthDateFormatAndCalendarValue() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.STUDENT);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                ((TextInputLayout) fields.getChildAt(0)).getEditText().setText("SV999");
                ((TextInputLayout) fields.getChildAt(1)).getEditText().setText("Nguyen Test");
                ((TextInputLayout) fields.getChildAt(2)).getEditText().setText("2004-02-30");
            });
            onView(withId(R.id.btnSave)).perform(scrollTo(), closeSoftKeyboard(), click());
            onView(withText("Ngày sinh không hợp lệ")).check(matches(isDisplayed()));
        }
    }

    @Test public void birthEndIconOpensDatePickerDialog() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.STUDENT);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withContentDescription("Chọn ngày sinh")).perform(scrollTo(), click());
            onView(withId(android.R.id.button1)).perform(click());
            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                String picked = ((TextInputLayout) fields.getChildAt(2)).getEditText().getText().toString();
                assertTrue(picked.matches("\\d{4}-\\d{2}-\\d{2}"));
            });
        }
    }

    @Test public void managerCanOpenTeacherCreation() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                assertEquals(6, fields.getChildCount());
                assertEquals("Học hàm", ((TextInputLayout) fields.getChildAt(2)).getHint());
                assertEquals("Học vị", ((TextInputLayout) fields.getChildAt(3)).getHint());
            });
        }
    }

    @Test public void teacherFormValidatesRequiredAndInvalidFields() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.btnSave)).perform(scrollTo(), click());
            onView(withText("Nhập mã")).check(matches(isDisplayed()));

            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                ((TextInputLayout) fields.getChildAt(0)).getEditText().setText("GV999");
                ((TextInputLayout) fields.getChildAt(1)).getEditText().setText("Nguyen Giao Vien");
                ((TextInputLayout) fields.getChildAt(4)).getEditText().setText("123");
            });
            onView(withId(R.id.btnSave)).perform(scrollTo(), closeSoftKeyboard(), click());
            onView(withText("Số điện thoại không hợp lệ")).check(matches(isDisplayed()));

            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                ((TextInputLayout) fields.getChildAt(4)).getEditText().setText("0912345678");
                ((TextInputLayout) fields.getChildAt(5)).getEditText().setText("not-an-email");
            });
            onView(withId(R.id.btnSave)).perform(scrollTo(), closeSoftKeyboard(), click());
            onView(withText("Email không hợp lệ")).check(matches(isDisplayed()));
        }
    }

    @Test public void userCannotOpenTeacherListOrDetail() {
        signIn("user");
        try (ActivityScenario<TeacherListActivity> scenario = ActivityScenario.launch(TeacherListActivity.class)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
        Intent detailIntent = new Intent(ApplicationProvider.getApplicationContext(), TeacherDetailActivity.class);
        detailIntent.putExtra(TeacherDetailActivity.EXTRA_ID, "GV01");
        try (ActivityScenario<TeacherDetailActivity> scenario = ActivityScenario.launch(detailIntent)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test public void userCannotOpenClassesModule() {
        signIn("user");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ModuleListActivity.class);
        intent.putExtra(ModuleListActivity.EXTRA_MODULE, "classes");
        try (ActivityScenario<ModuleListActivity> scenario = ActivityScenario.launch(intent)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test public void userCannotOpenTeacherCreation() {
        signIn("user");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }
    }

    @Test public void userCannotCreateStudentButCanEditExistingStudent() {
        signIn("user");
        Intent createIntent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        createIntent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.STUDENT);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(createIntent)) {
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.getState());
        }

        assertTrue(RecordFormActivity.canOpenForm(RecordFormActivity.STUDENT,
                "SV001", AuthClaims.Role.USER));
        assertFalse(RecordFormActivity.canOpenForm(RecordFormActivity.TEACHER,
                "GV001", AuthClaims.Role.USER));
        assertTrue(RecordFormActivity.contactOptional(RecordFormActivity.STUDENT));
        assertFalse(RecordFormActivity.contactOptional(RecordFormActivity.TEACHER));
    }

    @Test public void studentEditOpensFullForm() {
        Intent editIntent = StudentDetailActivity.createEditIntent(
                ApplicationProvider.getApplicationContext(), "SV001");
        assertEquals(RecordFormActivity.class.getName(), editIntent.getComponent().getClassName());
        assertEquals(RecordFormActivity.STUDENT, editIntent.getStringExtra(RecordFormActivity.EXTRA_KIND));
        assertEquals("SV001", editIntent.getStringExtra(RecordFormActivity.EXTRA_ID));
    }

    @Test public void teacherDraftSurvivesActivityRecreation() {
        signIn("manager");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), RecordFormActivity.class);
        intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
        try (ActivityScenario<RecordFormActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                ((TextInputLayout) fields.getChildAt(0)).getEditText().setText("GV-DRAFT");
                ((TextInputLayout) fields.getChildAt(1)).getEditText().setText("Bản nháp giáo viên");
                ((TextInputLayout) fields.getChildAt(4)).getEditText().setText("0912345678");
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                LinearLayout fields = activity.findViewById(R.id.fields);
                assertEquals("GV-DRAFT", ((TextInputLayout) fields.getChildAt(0)).getEditText().getText().toString());
                assertEquals("Bản nháp giáo viên", ((TextInputLayout) fields.getChildAt(1)).getEditText().getText().toString());
                assertEquals("0912345678", ((TextInputLayout) fields.getChildAt(4)).getEditText().getText().toString());
            });
        }
    }

    private static void signIn(String role) {
        String json = "{\"http://schemas.microsoft.com/ws/2008/06/identity/claims/role\":\""
                + role + "\",\"exp\":4102444800}";
        String token = "header." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8)) + ".signature";
        ApiClient.getSession().setToken(token);
        ApiClient.getSession().setClaims(AuthClaims.fromJwt(token));
    }
}
