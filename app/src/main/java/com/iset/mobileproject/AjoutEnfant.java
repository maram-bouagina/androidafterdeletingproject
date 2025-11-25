package com.iset.mobileproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.iset.mobileproject.models.Enfant;
import com.iset.mobileproject.models.Vaccin;
import com.iset.mobileproject.db.EnfantDAO;

import java.util.ArrayList;

public class AjoutEnfant extends AppCompatActivity {

    EditText editNom, editAge;
    Button btnAjouter;
    ArrayList<Vaccin> listeVaccins = new ArrayList<>();
    ArrayAdapter<Vaccin> vaccinAdapter;
    ListView listVaccins;
    EnfantDAO enfantDAO;
    EditText editPrenom, editPoid, editTaille, editLongueur;
    Button btnAddVaccin;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_enfant);

        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editAge = findViewById(R.id.editAge);
        editPoid = findViewById(R.id.editPoid);
        editTaille = findViewById(R.id.editTaille);
        editLongueur = findViewById(R.id.editLongueur);
        btnAjouter = findViewById(R.id.btnAjouter);
        listVaccins = findViewById(R.id.listVaccins);
        btnAddVaccin = findViewById(R.id.btnAddVaccin);
        vaccinAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listeVaccins);
        listVaccins.setAdapter(vaccinAdapter);

        btnAddVaccin.setOnClickListener(v -> {
            Intent intent = new Intent(AjoutEnfant.this, AjoutVaccin.class);
            startActivityForResult(intent, 2001);
        });



        Intent in = getIntent();
        long editId = in.getLongExtra("enfant_id", 0);
        final boolean isEdit = editId > 0;
        if (isEdit) {
            Enfant e = new EnfantDAO(this).getEnfantById(editId);
            if (e != null) {
                editNom.setText(e.getNom());
                editPrenom.setText(e.getPrenom());
                editAge.setText(String.valueOf(e.getAge()));
                editPoid.setText(String.valueOf(e.getPoid()));
                editTaille.setText(String.valueOf(e.getTaille()));
                editLongueur.setText(String.valueOf(e.getLongueur()));
                btnAjouter.setText("Modifier l'enfant");
            }
        }

        btnAjouter.setOnClickListener(v -> {
            String nom = editNom.getText().toString();
            String age = editAge.getText().toString();

            if (nom.isEmpty() || age.isEmpty()) {
                Toast.makeText(this,"Veuillez remplir tous les champs",Toast.LENGTH_SHORT).show();
            } else {
                long id = 0; // DB will assign id
                String prenom = editPrenom.getText().toString().trim();
                float poid = editPoid.getText().toString().isEmpty() ? 0 : Float.parseFloat(editPoid.getText().toString());
                float taille = editTaille.getText().toString().isEmpty() ? 0 : Float.parseFloat(editTaille.getText().toString());
                float longueur = editLongueur.getText().toString().isEmpty() ? 0 : Float.parseFloat(editLongueur.getText().toString());
                Enfant e = new Enfant(id, nom, prenom, Float.parseFloat(age), poid, taille, longueur);
                // Save to DB
                if (enfantDAO == null) enfantDAO = new EnfantDAO(this);
                if (isEdit) {
                    e.setId(editId);
                    enfantDAO.updateEnfant(e);
                    // update in the list
                    for (int i = 0; i < MainActivity.enfants.size(); i++) {
                        if (MainActivity.enfants.get(i).getId() == editId) {
                            MainActivity.enfants.set(i, e);
                            break;
                        }
                    }
                } else {
                    long newId = enfantDAO.insertEnfant(e);
                    e.setId(newId);
                    MainActivity.enfants.add(e);
                }
                // Persist any vaccines added here
                com.iset.mobileproject.db.VaccinDAO vdao = new com.iset.mobileproject.db.VaccinDAO(this);
                for (Vaccin vv : listeVaccins) {
                    vdao.insertVaccin(vv, e.getId());
                }
                MainActivity.adapter.notifyDataSetChanged();

                Toast.makeText(this, "Enfant ajouté:"+nom+"("+age+" ans)",Toast.LENGTH_SHORT).show();
                // open child detail to add vaccines
                Intent intent = new Intent(AjoutEnfant.this, ChildDetailActivity.class);
                intent.putExtra(ChildDetailActivity.EXTRA_ENFANT_ID, e.getId());
                startActivity(intent);
                finish();
            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2001 && resultCode == RESULT_OK) {
            Vaccin vaccin = (Vaccin) data.getSerializableExtra("vaccin");
            if (vaccin != null) {
                listeVaccins.add(vaccin);
                vaccinAdapter.notifyDataSetChanged();
            }
        }
    }
}
