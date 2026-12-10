package com.example.qlsv;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ItemTeacherResultBinding;
import java.util.ArrayList;
import java.util.List;

final class TeacherListAdapter extends RecyclerView.Adapter<TeacherListAdapter.Holder> {
    interface OnTeacherClick {
        void open(String maGV);
    }

    private final OnTeacherClick listener;
    private List<ApiDtos.Teacher> teachers = new ArrayList<>();

    TeacherListAdapter(OnTeacherClick listener) {
        this.listener = listener;
    }

    void submit(List<ApiDtos.Teacher> items) {
        teachers = new ArrayList<>(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemTeacherResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ApiDtos.Teacher teacher = teachers.get(position);
        holder.binding.tvId.setText(teacher.maGV);
        holder.binding.tvName.setText(teacher.hoTen);
        String meta = formatMeta(teacher);
        holder.binding.tvMeta.setText(meta);
        AvatarSupport.show(holder.binding.ivAvatar, teacher.anhURI);
        holder.binding.getRoot().setContentDescription(
                (teacher.hoTen == null ? "Giáo viên" : teacher.hoTen)
                        + ", mã " + teacher.maGV + ", " + meta);
        holder.binding.getRoot().setOnClickListener(view -> listener.open(teacher.maGV));
    }

    @Override
    public int getItemCount() {
        return teachers.size();
    }

    private static String formatMeta(ApiDtos.Teacher teacher) {
        List<String> parts = new ArrayList<>();
        if (teacher.hocHam != null && !teacher.hocHam.trim().isEmpty()) {
            parts.add(teacher.hocHam.trim());
        }
        if (teacher.hocVi != null && !teacher.hocVi.trim().isEmpty()) {
            parts.add(teacher.hocVi.trim());
        }
        if (parts.isEmpty() && teacher.email != null && !teacher.email.trim().isEmpty()) {
            parts.add(teacher.email.trim());
        }
        return parts.isEmpty() ? "Chưa cập nhật chuyên môn" : String.join(" · ", parts);
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemTeacherResultBinding binding;

        Holder(ItemTeacherResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
