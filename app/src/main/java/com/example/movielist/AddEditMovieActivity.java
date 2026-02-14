package com.example.movielist;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEditMovieActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private EditText titleEditText, notesEditText;
    private Spinner genreSpinner, statusSpinner;
    private Button cancelButton, saveButton;
    private TextView titleHeader, posterPlaceholder;
    private FrameLayout posterContainer;
    private ImageView posterImageView;

    private DatabaseHelper dbHelper;
    private boolean isEditMode = false;
    private int movieId = -1;
    private String posterBase64 = null;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_movie);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupImagePicker();
        setupSpinners();

        checkEditMode();

        cancelButton.setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveMovie());

        posterContainer.setOnClickListener(v -> checkPermissionAndOpenGallery());
    }

    private void initViews() {
        titleHeader = findViewById(R.id.titleHeader);
        titleEditText = findViewById(R.id.titleEditText);
        notesEditText = findViewById(R.id.notesEditText);
        genreSpinner = findViewById(R.id.genreSpinner);
        statusSpinner = findViewById(R.id.statusSpinner);
        cancelButton = findViewById(R.id.cancelButton);
        saveButton = findViewById(R.id.saveButton);
        posterContainer = findViewById(R.id.posterContainer);
        posterImageView = findViewById(R.id.posterImageView);
        posterPlaceholder = findViewById(R.id.posterPlaceholder);
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            loadImageFromUri(imageUri);
                        }
                    }
                }
        );
    }

    private void checkPermissionAndOpenGallery() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{permission},
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Разрешение на доступ к галерее отклонено", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void loadImageFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            Bitmap resizedBitmap = resizeBitmap(bitmap, 800, 1200);

            posterBase64 = bitmapToBase64(resizedBitmap);

            posterImageView.setImageBitmap(resizedBitmap);
            posterImageView.setVisibility(View.VISIBLE);
            posterImageView.setClipToOutline(true);
            posterPlaceholder.setVisibility(View.GONE);

            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float ratioBitmap = (float) width / (float) height;
        float ratioMax = (float) maxWidth / (float) maxHeight;

        int finalWidth = maxWidth;
        int finalHeight = maxHeight;

        if (ratioMax > ratioBitmap) {
            finalWidth = (int) ((float) maxHeight * ratioBitmap);
        } else {
            finalHeight = (int) ((float) maxWidth / ratioBitmap);
        }

        return Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true);
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    private void setupSpinners() {

        String[] genres = {
                "Выберите жанр",
                "Триллер",
                "Хоррор",
                "Боевик",
                "Комедия",
                "Драма",
                "Фантастика",
                "Детектив",
                "Мелодрама",
                "Приключения"
        };
        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genres
        );
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genreSpinner.setAdapter(genreAdapter);


        String[] statuses = {
                "Выберите статус",
                "К просмотру",
                "В процессе",
                "Просмотрено"
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(statusAdapter);
    }

    private void checkEditMode() {
        movieId = getIntent().getIntExtra("MOVIE_ID", -1);

        if (movieId != -1) {
            isEditMode = true;
            titleHeader.setText("Редактировать фильм");
            loadMovieData();
        }
    }

    private void loadMovieData() {
        Movie movie = dbHelper.getMovie(movieId);
        if (movie != null) {
            titleEditText.setText(movie.getTitle());
            notesEditText.setText(movie.getNotes());

            if (movie.getPosterUrl() != null && !movie.getPosterUrl().isEmpty()) {
                posterBase64 = movie.getPosterUrl();
                try {
                    byte[] decodedString = Base64.decode(posterBase64, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    posterImageView.setImageBitmap(decodedByte);
                    posterImageView.setVisibility(View.VISIBLE);
                    posterPlaceholder.setVisibility(View.GONE);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            String[] genres = {
                    "Выберите жанр", "Триллер", "Хоррор", "Боевик", "Комедия",
                    "Драма", "Фантастика", "Детектив", "Мелодрама", "Приключения"
            };
            for (int i = 0; i < genres.length; i++) {
                if (genres[i].equals(movie.getGenre())) {
                    genreSpinner.setSelection(i);
                    break;
                }
            }

            String[] statuses = {"Выберите статус", "К просмотру", "В процессе", "Просмотрено"};
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equals(movie.getStatus())) {
                    statusSpinner.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveMovie() {
        String title = titleEditText.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Введите название фильма", Toast.LENGTH_SHORT).show();
            return;
        }

        String genre = genreSpinner.getSelectedItem().toString();
        if (genre.equals("Выберите жанр")) {
            Toast.makeText(this, "Выберите жанр", Toast.LENGTH_SHORT).show();
            return;
        }

        String status = statusSpinner.getSelectedItem().toString();
        if (status.equals("Выберите статус")) {
            Toast.makeText(this, "Выберите статус", Toast.LENGTH_SHORT).show();
            return;
        }

        String notes = notesEditText.getText().toString().trim();

        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setStatus(status);
        movie.setNotes(notes);
        movie.setPosterUrl(posterBase64);
        movie.setPriority("средний");
        movie.setRating(0);

        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
        movie.setDateAdded(date);

        if (isEditMode) {
            movie.setId(movieId);

            if (posterBase64 == null) {
                Movie oldMovie = dbHelper.getMovie(movieId);
                if (oldMovie != null) {
                    movie.setPosterUrl(oldMovie.getPosterUrl());
                }
            }
            dbHelper.updateMovie(movie);
            Toast.makeText(this, "Фильм обновлен", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.addMovie(movie);
            Toast.makeText(this, "Фильм добавлен", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}