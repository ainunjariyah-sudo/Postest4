package com.ainun170.postest4;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MyActivity extends AppCompatActivity {

    EditText etNama, etNIK, etKabupaten, etKecamatan, etDesa, etRT, etRW;
    RadioGroup rgGender;
    Spinner spStatus;
    Button btnSimpan, btnReset;
    TextView tvOutput;

    ArrayList<String> dataList = new ArrayList<>();
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Pastikan layout XML sesuai

        // Inisialisasi komponen UI
        etNama = findViewById(R.id.etNama);
        etNIK = findViewById(R.id.etNIK);
        etKabupaten = findViewById(R.id.etKabupaten);
        etKecamatan = findViewById(R.id.etKecamatan);
        etDesa = findViewById(R.id.etDesa);
        etRT = findViewById(R.id.etRT);
        etRW = findViewById(R.id.etRW);
        rgGender = findViewById(R.id.rgGender);
        spStatus = findViewById(R.id.spStatus);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnReset = findViewById(R.id.btnReset);
        tvOutput = findViewById(R.id.tvOutput);

        // SharedPreferences untuk menyimpan data
        sharedPreferences = getSharedPreferences("DataWarga", MODE_PRIVATE);

        // Spinner Status Pernikahan
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Belum Menikah", "Menikah", "Cerai Hidup", "Cerai Mati"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        // Load data yang tersimpan
        loadData();

        // Aksi tombol
        btnSimpan.setOnClickListener(v -> simpanData());
        btnReset.setOnClickListener(v -> resetData());
    }

    void simpanData() {
        // Ambil data dari form
        String nama = etNama.getText().toString().trim();
        String nik = etNIK.getText().toString().trim();
        String kabupaten = etKabupaten.getText().toString().trim();
        String kecamatan = etKecamatan.getText().toString().trim();
        String desa = etDesa.getText().toString().trim();
        String rt = etRT.getText().toString().trim();
        String rw = etRW.getText().toString().trim();

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Pilih jenis kelamin!", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedGender = findViewById(selectedGenderId);
        String gender = selectedGender.getText().toString();
        String status = spStatus.getSelectedItem().toString();

        // Validasi input wajib
        if (nama.isEmpty() || nik.isEmpty()) {
            Toast.makeText(this, "Nama dan NIK wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Format data agar tampil seperti contoh di gambar
        String data = nama + " (" + gender + ") - " + status + "\n"
                + "NIK: " + nik + "\n"
                + "Alamat: RT " + rt + "/RW " + rw + ", " + desa + ", "
                + kecamatan + ", " + kabupaten;

        // Simpan ke list dan SharedPreferences
        dataList.add(data);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet("listData", new HashSet<>(dataList));
        editor.apply();

        tampilkanData();
        Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show();
        resetForm();
    }

    void loadData() {
        Set<String> savedData = sharedPreferences.getStringSet("listData", null);
        if (savedData != null) {
            dataList = new ArrayList<>(savedData);
            tampilkanData();
        } else {
            tvOutput.setText("Daftar Warga Negara:\nBelum ada data warga yang tersimpan.");
        }
    }

    void tampilkanData() {
        StringBuilder sb = new StringBuilder("Daftar Warga Negara:\n");
        int i = 1;
        for (String s : dataList) {
            sb.append(i++).append(". ").append(s).append("\n\n");
        }
        tvOutput.setText(sb.toString());
    }

    void resetForm() {
        etNama.setText("");
        etNIK.setText("");
        etKabupaten.setText("");
        etKecamatan.setText("");
        etDesa.setText("");
        etRT.setText("");
        etRW.setText("");
        rgGender.clearCheck();
        spStatus.setSelection(0);
    }

    void resetData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        dataList.clear();
        tvOutput.setText("Daftar Warga Negara:\nBelum ada data warga yang tersimpan.");
        Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show();
    }
}
