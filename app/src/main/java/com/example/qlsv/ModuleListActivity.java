package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.ApiResult;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityModuleListBinding;
import com.example.qlsv.databinding.DialogClassCreateBinding;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Shared overview; teachers/classes have Sprint 3 actions, other modules follow in Sprint 4. */
public final class ModuleListActivity extends AuthenticatedActivity {
    public static final String EXTRA_MODULE = "module";

    private ActivityModuleListBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();
    private String module;
    private List<ApiDtos.Teacher> teachers = new ArrayList<>();
    private List<ApiDtos.SchoolClass> classes = new ArrayList<>();
    private List<ApiDtos.Subject> subjects = new ArrayList<>();
    private List<ApiDtos.Grade> grades = new ArrayList<>();
    private List<ApiDtos.TeachingAssignment> assignments = new ArrayList<>();
    private final Map<String, String> teacherNames = new HashMap<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (identity() == null) {
            returnToLogin();
            return;
        }
        if (identity().role == AuthClaims.Role.USER) {
            finish();
            return;
        }
        module = getIntent().getStringExtra(EXTRA_MODULE);
        binding = ActivityModuleListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        binding.btnRetry.setOnClickListener(view -> load());
        binding.swipeRefresh.setOnRefreshListener(this::load);
        binding.toolbar.setTitle(titleFor(module));
        if ("teachers".equals(module)) {
            binding.btnAdd.setVisibility(View.VISIBLE);
            binding.btnAdd.setText("Thêm giáo viên");
            binding.btnAdd.setOnClickListener(view -> {
                Intent intent = new Intent(this, RecordFormActivity.class);
                intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
                startActivity(intent);
            });
            binding.list.setOnItemClickListener((parent, view, position, id) -> {
                Intent intent = new Intent(this, TeacherDetailActivity.class);
                intent.putExtra(TeacherDetailActivity.EXTRA_ID, teachers.get(position).maGV);
                startActivity(intent);
            });
        } else if ("classes".equals(module)) {
            binding.btnAdd.setVisibility(View.VISIBLE);
            binding.btnAdd.setText("Thêm lớp");
            binding.btnAdd.setOnClickListener(view -> createClassDialog());
            binding.list.setOnItemClickListener((parent, view, position, id) ->
                    classActions(classes.get(position)));
        } else if ("subjects".equals(module)) {
            binding.btnAdd.setVisibility(View.VISIBLE);
            binding.btnAdd.setText("Thêm môn học");
            binding.btnAdd.setOnClickListener(view -> startActivity(new Intent(this, SubjectFormActivity.class)));
            binding.list.setOnItemClickListener((parent, view, position, id) -> {
                Intent intent = new Intent(this, SubjectDetailActivity.class);
                intent.putExtra(SubjectDetailActivity.EXTRA_ID, subjects.get(position).maMH);
                startActivity(intent);
            });
        } else if ("grades".equals(module)) {
            binding.btnAdd.setVisibility(View.VISIBLE);
            binding.btnAdd.setText("Thêm điểm thi");
            binding.btnAdd.setOnClickListener(view -> startActivity(new Intent(this, GradeFormActivity.class)));
            binding.list.setOnItemClickListener((parent, view, position, id) -> {
                ApiDtos.Grade grade = grades.get(position);
                Intent intent = new Intent(this, GradeDetailActivity.class);
                intent.putExtra(GradeDetailActivity.EXTRA_STUDENT_ID, grade.maSV);
                intent.putExtra(GradeDetailActivity.EXTRA_SUBJECT_ID, grade.maMH);
                startActivity(intent);
            });
        } else if ("assignments".equals(module)) {
            binding.btnAdd.setVisibility(View.VISIBLE);
            binding.btnAdd.setText("Thêm phân công");
            binding.btnAdd.setOnClickListener(view -> startActivity(new Intent(this, AssignmentFormActivity.class)));
            binding.list.setOnItemClickListener((parent, view, position, id) -> {
                ApiDtos.TeachingAssignment assignment = assignments.get(position);
                if (assignment.id == null) {
                    Toast.makeText(this, "Phân công không có mã để xem chi tiết", Toast.LENGTH_LONG).show();
                    return;
                }
                Intent intent = new Intent(this, AssignmentDetailActivity.class);
                intent.putExtra(AssignmentDetailActivity.EXTRA_ID, assignment.id);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding != null && identity() != null) load();
    }

    private void load() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.list.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.GONE);
        binding.errorPanel.setVisibility(View.GONE);
        switch (module == null ? "" : module) {
            case "teachers":
                repository.getTeachers(result -> {
                    if (result.isSuccess()) {
                        teachers = result.data == null ? new ArrayList<>() : result.data;
                    }
                    render(result, item -> item.maGV + "  ·  " + item.hoTen);
                });
                break;
            case "classes":
                loadTeacherDirectory();
                repository.getClasses(result -> {
                    if (result.isSuccess()) {
                        classes = result.data == null ? new ArrayList<>() : result.data;
                    }
                    render(result, item -> formatClassLabel(item, teacherNames));
                });
                break;
            case "subjects":
                repository.getSubjects(result -> {
                    if (result.isSuccess()) subjects = result.data == null ? new ArrayList<>() : result.data;
                    render(result, item -> item.maMH + "  ·  " + item.tenMon + "  ·  "
                            + (item.soTinchi == null ? "?" : item.soTinchi) + " tín chỉ");
                });
                break;
            case "grades":
                repository.getGrades(result -> {
                    if (result.isSuccess()) grades = result.data == null ? new ArrayList<>() : result.data;
                    render(result, item -> item.maSV + " / " + item.maMH
                            + "  ·  L1: " + formatGradeScore(item.diemLan1)
                            + "  ·  L2: " + formatGradeScore(item.diemLan2));
                });
                break;
            case "assignments":
                repository.getTeachingAssignments(result -> {
                    if (result.isSuccess()) assignments = result.data == null ? new ArrayList<>() : result.data;
                    render(result, item -> item.maGV + "  ·  " + item.maMH + "  ·  " + item.lop);
                });
                break;
            default:
                binding.swipeRefresh.setRefreshing(false);
                binding.progressBar.setVisibility(View.GONE);
                binding.tvError.setText("Chức năng không tồn tại.");
                binding.errorPanel.setVisibility(View.VISIBLE);
                binding.btnRetry.setVisibility(View.GONE);
        }
    }

    private void loadTeacherDirectory() {
        repository.getTeachers(result -> {
            if (isFinishing() || isDestroyed() || !result.isSuccess() || result.data == null) return;
            teacherNames.clear();
            for (ApiDtos.Teacher teacher : result.data) {
                if (teacher.maGV != null && !teacher.maGV.trim().isEmpty()
                        && teacher.hoTen != null && !teacher.hoTen.trim().isEmpty()) {
                    teacherNames.put(teacher.maGV.trim(), teacher.hoTen.trim());
                }
            }
            if ("classes".equals(module) && !classes.isEmpty()
                    && binding.list.getVisibility() == View.VISIBLE) {
                List<String> labels = new ArrayList<>();
                for (ApiDtos.SchoolClass item : classes) {
                    labels.add(formatClassLabel(item, teacherNames));
                }
                binding.list.setAdapter(new ArrayAdapter<>(this,
                        R.layout.item_module_record, R.id.tvModuleRecord, labels));
            }
        });
    }

    private void createClassDialog() {
        DialogClassCreateBinding dialogBinding = DialogClassCreateBinding.inflate(getLayoutInflater());
        TextWatcher clearErrors = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                dialogBinding.tilClassCode.setError(null);
                dialogBinding.tilIntakeYear.setError(null);
                dialogBinding.tvDialogError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        dialogBinding.etClassCode.addTextChangedListener(clearErrors);
        dialogBinding.etIntakeYear.addTextChangedListener(clearErrors);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm lớp")
                .setView(dialogBinding.getRoot())
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Tạo lớp", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String code = dialogBinding.etClassCode.getText() == null ? ""
                    : dialogBinding.etClassCode.getText().toString().trim();
            String rawYear = dialogBinding.etIntakeYear.getText() == null ? ""
                    : dialogBinding.etIntakeYear.getText().toString().trim();

            String codeError = validateClassCode(code);
            if (codeError != null) {
                dialogBinding.tilClassCode.setError(codeError);
                dialogBinding.etClassCode.requestFocus();
                return;
            }
            String yearError = validateIntakeYear(rawYear);
            if (yearError != null) {
                dialogBinding.tilIntakeYear.setError(yearError);
                dialogBinding.etIntakeYear.requestFocus();
                return;
            }
            int intakeYear = Integer.parseInt(rawYear);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            dialogBinding.tvDialogError.setVisibility(View.GONE);
            repository.createClass(new ApiDtos.ClassCreate(code, intakeYear), result -> {
                if (isFinishing() || isDestroyed()) return;
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                if (result.isSuccess()) {
                    dialog.dismiss();
                    Toast.makeText(this, "Đã tạo lớp", Toast.LENGTH_SHORT).show();
                    load();
                } else if (result.error != null && result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    dialog.dismiss();
                    showApiError(result.error);
                } else {
                    String msg = result.error == null ? "Không thể tạo lớp." : result.error.message;
                    dialogBinding.tvDialogError.setText(msg);
                    dialogBinding.tvDialogError.setVisibility(View.VISIBLE);
                }
            });
        }));
        dialog.show();
    }

    private void classActions(ApiDtos.SchoolClass item) {
        String id = item.maLop;
        String yearText = item.namNhapHoc == null ? "Chưa cập nhật" : String.valueOf(item.namNhapHoc);
        String homeroomText = formatHomeroomDisplay(item.maGV, teacherNames);
        new AlertDialog.Builder(this)
                .setTitle("Lớp " + id)
                .setMessage("Năm nhập học: " + yearText + "\nGiáo viên chủ nhiệm: " + homeroomText)
                .setNeutralButton("Phân công GVCN", (dialog, which) -> chooseTeacher(id, item.maGV))
                .setNegativeButton("Đóng", null)
                .setPositiveButton("Xóa lớp", (dialog, which) -> new AlertDialog.Builder(this)
                        .setTitle("Xóa lớp " + id + "?")
                        .setMessage("Thao tác này không thể hoàn tác. Server có thể từ chối nếu lớp đang có sinh viên.")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (confirm, selected) -> repository.deleteClass(id, result -> {
                            if (isFinishing() || isDestroyed()) return;
                            if (result.isSuccess()) {
                                Toast.makeText(this, "Đã xóa lớp", Toast.LENGTH_SHORT).show();
                                load();
                            } else {
                                showApiError(result.error);
                            }
                        })).show())
                .show();
    }

    private void chooseTeacher(String classId, String currentMaGV) {
        repository.getTeachers(result -> {
            if (isFinishing() || isDestroyed()) return;
            if (!result.isSuccess()) {
                showApiError(result.error);
                return;
            }
            List<ApiDtos.Teacher> options = result.data;
            if (options == null || options.isEmpty()) {
                Toast.makeText(this, "Chưa có giáo viên để phân công", Toast.LENGTH_LONG).show();
                return;
            }
            String[] labels = new String[options.size()];
            for (int i = 0; i < options.size(); i++) {
                labels[i] = formatTeacherChoice(options.get(i), currentMaGV);
            }
            new AlertDialog.Builder(this)
                    .setTitle("Chọn GVCN cho " + classId)
                    .setItems(labels, (dialog, position) -> {
                        ApiDtos.Teacher chosen = options.get(position);
                        new AlertDialog.Builder(this)
                                .setTitle("Xác nhận phân công")
                                .setMessage(chosen.maGV + " · " + chosen.hoTen
                                        + " phụ trách lớp " + classId + "?")
                                .setNegativeButton("Hủy", null)
                                .setPositiveButton("Phân công", (confirm, which) ->
                                        repository.assignHomeroom(classId,
                                                new ApiDtos.HomeroomAssignment(chosen.maGV), saved -> {
                                                    if (isFinishing() || isDestroyed()) return;
                                                    if (saved.isSuccess()) {
                                                        Toast.makeText(this, "Đã phân công GVCN", Toast.LENGTH_SHORT).show();
                                                        load();
                                                    } else {
                                                        showApiError(saved.error);
                                                    }
                                                }))
                                .show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    static String validateClassCode(String code) {
        if (code == null || code.trim().isEmpty()) return "Nhập mã lớp";
        if (code.contains("/")) return "Mã lớp không được chứa ký tự /";
        return null;
    }

    static String validateIntakeYear(String rawYear) {
        if (rawYear == null || !rawYear.trim().matches("\\d{4}")) {
            return "Nhập năm gồm 4 chữ số";
        }
        int value = Integer.parseInt(rawYear.trim());
        if (value < 1900 || value > 2100) return "Năm không hợp lệ";
        return null;
    }

    static String formatClassLabel(ApiDtos.SchoolClass item, Map<String, String> teacherNames) {
        String code = item.maLop == null ? "—" : item.maLop;
        String year = item.namNhapHoc == null ? "Chưa rõ khóa" : "Khóa " + item.namNhapHoc;
        String homeroom = (item.maGV == null || item.maGV.trim().isEmpty())
                ? "Chưa phân công GVCN"
                : "GVCN: " + formatHomeroomDisplay(item.maGV, teacherNames);
        return code + "  ·  " + year + "  ·  " + homeroom;
    }

    static String formatHomeroomDisplay(String maGV, Map<String, String> teacherNames) {
        if (maGV == null || maGV.trim().isEmpty()) return "Chưa phân công";
        String trimmed = maGV.trim();
        String name = teacherNames == null ? null : teacherNames.get(trimmed);
        return name == null || name.isEmpty() ? trimmed : trimmed + " (" + name + ")";
    }

    static String formatTeacherChoice(ApiDtos.Teacher teacher, String currentMaGV) {
        String base = teacher.maGV + " · " + teacher.hoTen;
        if (currentMaGV != null && currentMaGV.trim().equals(teacher.maGV)) {
            return base + " (Hiện tại)";
        }
        return base;
    }

    private <T> void render(ApiResult<List<T>> result, Function<T, String> label) {
        if (isFinishing() || isDestroyed()) return;
        binding.swipeRefresh.setRefreshing(false);
        binding.progressBar.setVisibility(View.GONE);
        if (!result.isSuccess()) {
            if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                showApiError(result.error);
                return;
            }
            binding.tvError.setText(result.error.message);
            binding.btnRetry.setVisibility(View.VISIBLE);
            binding.errorPanel.setVisibility(View.VISIBLE);
            return;
        }
        List<T> data = result.data;
        if (data == null || data.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        List<String> labels = new ArrayList<>();
        for (T item : data) labels.add(label.apply(item));
        binding.list.setAdapter(new ArrayAdapter<>(this,
                R.layout.item_module_record, R.id.tvModuleRecord, labels));
        binding.list.setVisibility(View.VISIBLE);
    }

    private String titleFor(String key) {
        if (key == null) return "Chức năng";
        switch (key) {
            case "teachers": return "Giáo viên";
            case "classes": return "Lớp";
            case "subjects": return "Môn học";
            case "grades": return "Điểm thi";
            case "assignments": return "Phân công giảng dạy";
            default: return "Chức năng";
        }
    }

    static String formatGradeScore(Double score) {
        return score == null ? "—" : String.valueOf(score);
    }
}
