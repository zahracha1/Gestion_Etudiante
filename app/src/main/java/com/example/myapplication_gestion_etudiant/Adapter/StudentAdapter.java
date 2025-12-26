package com.example.myapplication_gestion_etudiant.Adapter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication_gestion_etudiant.Entity.Student;
import com.example.myapplication_gestion_etudiant.R;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> studentList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
        void onItemClick(int position);
        void onMessageClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public StudentAdapter(List<Student> studentList) {
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);

        holder.nameTextView.setText(student.getName());

        String yearField = student.getYear() + " - " + student.getField();
        holder.yearTextView.setText(yearField);

        holder.emailTextView.setText(student.getEmail());

        if (student.getGrade() > 0) {
            String gradeText = "Note: " + String.format("%.2f/20", student.getGrade());
            holder.gradeTextView.setText(gradeText);
            holder.gradeTextView.setVisibility(View.VISIBLE);

            if (student.getGrade() >= 10) {
                holder.gradeTextView.setTextColor(holder.itemView.getContext()
                        .getResources().getColor(android.R.color.holo_green_dark));
            } else {
                holder.gradeTextView.setTextColor(holder.itemView.getContext()
                        .getResources().getColor(android.R.color.holo_red_dark));
            }
        } else {
            holder.gradeTextView.setText("Pas de note");
            holder.gradeTextView.setVisibility(View.VISIBLE);
            holder.gradeTextView.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(android.R.color.darker_gray));
        }

        if (student.hasProfileImage() && holder.profileImageView != null) {
            try {
                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        student.getProfileImage(), 0, student.getProfileImage().length);
                holder.profileImageView.setImageBitmap(bitmap);
                holder.profileImageView.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                // Image par défaut si ereur
                holder.profileImageView.setImageResource(R.drawable.default_profile);
                holder.profileImageView.setVisibility(View.VISIBLE);
            }
        } else if (holder.profileImageView != null) {
            holder.profileImageView.setImageResource(R.drawable.default_profile);
            holder.profileImageView.setVisibility(View.VISIBLE);
        }

        if (holder.matriculeTextView != null &&
                student.getMatricule() != null &&
                !student.getMatricule().isEmpty()) {
            holder.matriculeTextView.setText("Matricule: " + student.getMatricule());
            holder.matriculeTextView.setVisibility(View.VISIBLE);
        } else if (holder.matriculeTextView != null) {
            holder.matriculeTextView.setVisibility(View.GONE);
        }

        if (holder.telephoneTextView != null &&
                student.getTelephone() != null &&
                !student.getTelephone().isEmpty()) {
            holder.telephoneTextView.setText("Tél: " + student.getTelephone());
            holder.telephoneTextView.setVisibility(View.VISIBLE);
        } else if (holder.telephoneTextView != null) {
            holder.telephoneTextView.setVisibility(View.GONE);
        }

        // Gestion des clics sur les boutons
        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(position);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(position);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });

        holder.messageButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMessageClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }


    public void updateList(List<Student> newList) {
        studentList = newList;
        notifyDataSetChanged();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, yearTextView, emailTextView;
        TextView matriculeTextView, telephoneTextView, gradeTextView;
        ImageView profileImageView;
        Button editButton, deleteButton,messageButton;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);

            nameTextView = itemView.findViewById(R.id.student_name);
            yearTextView = itemView.findViewById(R.id.student_year);
            emailTextView = itemView.findViewById(R.id.student_email);
            editButton = itemView.findViewById(R.id.edit_btn);
            deleteButton = itemView.findViewById(R.id.delete_btn);
            profileImageView = itemView.findViewById(R.id.profile_image);
            gradeTextView = itemView.findViewById(R.id.student_grade);

            try {
                matriculeTextView = itemView.findViewById(R.id.inputMatricule);
            } catch (Exception e) {
                matriculeTextView = null;
            }

            try {
                telephoneTextView = itemView.findViewById(R.id.inputTelephone);
            } catch (Exception e) {
                telephoneTextView = null;
            }

            if (gradeTextView == null) {
                gradeTextView = new TextView(itemView.getContext());
            }

            messageButton = itemView.findViewById(R.id.message_btn);
        }
    }
}