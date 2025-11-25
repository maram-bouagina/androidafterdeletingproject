package com.iset.mobileproject;

import android.content.Intent;
import android.os.Bundle;
import android.app.DatePickerDialog;
import java.util.Calendar;
import java.util.Locale;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.iset.mobileproject.models.Vaccin;

public class AjoutVaccin extends AppCompatActivity {
    EditText editNomVaccin, editNbMust, editNbFoisVacc, editEtat, editDate;
    Button btnAjouterVaccin;
    // Mode editing fields moved to class scope so they are available to all methods
    private boolean isEdit = false;
    private long existingId = 0L;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ajout_vaccin);
        editNomVaccin = findViewById(R.id.editNomVaccin);
        editNbMust = findViewById(R.id.editNbMust);
        editNbFoisVacc = findViewById(R.id.editNbFoisVacc);
        editEtat = findViewById(R.id.editEtat);
        editDate = findViewById(R.id.editDate);
        btnAjouterVaccin = findViewById(R.id.btnAjouterVaccin);

        // Detect edit mode: existing vaccin passed via intent
        Intent in = getIntent();
        if (in != null && in.hasExtra("vaccin")) {
            Vaccin existing = (Vaccin) in.getSerializableExtra("vaccin");
            if (existing != null) {
                this.isEdit = true;
                this.existingId = existing.getId();
                editNomVaccin.setText(existing.getNom_v());
                editNbMust.setText(String.valueOf(existing.getNbFoisMustHave()));
                editNbFoisVacc.setText(String.valueOf(existing.getNbFoisVacciné()));
                editEtat.setText(existing.getEtat());
                editDate.setText(existing.getDate());
            }
        }
        // Action du bouton Ajouter
        editDate.setOnClickListener(v -> showDatePicker());
        btnAjouterVaccin.setOnClickListener(v -> ajouterVaccin());



        /*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });*/

    }
    private void ajouterVaccin() {

        // Lire les valeurs
        String nom = editNomVaccin.getText().toString().trim();
        String must = editNbMust.getText().toString().trim();
        String fois = editNbFoisVacc.getText().toString().trim();
        String etat = editEtat.getText().toString().trim();

        if (nom.isEmpty() || must.isEmpty() || fois.isEmpty() || etat.isEmpty()) {
            Toast.makeText(this, "Tous les champs sont obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        // Créer l’objet Vaccin
        Vaccin vaccin = new Vaccin();
        if (this.isEdit) vaccin.setId(this.existingId); else vaccin.setId(System.currentTimeMillis());
        vaccin.setNom_v(nom);
        vaccin.setNbFoisMustHave(Integer.parseInt(must));
        vaccin.setNbFoisVacciné(Integer.parseInt(fois));
        vaccin.setEtat(etat);

        vaccin.setDate(editDate.getText().toString().trim());
        // Envoyer l’objet vers la page appelante
        Intent resultIntent = new Intent();
        resultIntent.putExtra("vaccin", vaccin);
        setResult(RESULT_OK, resultIntent);
        finish(); // Fermer page AjoutVaccin

    }
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            editDate.setText(date);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dpd.show();
    }

}