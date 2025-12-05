package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;

    public TodoAdapter(List<Todo> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Todo todo = list.get(position);
        holder.title.setText(todo.getTitle());

        // Dialog EDIT modern
        holder.itemView.setOnClickListener(v -> showEditDialog(v, todo, position));

        // Dialog HAPUS modern
        holder.btnDelete.setOnClickListener(v -> showDeleteDialog(v, todo, position));
    }

    private void showEditDialog(View v, Todo todo, int position) {
        Dialog dialog = new Dialog(v.getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_edit);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextInputEditText editInput = dialog.findViewById(R.id.editInput);
        TextView btnCancel = dialog.findViewById(R.id.btnCancel);
        TextView btnUpdate = dialog.findViewById(R.id.btnUpdate);

        editInput.setText(todo.getTitle());
        editInput.setSelection(editInput.getText().length());

        btnCancel.setOnClickListener(view -> dialog.dismiss());

        btnUpdate.setOnClickListener(view -> {
            String newTitle = editInput.getText().toString().trim();

            if (newTitle.isEmpty()) {
                editInput.setError("Judul tidak boleh kosong");
                editInput.requestFocus();
                return;
            }

            ApiClient.getService().updateTodo(todo.getId(), newTitle)
                    .enqueue(new Callback<BasicResponse>() {
                        @Override
                        public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                            todo.setTitle(newTitle);
                            notifyItemChanged(position);
                            Toast.makeText(v.getContext(), "Tugas diperbarui", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }

                        @Override
                        public void onFailure(Call<BasicResponse> call, Throwable t) {
                            Toast.makeText(v.getContext(), "Gagal memperbarui", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    private void showDeleteDialog(View v, Todo todo, int position) {
        Dialog dialog = new Dialog(v.getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_delete);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView txtMessageDelete = dialog.findViewById(R.id.txtMessageDelete);
        TextView btnCancelDelete = dialog.findViewById(R.id.btn_cancel_delete);
        TextView btnOkDelete = dialog.findViewById(R.id.btn_ok_delete);

        txtMessageDelete.setText("Apakah kamu yakin ingin menghapus \"" + todo.getTitle() + "\"? Tindakan ini tidak dapat dibatalkan.");

        btnCancelDelete.setOnClickListener(view -> dialog.dismiss());

        btnOkDelete.setOnClickListener(view -> {
            ApiClient.getService().deleteTodo(todo.getId())
                    .enqueue(new Callback<BasicResponse>() {
                        @Override
                        public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                            Toast.makeText(v.getContext(), "Tugas dihapus", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }

                        @Override
                        public void onFailure(Call<BasicResponse> call, Throwable t) {
                            Toast.makeText(v.getContext(), "Gagal menghapus", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
