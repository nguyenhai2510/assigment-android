package com.example.qlsv;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityRecordFormBinding;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Create/edit form for the two person records; API DTO fields drive the form. */
public final class RecordFormActivity extends AuthenticatedActivity {
    public static final String EXTRA_KIND = "kind";
    public static final String EXTRA_ID = "id";
    public static final String STUDENT = "student";
    public static final String TEACHER = "teacher";
    private final ApiRepository repository = ApiRepository.createDefault();
    private final Map<String, EditText> inputs = new LinkedHashMap<>();
    private final Map<String, TextInputLayout> wrappers = new LinkedHashMap<>();
    private ActivityRecordFormBinding binding;
    private String kind, id;
    private String existingAvatar;
    private MaterialAutoCompleteTextView classDropdown;
    private boolean recordLoaded;
    private static final String STATE_LOADED = "record_loaded";
    private static final String STATE_AVATAR = "record_avatar";
    private static final String STATE_FIELD_PREFIX = "field_";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        kind = getIntent().getStringExtra(EXTRA_KIND);
        id = getIntent().getStringExtra(EXTRA_ID);
        if (identity() == null || !canOpenForm(kind, id, identity().role)) {
            finish();
            return;
        }
        binding = ActivityRecordFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        boolean student = STUDENT.equals(kind);
        binding.toolbar.setTitle((id == null ? "Thêm " : "Sửa ") + (student ? "sinh viên" : "giáo viên"));
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.tvIntro.setText("Các trường có dấu * là bắt buộc. Thông tin được lưu lên API.");
        add("code", student ? "Mã sinh viên *" : "Mã giáo viên *", InputType.TYPE_CLASS_TEXT, false);
        add("name", "Họ và tên *", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        if (student) {
            add("birth", "Ngày sinh (YYYY-MM-DD) *", InputType.TYPE_CLASS_DATETIME, false);
            setupDatePicker();
            add("class", "Mã lớp *", InputType.TYPE_CLASS_TEXT, true);
        } else {
            add("rank", "Học hàm", InputType.TYPE_CLASS_TEXT, false);
            add("degree", "Học vị", InputType.TYPE_CLASS_TEXT, false);
        }
        add("phone", student ? "Số điện thoại" : "Số điện thoại *", InputType.TYPE_CLASS_PHONE, false);
        add("email", student ? "Email" : "Email *", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, false);
        attachBlurValidation();
        binding.btnSave.setOnClickListener(view -> save());
        if (student && identity().role == AuthClaims.Role.USER) {
            // GET /api/Lop is Manager/Admin only. Keep the student's current class unchanged.
            classDropdown.setEnabled(false);
            wrappers.get("class").setEndIconMode(TextInputLayout.END_ICON_NONE);
        } else if (student) {
            loadClasses();
        }
        recordLoaded = id == null;
        if (state != null && (id == null || state.getBoolean(STATE_LOADED))) {
            restoreDraft(state);
            recordLoaded = true;
            if (id != null) inputs.get("code").setEnabled(false);
        } else if (id != null) {
            load();
        }
    }

