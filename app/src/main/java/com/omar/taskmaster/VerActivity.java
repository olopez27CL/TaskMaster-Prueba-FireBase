package com.omar.taskmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    private TextView tvNombre, tvDescripcion, tvEstado;
    private Button btnEditar, btnEliminar;
    private FirebaseFirestore db;
    private String idTarea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        db = FirebaseFirestore.getInstance();

        tvNombre = findViewById(R.id.tvNombreDetalle);
        tvDescripcion = findViewById(R.id.tvDescripcionDetalle);
        tvEstado = findViewById(R.id.tvEstadoDetalle);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        idTarea = getIntent().getStringExtra("idTarea");

        if (idTarea != null) {
            cargarDatos(idTarea);
        } else {
            Toast.makeText(this, "Error: No se recibió ID", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarTarea();
            }
        });

        btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VerActivity.this, EditarActivity.class);
                intent.putExtra("idTarea", idTarea); // Pasamos el ID para saber qué editar
                startActivity(intent);
            }
        });
    }

    private void cargarDatos(String id) {
        db.collection("tasks").document(id)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Task tarea = documentSnapshot.toObject(Task.class);
                        if (tarea != null) {
                            tvNombre.setText(tarea.getName());
                            tvDescripcion.setText(tarea.getDescription());
                            tvEstado.setText(tarea.isCompleted() ? "Completada" : "Pendiente");
                        }
                    } else {
                        Toast.makeText(VerActivity.this, "La tarea no existe", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(VerActivity.this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void eliminarTarea() {
        db.collection("tasks").document(idTarea)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(VerActivity.this, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(VerActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}