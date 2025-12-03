package com.omar.taskmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ListarActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private List<String> nombresTareas = new ArrayList<>();
    private List<Task> listaTareas = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        db = FirebaseFirestore.getInstance();

        listView = findViewById(R.id.listViewTareas);
        Button btnAgregar = findViewById(R.id.btn_ir_agregar);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nombresTareas);
        listView.setAdapter(adapter);

        cargarDatos();

        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ListarActivity.this, AgregarActivity.class);
                startActivity(intent);
            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Task tareaSeleccionada = listaTareas.get(position);

                Intent intent = new Intent(ListarActivity.this, VerActivity.class);
                intent.putExtra("idTarea", tareaSeleccionada.getId()); // Pasamos el ID para buscarla luego
                startActivity(intent);
            }
        });
    }

    private void cargarDatos() {
        db.collection("tasks") // Nombre de tu colección en Firebase
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        nombresTareas.clear();
                        listaTareas.clear();

                        for (DocumentSnapshot document : task.getResult()) {
                            Task tarea = document.toObject(Task.class);

                            if (tarea != null) {
                                tarea.setId(document.getId());

                                listaTareas.add(tarea);
                                nombresTareas.add(tarea.getName()); // Solo mostramos el nombre en la lista
                            }
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(ListarActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatos();
    }
}