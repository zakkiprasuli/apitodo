package com.unimus.apitodo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements TodoAdapter.OnDataChangeListener {

    EditText inputTodo;
    Button btnAdd;
    RecyclerView rvTodo;
    TextView txtTaskCount;
    TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTodo = findViewById(R.id.inputTodo);
        btnAdd = findViewById(R.id.btnAdd);
        rvTodo = findViewById(R.id.rvTodo);
        txtTaskCount = findViewById(R.id.txtTaskCount);

        rvTodo.setLayoutManager(new LinearLayoutManager(this));

        loadTodo();
        btnAdd.setOnClickListener(v->addTodo());
    }

    private void addTodo() {
        String title = inputTodo.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Tugas tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                inputTodo.setText("");
                Toast.makeText(MainActivity.this, "✅ Tugas ditambahkan!", Toast.LENGTH_SHORT).show();
                loadTodo();
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "❌ Gagal menambahkan tugas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodo() {
        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> r) {
                if (r.body() != null && r.body().status) {
                    adapter = new TodoAdapter(r.body().getData(), MainActivity.this);
                    rvTodo.setAdapter(adapter);
                    updateTaskCount(r.body().getData().size());
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "❌ Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTaskCount(int count) {
        txtTaskCount.setText(count + " tugas hari ini");
    }

    @Override
    public void onDataChanged(int count) {
        updateTaskCount(count);
    }
}