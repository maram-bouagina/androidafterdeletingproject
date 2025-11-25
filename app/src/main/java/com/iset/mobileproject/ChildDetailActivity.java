package com.iset.mobileproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.iset.mobileproject.db.VaccinDAO;
import com.iset.mobileproject.db.EnfantDAO;
import com.iset.mobileproject.models.Enfant;
import com.iset.mobileproject.models.Vaccin;
import com.iset.mobileproject.notification.NotificationUtils;
import android.content.SharedPreferences;
import android.content.Context;
import com.iset.mobileproject.SettingsActivity;

import java.util.List;

public class ChildDetailActivity extends AppCompatActivity implements VaccinAdapter.OnVaccinActionListener {
    public static final String EXTRA_ENFANT_ID = "enfant_id";
    Enfant enfant;
    TextView txtNom, txtDetails;
    RecyclerView recyclerView;
    VaccinAdapter adapter;
    VaccinDAO vaccinDAO;
    Button btnAddVaccin, btnEditChild, btnDeleteChild;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_detail);

        txtNom = findViewById(R.id.txtNom);
        txtDetails = findViewById(R.id.txtDetails);
        recyclerView = findViewById(R.id.recyclerVaccins);
        btnAddVaccin = findViewById(R.id.btnAddVaccinDetail);
        btnEditChild = findViewById(R.id.btnEditChild);
        btnDeleteChild = findViewById(R.id.btnDeleteChild);

        vaccinDAO = new VaccinDAO(this);

        long enfantId = getIntent().getLongExtra(EXTRA_ENFANT_ID, 0);
        if (enfantId == 0) {
            Toast.makeText(this, "Child id missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load enfant details from DB
        EnfantDAO enfantDAO = new EnfantDAO(this);
        enfant = enfantDAO.getEnfantById(enfantId);
        if (enfant == null) {
            Toast.makeText(this, "Enfant introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        txtNom.setText(enfant.getNom());
        txtDetails.setText(enfant.getAge() + " ans - " + enfant.getPoid() + " kg - " + enfant.getTaille() + " cm");

        List<Vaccin> vaccins = vaccinDAO.getVaccinsByEnfantId(enfant.getId());
        adapter = new VaccinAdapter(vaccins, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnAddVaccin.setOnClickListener(v -> {
            Intent intent = new Intent(ChildDetailActivity.this, AjoutVaccin.class);
            startActivityForResult(intent, 1001);
        });
        btnEditChild.setOnClickListener(v -> {
            Intent intent = new Intent(ChildDetailActivity.this, AjoutEnfant.class);
            intent.putExtra("enfant_id", enfant.getId());
            startActivity(intent);
            finish();
        });
        btnDeleteChild.setOnClickListener(v -> {
            androidx.appcompat.app.AlertDialog.Builder b = new androidx.appcompat.app.AlertDialog.Builder(ChildDetailActivity.this);
            b.setTitle("Supprimer l'enfant");
            b.setMessage("Voulez-vous supprimer " + enfant.getNom() + " ?");
            b.setPositiveButton("Supprimer", (dialog, which) -> {
                EnfantDAO dao = new EnfantDAO(ChildDetailActivity.this);
                dao.deleteEnfant(enfant.getId());
                VaccinDAO vdao = new VaccinDAO(ChildDetailActivity.this);
                vdao.deleteVaccinsByEnfantId(enfant.getId());
                finish();
            });
            b.setNegativeButton("Annuler", null);
            b.show();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        if (requestCode == 1001) { // Add vaccin
            Vaccin newVaccin = (Vaccin) data.getSerializableExtra("vaccin");
            if (newVaccin != null) {
                // insert into DB
                long newId = vaccinDAO.insertVaccin(newVaccin, enfant.getId());
                newVaccin.setId(newId);
                // reload list
                adapter.setItems(vaccinDAO.getVaccinsByEnfantId(enfant.getId()));
                adapter.notifyDataSetChanged();

                // schedule notification 7 days before date if settings allow and date is set
                SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS, Context.MODE_PRIVATE);
                boolean notify = prefs.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true);
                if (notify && newVaccin.getDate() != null && !newVaccin.getDate().isEmpty()) {
                    long when = NotificationUtils.daysBeforeMillis(7, newVaccin.getDate());
                    if (when > 0) NotificationUtils.scheduleNotification(this, when, "Rappel vaccin pour " + enfant.getNom(), newVaccin.getNom_v() + " prévu le " + newVaccin.getDate(), String.valueOf(enfant.getId()));
                }
            }
        } else if (requestCode == 1002) { // Edit vaccin
            Vaccin editedVaccin = (Vaccin) data.getSerializableExtra("vaccin");
            if (editedVaccin != null) {
                vaccinDAO.updateVaccin(editedVaccin);
                adapter.setItems(vaccinDAO.getVaccinsByEnfantId(enfant.getId()));
                adapter.notifyDataSetChanged();

                SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS, Context.MODE_PRIVATE);
                boolean notify = prefs.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true);
                if (notify && editedVaccin.getDate() != null && !editedVaccin.getDate().isEmpty()) {
                    long when = NotificationUtils.daysBeforeMillis(7, editedVaccin.getDate());
                    if (when > 0) NotificationUtils.scheduleNotification(this, when, "Rappel vaccin pour " + enfant.getNom(), editedVaccin.getNom_v() + " prévu le " + editedVaccin.getDate(), String.valueOf(enfant.getId()));
                }
            }
        }
    }

    @Override
    public void onVaccinChecked(Vaccin v) {
        // Toggle state
        if (v.getEtat() == null || !v.getEtat().equals("fait")) {
            v.setEtat("fait");
            Toast.makeText(this, "Vaccin marqué comme effectué", Toast.LENGTH_SHORT).show();
        } else {
            v.setEtat("à faire");
        }
        vaccinDAO.updateVaccin(v);
        adapter.notifyDataSetChanged();
    }
    @Override
    public void onVaccinEdit(Vaccin v) {
        // open AjoutVaccin in edit mode
        Intent intent = new Intent(this, AjoutVaccin.class);
        intent.putExtra("vaccin", v);
        startActivityForResult(intent, 1002);
    }

    @Override
    public void onVaccinDelete(Vaccin v) {
        androidx.appcompat.app.AlertDialog.Builder b = new androidx.appcompat.app.AlertDialog.Builder(this);
        b.setTitle("Supprimer vaccin");
        b.setMessage("Voulez-vous supprimer " + v.getNom_v() + " ?");
        b.setPositiveButton("Supprimer", (d, w) -> {
            vaccinDAO.deleteVaccin(v.getId());
            adapter.setItems(vaccinDAO.getVaccinsByEnfantId(enfant.getId()));
            adapter.notifyDataSetChanged();
        });
        b.setNegativeButton("Annuler", null);
        b.show();
    }
}
