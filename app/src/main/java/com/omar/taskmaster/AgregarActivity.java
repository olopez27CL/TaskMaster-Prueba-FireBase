package com.omar.taskmaster;

import android.content.Intent;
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

public class AgregarActivity extends AppCompatActivity {

    private EditText etNombre, etDescripcion;
    private CheckBox cbCompletada;
    private Button btnGuardar;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

        db = FirebaseFirestore.getInstance();

        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        cbCompletada = findViewById(R.id.cbCompletada);
        btnGuardar = findViewById(R.id.btnGuardar);

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarDatos();
            }
        });
    }

    private void guardarDatos() {
        String nombre = etNombre.getText().toString();
        String descripcion = etDescripcion.getText().toString();
        boolean completada = cbCompletada.isChecked();

        if (nombre.isEmpty()) {
            etNombre.setError("El nombre es obligatorio");
            return;
        }

        btnGuardar.setEnabled(false);
        btnGuardar.setText("Guardando...");

        Map<String, Object> tarea = new HashMap<>();
        tarea.put("name", nombre);
        tarea.put("description", descripcion);
        tarea.put("isCompleted", completada);

        db.collection("tasks")
                .add(tarea)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AgregarActivity.this, "Tarea guardada", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(AgregarActivity.this, ListarActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish(); // Cerramos la actividad actual
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AgregarActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnGuardar.setEnabled(true);
                    btnGuardar.setText("Guardar Tarea");
                });
    }
}