package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityStudentListBinding;
import java.util.ArrayList;
import java.util.List;

public final class StudentListActivity extends AuthenticatedActivity {
    private ActivityStudentListBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();
    private final List<ApiDtos.Student> allStudents = new ArrayList<>();
    private StudentListAdapter adapter;
    private boolean loaded;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityStudentListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        adapter = new StudentListAdapter(maSV -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra(StudentDetailActivity.EXTRA_STUDENT_ID, maSV);
            startActivity(intent);
        });
        binding.list.setLayoutManager(new LinearLayoutManager(this));
        binding.list.setAdapter(adapter);
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnAdd.setVisibility(identity() != null
                && identity().role == com.example.qlsv.api.AuthClaims.Role.USER ? View.GONE : View.VISIBLE);
        binding.btnAdd.setOnClickListener(view -> {
            Intent intent = new Intent(this, RecordFormActivity.class);
            intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.STUDENT);
            startActivity(intent);
        });
        binding.swipeRefresh.setOnRefreshListener(this::load);
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (identity() != null) load();
    }

    private void load() {
        loaded = false;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.errorPanel.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.GONE);
        repository.getStudents(result -> {
            if (isFinishing() || isDestroyed()) return;
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
            if (!result.isSuccess()) {
                if (result.error.kind == ApiError.Kind.UNAUTHORIZED) {
                    showApiError(result.error);
                    return;
                }
                binding.list.setVisibility(View.GONE);
                binding.tvCount.setVisibility(View.GONE);
                binding.tvError.setText(result.error.message);
                binding.errorPanel.setVisibility(View.VISIBLE);
                return;
            }
            allStudents.clear();
            if (result.data != null) allStudents.addAll(result.data);
            loaded = true;
            filter(binding.etSearch.getText() == null ? "" : binding.etSearch.getText().toString());
        });
    }

    private void filter(String query) {
        if (binding == null || adapter == null || !loaded) return;
        String needle = normalize(query);
        List<ApiDtos.Student> filtered = new ArrayList<>();
        for (ApiDtos.Student student : allStudents) {
            if (needle.isEmpty() || normalize(student.maSV).contains(needle)
                    || normalize(student.hoTen).contains(needle)) {
                filtered.add(student);
            }
        }
        adapter.submit(filtered);
        binding.list.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        binding.tvEmpty.setText(allStudents.isEmpty()
                ? "Chưa có sinh viên nào" : "Không tìm thấy sinh viên phù hợp");
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.tvCount.setText(filtered.size() + " kết quả phù hợp");
        binding.tvCount.setVisibility(View.VISIBLE);
    }

    static String normalize(String text) {
        return TextSearch.normalize(text);
    }
}
