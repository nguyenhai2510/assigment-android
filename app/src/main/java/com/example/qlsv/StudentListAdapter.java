package com.example.qlsv;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qlsv.api.dto.ApiDtos;
import com.example.qlsv.databinding.ItemStudentResultBinding;
import java.util.ArrayList;
import java.util.List;

final class StudentListAdapter extends RecyclerView.Adapter<StudentListAdapter.Holder> {
    interface OnStudentClick {
        void open(String maSV);
    }

    private final OnStudentClick listener;
    private List<ApiDtos.Student> students = new ArrayList<>();

    StudentListAdapter(OnStudentClick listener) {
        this.listener = listener;
    }

    void submit(List<ApiDtos.Student> items) {
        students = new ArrayList<>(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemStudentResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ApiDtos.Student student = students.get(position);
        holder.binding.tvId.setText(student.maSV);
        holder.binding.tvName.setText(student.hoTen);
        holder.binding.tvClass.setText(student.lop == null ? "Chưa có lớp" : student.lop);
        AvatarSupport.show(holder.binding.ivAvatar, student.anhURI);
        holder.binding.getRoot().setContentDescription(
                (student.hoTen == null ? "Sinh viên" : student.hoTen)
                        + ", mã " + student.maSV
                        + ", lớp " + (student.lop == null ? "chưa cập nhật" : student.lop));
        holder.binding.getRoot().setOnClickListener(view -> listener.open(student.maSV));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemStudentResultBinding binding;

        Holder(ItemStudentResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
