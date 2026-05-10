package com.example.lab20_numberbook;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText editName, editPhone, editSearch;
    private Button btnAdd, btnSearch, btnLoadPhoneContacts, btnSyncToServer;
    private RecyclerView recyclerView;
    private ProgressBar progressBar; // BONUS UX

    private ContactAdapter adapter;
    private List<Contact> contactList;
    private ContactApi contactApi;

    private static final int CONTACT_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editSearch = findViewById(R.id.editSearch);
        btnAdd = findViewById(R.id.btnAdd);
        btnSearch = findViewById(R.id.btnSearch);
        btnLoadPhoneContacts = findViewById(R.id.btnLoadPhoneContacts);
        btnSyncToServer = findViewById(R.id.btnSyncToServer);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar); // BONUS UX

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        contactList = new ArrayList<>();
        adapter = new ContactAdapter(contactList);
        recyclerView.setAdapter(adapter);

        contactApi = RetrofitClient.getClient().create(ContactApi.class);

        loadContactsFromServer();

        // 1. Ajout manuel
        btnAdd.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();

            if (!name.isEmpty() && !phone.isEmpty()) {
                phone = cleanPhoneNumber(phone); // BONUS : Nettoyage
                if (!isDuplicate(phone)) {       // BONUS : Anti-Doublon
                    addContactToServer(new Contact(name, phone));
                } else {
                    Toast.makeText(this, "Ce numéro existe déjà !", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Remplissez les champs", Toast.LENGTH_SHORT).show();
            }
        });

        // 2. Recherche
        btnSearch.setOnClickListener(v -> {
            String keyword = editSearch.getText().toString().trim();
            if (!keyword.isEmpty()) {
                searchContacts(keyword);
            } else {
                loadContactsFromServer();
            }
        });

        // 3. Charger depuis le téléphone
        btnLoadPhoneContacts.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                readPhoneContacts();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, CONTACT_PERMISSION_CODE);
            }
        });

        // 4. Synchroniser
        btnSyncToServer.setOnClickListener(v -> {
            if (contactList.isEmpty()) {
                Toast.makeText(this, "Aucun contact à synchroniser", Toast.LENGTH_SHORT).show();
                return;
            }
            int addedCount = 0;
            for (Contact contact : contactList) {
                String cleanNum = cleanPhoneNumber(contact.getPhone());
                if (!isDuplicate(cleanNum)) {
                    addContactToServer(new Contact(contact.getName(), cleanNum));
                    addedCount++;
                }
            }
            Toast.makeText(this, "Synchro terminée : " + addedCount + " nouveaux ajouts", Toast.LENGTH_LONG).show();
        });
    }

    // --- BONUS : FONCTIONS UTILES ---

    // Supprime les espaces et les tirets du numéro
    private String cleanPhoneNumber(String phone) {
        return phone.replaceAll("[\\s\\-]", "");
    }

    // Vérifie si le numéro est déjà dans la liste
    private boolean isDuplicate(String phone) {
        for (Contact c : contactList) {
            if (cleanPhoneNumber(c.getPhone()).equals(phone)) {
                return true;
            }
        }
        return false;
    }

    // Affiche ou cache le cercle de chargement
    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    // --- FONCTIONS RESEAU ---

    private void loadContactsFromServer() {
        showLoading(true);
        contactApi.getAllContacts().enqueue(new Callback<List<Contact>>() {
            @Override
            public void onResponse(Call<List<Contact>> call, Response<List<Contact>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    contactList.clear();
                    contactList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<List<Contact>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(MainActivity.this, "Erreur serveur", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addContactToServer(Contact contact) {
        showLoading(true);
        contactApi.insertContact(contact).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    editName.setText("");
                    editPhone.setText("");
                    loadContactsFromServer(); // Recharge pour afficher le nouveau
                }
            }
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                showLoading(false);
            }
        });
    }

    private void searchContacts(String keyword) {
        showLoading(true);
        contactApi.searchContacts(keyword).enqueue(new Callback<List<Contact>>() {
            @Override
            public void onResponse(Call<List<Contact>> call, Response<List<Contact>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    contactList.clear();
                    contactList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    if (contactList.isEmpty()) Toast.makeText(MainActivity.this, "Aucun résultat", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<Contact>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(MainActivity.this, "Erreur recherche", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- FONCTIONS TELEPHONE ---

    @SuppressLint("Range")
    private void readPhoneContacts() {
        contactList.clear();
        Cursor cursor = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                String phone = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
                contactList.add(new Contact(name, phone));
            }
            cursor.close();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Contacts du téléphone chargés", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CONTACT_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                readPhoneContacts();
            } else {
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }
}