    static boolean canOpenForm(String kind, String id, AuthClaims.Role role) {
        if (role == null || (!STUDENT.equals(kind) && !TEACHER.equals(kind))) return false;
        return role != AuthClaims.Role.USER
                || (STUDENT.equals(kind) && id != null && !id.trim().isEmpty());
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LOADED, recordLoaded);
        outState.putString(STATE_AVATAR, existingAvatar);
        for (String key : inputs.keySet()) outState.putString(STATE_FIELD_PREFIX + key, value(key));
    }

    private void restoreDraft(Bundle state) {
        existingAvatar = state.getString(STATE_AVATAR);
        for (String key : inputs.keySet()) {
            if (state.containsKey(STATE_FIELD_PREFIX + key)) put(key, state.getString(STATE_FIELD_PREFIX + key));
        }
    }

    private void add(String key, String label, int inputType, boolean dropdown) {
        TextInputLayout wrapper = new TextInputLayout(this);
        wrapper.setHint(label);
        wrapper.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        if (dropdown) {
            wrapper.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(16);
        binding.fields.addView(wrapper, params);

        EditText input;
        if (dropdown) {
            MaterialAutoCompleteTextView autoComplete = new MaterialAutoCompleteTextView(wrapper.getContext());
            autoComplete.setThreshold(0);
            classDropdown = autoComplete;
            input = autoComplete;
        } else {
            input = new TextInputEditText(wrapper.getContext());
        }
        input.setInputType(inputType);
        input.setSingleLine(true);
        wrapper.addView(input);
        inputs.put(key, input);
        wrappers.put(key, wrapper);
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                wrapper.setError(null);
                binding.tvFormError.setVisibility(View.GONE);
            }
            public void afterTextChanged(Editable s) { }
        });
    }

    private void setupDatePicker() {
        TextInputLayout birthWrapper = wrappers.get("birth");
        if (birthWrapper == null) return;
        birthWrapper.setEndIconMode(TextInputLayout.END_ICON_CUSTOM);
        birthWrapper.setEndIconDrawable(R.drawable.ic_calendar);
        birthWrapper.setEndIconContentDescription("Chọn ngày sinh");
        birthWrapper.setEndIconOnClickListener(view -> openDatePicker());
    }

    private void openDatePicker() {
        LocalDate initial = LocalDate.of(2004, 1, 1);
        String current = value("birth");
        if (current.matches("\\d{4}-\\d{2}-\\d{2}")) {
            try {
                initial = LocalDate.parse(current);
            } catch (Exception ignored) { }
        }
        DatePickerDialog dialog = new DatePickerDialog(this, (picker, year, month, dayOfMonth) -> {
            String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            put("birth", formatted);
            wrappers.get("birth").setError(null);
            binding.tvFormError.setVisibility(View.GONE);
        }, initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth());
        dialog.show();
    }

    private void attachBlurValidation() {
        if (STUDENT.equals(kind)) {
            inputs.get("birth").setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus && !value("birth").isEmpty()) validateBirth(false);
            });
        }
        inputs.get("phone").setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && !value("phone").isEmpty()) validatePhone(false);
        });
        inputs.get("email").setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && !value("email").isEmpty()) validateEmail(false);
        });
    }

    private void loadClasses() {
        repository.getClasses(result -> {
            if (isFinishing() || isDestroyed() || classDropdown == null) return;
            if (!result.isSuccess()) return;
            if (result.data == null || result.data.isEmpty()) return;
            List<String> codes = new ArrayList<>();
            for (ApiDtos.SchoolClass schoolClass : result.data) {
                if (schoolClass.maLop != null && !schoolClass.maLop.trim().isEmpty()) {
                    codes.add(schoolClass.maLop.trim());
                }
            }
            if (codes.isEmpty()) return;
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_dropdown_item_1line, codes);
            String current = value("class");
            classDropdown.setAdapter(adapter);
            if (!current.isEmpty()) {
                classDropdown.setText(current, false);
            }
        });
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density); }
    private String value(String key) {
        EditText field = inputs.get(key);
        return field == null || field.getText() == null ? "" : field.getText().toString().trim();
    }
    private void put(String key, String value) {
        EditText field = inputs.get(key);
        if (field == null) return;
        String safe = value == null ? "" : value;
        if (field instanceof MaterialAutoCompleteTextView) {
            ((MaterialAutoCompleteTextView) field).setText(safe, false);
        } else {
            field.setText(safe);
        }
    }
    private boolean invalid(String key, String message, boolean focus) {
        wrappers.get(key).setError(message);
        if (focus) inputs.get(key).requestFocus();
        return false;
    }

    private void load() {
        busy(true);
        if (STUDENT.equals(kind)) {
            repository.getStudent(id, result -> {
                if (isFinishing() || isDestroyed()) return;
                busy(false);
                if (!result.isSuccess()) { showApiError(result.error); finish(); return; }
                ApiDtos.Student item = result.data;
                if (item == null) { finish(); return; }
                put("code", item.maSV); put("name", item.hoTen);
                put("birth", item.ngaySinh == null ? "" : item.ngaySinh.substring(0, Math.min(10, item.ngaySinh.length())));
                put("class", item.lop); put("phone", item.dienThoai); put("email", item.email);
                existingAvatar = item.anhURI;
                inputs.get("code").setEnabled(false);
                recordLoaded = true;
            });
        } else {
            repository.getTeacher(id, result -> {
                if (isFinishing() || isDestroyed()) return;
                busy(false);
                if (!result.isSuccess()) { showApiError(result.error); finish(); return; }
                ApiDtos.Teacher item = result.data;
                if (item == null) { finish(); return; }
                put("code", item.maGV); put("name", item.hoTen); put("rank", item.hocHam);
                put("degree", item.hocVi); put("phone", item.dienThoai); put("email", item.email);
                inputs.get("code").setEnabled(false);
                recordLoaded = true;
            });
        }
    }

    private void save() {
        binding.tvFormError.setVisibility(View.GONE);
        String code = value("code"), name = value("name"), phone = value("phone"), email = value("email");
        if (code.isEmpty()) { invalid("code", "Nhập mã", true); return; }
        if (code.contains("/")) { invalid("code", "Mã không được chứa ký tự /", true); return; }
        if (name.isEmpty()) { invalid("name", "Nhập họ tên", true); return; }
        if (STUDENT.equals(kind)) {
            if (!validateBirth(true)) return;
            if (value("class").isEmpty()) { invalid("class", "Nhập mã lớp", true); return; }
        }
        if (!validatePhone(true)) return;
        if (!validateEmail(true)) return;
        busy(true);
        ApiRepository.ResultCallback<Void> callback = result -> {
            if (isFinishing() || isDestroyed()) return;
            busy(false);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã lưu thông tin", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); finish();
            } else if (result.error != null && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                showApiError(result.error);
            } else {
                String msg = result.error == null ? "Không thể lưu thông tin." : result.error.message;
                binding.tvFormError.setText(msg);
                binding.tvFormError.setVisibility(View.VISIBLE);
                showApiError(result.error);
            }
        };
        if (STUDENT.equals(kind)) {
            ApiDtos.StudentRequest body = new ApiDtos.StudentRequest(code, name, value("birth"),
                    value("class"), phone.isEmpty() ? null : phone,
                    email.isEmpty() ? null : email, existingAvatar);
            if (id == null) repository.createStudent(body, callback);
            else repository.updateStudentFull(id, body, callback);
        } else {
            ApiDtos.TeacherRequest body = new ApiDtos.TeacherRequest(code, name, value("rank"),
                    value("degree"), email, phone);
            if (id == null) repository.createTeacher(body, callback);
            else repository.updateTeacher(id, body, callback);
        }
    }

    private boolean validateBirth(boolean focus) {
        String birth = value("birth");
        if (birth.isEmpty()) {
            return invalid("birth", "Nhập ngày sinh", focus);
        }
        if (!birth.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return invalid("birth", "Nhập ngày theo YYYY-MM-DD", focus);
        }
        try {
            LocalDate.parse(birth);
            return true;
        } catch (Exception e) {
            return invalid("birth", "Ngày sinh không hợp lệ", focus);
        }
    }

    private boolean validatePhone(boolean focus) {
        String phone = value("phone");
        if (phone.isEmpty()) {
            return contactOptional(kind) || invalid("phone", "Nhập số điện thoại", focus);
        }
        if (!phone.matches("[+0-9() .-]{8,20}")) {
            return invalid("phone", "Số điện thoại không hợp lệ", focus);
        }
        return true;
    }

    private boolean validateEmail(boolean focus) {
        String email = value("email");
        if (email.isEmpty()) {
            return contactOptional(kind) || invalid("email", "Nhập email", focus);
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return invalid("email", "Email không hợp lệ", focus);
        }
        return true;
    }

    static boolean contactOptional(String kind) { return STUDENT.equals(kind); }

    private void busy(boolean busy) {
        binding.progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!busy);
        binding.fields.setVisibility(busy ? View.GONE : View.VISIBLE);
    }
}
