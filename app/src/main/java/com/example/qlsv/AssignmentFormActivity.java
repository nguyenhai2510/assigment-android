package com.example.qlsv;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityAssignmentFormBinding;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Selects teacher, subject and class from API lists; edits address the server id. */
public final class AssignmentFormActivity extends AuthenticatedActivity {
    private final ApiRepository repository = ApiRepository.createDefault();
    private ActivityAssignmentFormBinding binding;
    private int id;
    private String teacherCode, subjectCode, classCode;
    private boolean teacherReady, subjectReady, classReady, assignmentReady;
    private int loadVersion;
    private final Map<String, String> teacherOptions = new LinkedHashMap<>();
    private final Map<String, String> subjectOptions = new LinkedHashMap<>();
    private final Map<String, String> classOptions = new LinkedHashMap<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (identity() == null || identity().role == AuthClaims.Role.USER) { finish(); return; }
        id = getIntent().getIntExtra(AssignmentDetailActivity.EXTRA_ID, -1);
        if (id == 0 || id < -1) { finish(); return; }
        binding = ActivityAssignmentFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setTitle(id == -1 ? "Thêm phân công" : "Sửa phân công");
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnSave.setOnClickListener(view -> save());
        binding.btnRetry.setOnClickListener(view -> load());
        if (state != null && state.getBoolean("assignment_ready")) {
            teacherCode = state.getString("teacher_code");
            subjectCode = state.getString("subject_code");
            classCode = state.getString("class_code");
            assignmentReady = true;
        } else assignmentReady = id == -1;
        load();
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("assignment_ready", assignmentReady);
        outState.putString("teacher_code", teacherCode);
        outState.putString("subject_code", subjectCode);
        outState.putString("class_code", classCode);
    }

    private void load() {
        int version = ++loadVersion;
        teacherReady = false; subjectReady = false; classReady = false;
        binding.btnSave.setEnabled(false);
        binding.btnRetry.setVisibility(View.GONE);
        binding.tvError.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.VISIBLE);
        if (id != -1 && !assignmentReady) {
            repository.getTeachingAssignment(id, result -> {
                if (!current(version)) return;
                if (!result.isSuccess() || result.data == null) {
                    if (!result.isSuccess() && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                        showApiError(result.error); return;
                    }
                    loadError(result.isSuccess() ? "Không tìm thấy phân công." : result.error.message);
                    return;
                }
                ApiDtos.TeachingAssignment item = result.data;
                teacherCode = item.maGV;
                subjectCode = item.maMH;
                classCode = item.lop;
                assignmentReady = true;
                restoreSelections();
                ready();
            });
        }
        repository.getTeachers(result -> {
            if (!current(version)) return;
            if (!result.isSuccess()) { directoryError(result.error); return; }
            teacherOptions.clear();
            if (result.data != null) for (ApiDtos.Teacher item : result.data) {
                if (valid(item.maGV)) teacherOptions.put(item.maGV + " · " + safe(item.hoTen), item.maGV);
            }
            bind(binding.inputTeacher, binding.tilTeacher, teacherOptions, 0);
            teacherReady = true; ready();
        });
        repository.getSubjects(result -> {
            if (!current(version)) return;
            if (!result.isSuccess()) { directoryError(result.error); return; }
            subjectOptions.clear();
            if (result.data != null) for (ApiDtos.Subject item : result.data) {
                if (valid(item.maMH)) subjectOptions.put(item.maMH + " · " + safe(item.tenMon), item.maMH);
            }
            bind(binding.inputSubject, binding.tilSubject, subjectOptions, 1);
            subjectReady = true; ready();
        });
        repository.getClasses(result -> {
            if (!current(version)) return;
            if (!result.isSuccess()) { directoryError(result.error); return; }
            classOptions.clear();
            if (result.data != null) for (ApiDtos.SchoolClass item : result.data) {
                if (valid(item.maLop)) classOptions.put(item.maLop + " · Khóa "
                        + (item.namNhapHoc == null ? "chưa rõ" : item.namNhapHoc), item.maLop);
            }
            bind(binding.inputClass, binding.tilClass, classOptions, 2);
            classReady = true; ready();
        });
    }

    private boolean current(int version) { return version == loadVersion && !isFinishing() && !isDestroyed(); }
    private static boolean valid(String value) { return value != null && !value.trim().isEmpty(); }
    private static String safe(String value) { return value == null ? "" : value; }
    private static String text(android.widget.TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private void bind(MaterialAutoCompleteTextView input, TextInputLayout wrapper,
                      Map<String, String> options, int field) {
        input.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>(options.keySet())));
        input.setOnItemClickListener((parent, view, position, rowId) -> {
            String label = (String) parent.getItemAtPosition(position);
            String code = options.get(label);
            if (field == 0) teacherCode = code;
            else if (field == 1) subjectCode = code;
            else classCode = code;
            wrapper.setError(null);
        });
        restoreSelection(input, options, field == 0 ? teacherCode : field == 1 ? subjectCode : classCode);
    }

    private void restoreSelections() {
        if (teacherReady) restoreSelection(binding.inputTeacher, teacherOptions, teacherCode);
        if (subjectReady) restoreSelection(binding.inputSubject, subjectOptions, subjectCode);
        if (classReady) restoreSelection(binding.inputClass, classOptions, classCode);
    }

    private static void restoreSelection(MaterialAutoCompleteTextView input,
                                         Map<String, String> options, String code) {
        if (code == null) return;
        for (Map.Entry<String, String> option : options.entrySet()) {
            if (code.equals(option.getValue())) {
                input.setText(option.getKey(), false);
                return;
            }
        }
    }

    private void directoryError(ApiError error) {
        if (error.kind == ApiError.Kind.UNAUTHORIZED) showApiError(error);
        else loadError(error.message);
    }

    private void loadError(String message) {
        binding.progressBar.setVisibility(View.GONE);
        binding.tvError.setText(message);
        binding.tvError.setVisibility(View.VISIBLE);
        binding.btnRetry.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);
    }

    private void ready() {
        if (!teacherReady || !subjectReady || !classReady || !assignmentReady) return;
        binding.progressBar.setVisibility(View.GONE);
        if (teacherOptions.isEmpty() || subjectOptions.isEmpty() || classOptions.isEmpty()) {
            loadError("Cần có giáo viên, môn học và lớp trước khi phân công.");
        } else binding.btnSave.setEnabled(true);
    }

    private static boolean matches(MaterialAutoCompleteTextView input,
                                   Map<String, String> options, String code) {
        return code != null && code.equals(options.get(text(input)));
    }

    private void save() {
        binding.tilTeacher.setError(null);
        binding.tilSubject.setError(null);
        binding.tilClass.setError(null);
        binding.tvError.setVisibility(View.GONE);
        if (!matches(binding.inputTeacher, teacherOptions, teacherCode))
            binding.tilTeacher.setError("Chọn giáo viên từ danh sách");
        if (!matches(binding.inputSubject, subjectOptions, subjectCode))
            binding.tilSubject.setError("Chọn môn học từ danh sách");
        if (!matches(binding.inputClass, classOptions, classCode))
            binding.tilClass.setError("Chọn lớp từ danh sách");
        if (binding.tilTeacher.getError() != null || binding.tilSubject.getError() != null
                || binding.tilClass.getError() != null) return;
        ApiDtos.TeachingAssignmentRequest body = new ApiDtos.TeachingAssignmentRequest(
                teacherCode, subjectCode, classCode);
        binding.btnSave.setEnabled(false);
        ApiRepository.ResultCallback<Void> callback = result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.btnSave.setEnabled(true);
            if (result.isSuccess()) {
                Toast.makeText(this, "Đã lưu phân công", Toast.LENGTH_SHORT).show();
                finish();
            } else if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                showApiError(result.error);
            } else {
                binding.tvError.setText(result.error.message);
                binding.tvError.setVisibility(View.VISIBLE);
            }
        };
        if (id == -1) repository.createTeachingAssignment(body, callback);
        else repository.updateTeachingAssignment(id, body, callback);
    }
}
