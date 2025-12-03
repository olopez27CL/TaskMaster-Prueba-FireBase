package com.omar.taskmaster;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    private EditText etNombre, etDescripcion;
    private CheckBox cbCompletada;
    private Button btnActualizar;
    private FirebaseFirestore db;
    private String idTarea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        db = FirebaseFirestore.getInstance();
        etNombre = findViewById(R.id.etNombreEditar);
        etDescripcion = findViewById(R.id.etDescripcionEditar);
        cbCompletada = findViewById(R.id.cbCompletadaEditar);
        btnActualizar = findViewById(R.id.btnActualizar);

        idTarea = getIntent().getStringExtra("idTarea");

        if (idTarea != null) {
            cargarDatos(); // Rellenar el formulario
        } else {
            Toast.makeText(this, "Error de ID", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarCambios();
            }
        });
    }

    private void cargarDatos() {
        db.collection("tasks").document(idTarea)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Task tarea = documentSnapshot.toObject(Task.class);
                        if (tarea != null) {
                            etNombre.setText(tarea.getName());
                            etDescripcion.setText(tarea.getDescription());
                            cbCompletada.setChecked(tarea.isCompleted());
                        }
                    }
                });
    }

    private void guardarCambios() {
        String nuevoNombre = etNombre.getText().toString();
        String nuevaDescripcion = etDescripcion.getText().toString();
        boolean nuevoEstado = cbCompletada.isChecked();

        if (nuevoNombre.isEmpty()) {
            etNombre.setError("Nombre requerido");
            return;
        }

        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("name", nuevoNombre);
        updateMap.put("description", nuevaDescripcion);
        updateMap.put("isCompleted", nuevoEstado);

        db.collection("tasks").document(idTarea)
                .update(updateMap)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditarActivity.this, "Tarea actualizada", Toast.LENGTH_SHORT).show();

                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditarActivity.this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}