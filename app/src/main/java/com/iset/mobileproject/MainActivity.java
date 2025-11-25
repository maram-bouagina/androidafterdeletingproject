package com.iset.mobileproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.iset.mobileproject.models.Enfant;
import com.iset.mobileproject.db.EnfantDAO;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    public static ArrayList<Enfant> enfants;
    public static ChildAdapter adapter;
    EnfantDAO enfantDAO;

    RecyclerView recyclerView;
    Button btnAdd, btnRemove;

    int counter =1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        recyclerView=findViewById(R.id.recyclerEnfants);
        btnAdd=findViewById(R.id.btnAdd);
        //btnRemove.findViewById(R.id.btnRemove);
        enfantDAO = new EnfantDAO(this);
        if (enfants == null) {
            enfants = new ArrayList<>();
        }
        // load from database
        enfants.clear();
        enfants.addAll(enfantDAO.getAllEnfants());
        final ChildAdapter childAdapter = new ChildAdapter(enfants, new ChildAdapter.OnChildActionListener() {
            @Override
            public void onClick(Enfant e) {
                Intent intent = new Intent(MainActivity.this, ChildDetailActivity.class);
                intent.putExtra(ChildDetailActivity.EXTRA_ENFANT_ID, e.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Enfant e) {
                Intent intent = new Intent(MainActivity.this, AjoutEnfant.class);
                intent.putExtra("enfant_id", e.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(Enfant e) {
                // confirm and delete
                androidx.appcompat.app.AlertDialog.Builder b = new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this);
                b.setTitle("Supprimer l'enfant");
                b.setMessage("Voulez-vous supprimer " + e.getNom() + " ?");
                b.setPositiveButton("Supprimer", (dialog, which) -> {
                    EnfantDAO dao = new EnfantDAO(MainActivity.this);
                    dao.deleteEnfant(e.getId());
                    // also delete vaccins
                    com.iset.mobileproject.db.VaccinDAO vdao = new com.iset.mobileproject.db.VaccinDAO(MainActivity.this);
                    vdao.deleteVaccinsByEnfantId(e.getId());
                    enfants.remove(e);
                    // Use static adapter reference (already set below) to update UI
                    if (MainActivity.adapter != null) MainActivity.adapter.notifyDataSetChanged();
                });
                b.setNegativeButton("Annuler", null);
                b.show();
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(childAdapter);
        adapter = childAdapter;

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,AjoutEnfant.class);
            startActivity(intent);
        });
        // recycler handles clicks via adapter
    }
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (recyclerView != null) {
            enfants.clear();
            enfants.addAll(enfantDAO.getAllEnfants());
            recyclerView.getAdapter().notifyDataSetChanged();
        }
    }

}