package com.example.qlsv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.qlsv.api.ApiError;
import com.example.qlsv.api.ApiRepository;
import com.example.qlsv.api.AuthClaims;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ActivityTeacherListBinding;
import java.util.ArrayList;
import java.util.List;

public final class TeacherListActivity extends AuthenticatedActivity {
    private ActivityTeacherListBinding binding;
    private final ApiRepository repository = ApiRepository.createDefault();
    private final List<ApiDtos.Teacher> allTeachers = new ArrayList<>();
    private TeacherListAdapter adapter;
    private boolean loaded;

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
        binding = ActivityTeacherListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationContentDescription("Quay lại");
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        adapter = new TeacherListAdapter(maGV -> {
            Intent intent = new Intent(this, TeacherDetailActivity.class);
            intent.putExtra(TeacherDetailActivity.EXTRA_ID, maGV);
            startActivity(intent);
        });
        binding.list.setLayoutManager(new LinearLayoutManager(this));
        binding.list.setAdapter(adapter);
        binding.btnRetry.setOnClickListener(view -> load());
        binding.btnAdd.setOnClickListener(view -> {
            Intent intent = new Intent(this, RecordFormActivity.class);
            intent.putExtra(RecordFormActivity.EXTRA_KIND, RecordFormActivity.TEACHER);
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
        if (binding != null && identity() != null) load();
    }

    private void load() {
        loaded = false;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.errorPanel.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.GONE);
        repository.getTeachers(result -> {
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
            allTeachers.clear();
            if (result.data != null) allTeachers.addAll(result.data);
            loaded = true;
            filter(binding.etSearch.getText() == null ? "" : binding.etSearch.getText().toString());
        });
    }

    private void filter(String query) {
        if (binding == null || adapter == null || !loaded) return;
        String needle = TextSearch.normalize(query);
        List<ApiDtos.Teacher> filtered = new ArrayList<>();
        for (ApiDtos.Teacher teacher : allTeachers) {
            if (needle.isEmpty()
                    || TextSearch.normalize(teacher.maGV).contains(needle)
                    || TextSearch.normalize(teacher.hoTen).contains(needle)
                    || TextSearch.normalize(teacher.hocHam).contains(needle)
                    || TextSearch.normalize(teacher.hocVi).contains(needle)) {
                filtered.add(teacher);
            }
        }
        adapter.submit(filtered);
        binding.list.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        binding.tvEmpty.setText(allTeachers.isEmpty()
                ? "Chưa có giáo viên nào" : "Không tìm thấy giáo viên phù hợp");
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.tvCount.setText(filtered.size() + " kết quả phù hợp");
        binding.tvCount.setVisibility(View.VISIBLE);
    }
}
