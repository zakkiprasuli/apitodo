package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;
    private OnDataChangeListener listener;

    public interface OnDataChangeListener {
        void onDataChanged(int count);
    }

    public TodoAdapter(List<Todo> list, OnDataChangeListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Todo todo = list.get(position);

        holder.title.setText(todo.getTitle());
        holder.date.setText(todo.getCreated_at());

        // Klik button edit
        holder.btnEdit.setOnClickListener(v -> {
            AlertDialog.Builder dialog = new AlertDialog.Builder(v.getContext());
            dialog.setTitle("✏️ Edit Tugas");

            final EditText input = new EditText(v.getContext());
            input.setText(todo.getTitle());
            input.setPadding(50, 30, 50, 30);
            input.setTextSize(16);
            dialog.setView(input);

            dialog.setPositiveButton("💾 Simpan", (d, w) -> {
                String newTitle = input.getText().toString().trim();

                if (newTitle.isEmpty()) {
                    return;
                }

                ApiClient.getService().updateTodo(todo.getId(), newTitle)
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                list.get(position).setTitle(newTitle);
                                notifyItemChanged(position);
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {}
                        });
            });

            dialog.setNegativeButton("❌ Batal", null);

            AlertDialog alertDialog = dialog.create();
            alertDialog.show();
        });

        // Klik delete dengan konfirmasi
        holder.btnDelete.setOnClickListener(v -> {
            AlertDialog.Builder dialog = new AlertDialog.Builder(v.getContext());
            dialog.setTitle("🗑️ Hapus Tugas");
            dialog.setMessage("Yakin ingin menghapus \"" + todo.getTitle() + "\"?");

            dialog.setPositiveButton("🗑️ Hapus", (d, w) -> {
                ApiClient.getService().deleteTodo(todo.getId())
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                list.remove(position);
                                notifyItemRemoved(position);
                                notifyItemRangeChanged(position, list.size());
                                if (listener != null) {
                                    listener.onDataChanged(list.size());
                                }
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {}
                        });
            });

            dialog.setNegativeButton("❌ Batal", null);

            AlertDialog alertDialog = dialog.create();
            alertDialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date;
        LinearLayout btnEdit, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            date = itemView.findViewById(R.id.txtDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}