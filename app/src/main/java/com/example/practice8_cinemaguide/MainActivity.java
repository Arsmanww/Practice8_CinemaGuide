package com.example.practice8_cinemaguide;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.practice8_cinemaguide.databinding.ActivityMainBinding;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/plain"),
                    this::writeSchedule);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.about.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        binding.btnShare.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, schedule());
            startActivity(Intent.createChooser(intent, getString(R.string.share)));
        });

        binding.btnExport.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.export)
                .setMessage(R.string.confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) ->
                        exportLauncher.launch(getString(R.string.filename)))
                .show());
    }

    private String schedule() {
        return getString(R.string.today)
                + entry(R.string.movie_1, R.string.genre_1, R.string.times_1)
                + entry(R.string.movie_2, R.string.genre_2, R.string.times_2)
                + entry(R.string.movie_3, R.string.genre_3, R.string.times_3);
    }

    private String entry(int title, int genre, int times) {
        return getString(R.string.entry, getString(title), getString(genre), getString(times));
    }

    private void writeSchedule(Uri uri) {
        if (uri == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IOException();
            out.write(schedule().getBytes(StandardCharsets.UTF_8));
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, R.string.error, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
    }
}
