package com.example.movielist;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MovieDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int movieId;
    private Movie currentMovie;

    private ImageView posterImageView;
    private FrameLayout posterContainer;
    private TextView movieTitle, movieGenre, statusBadge, userNotes, dateAdded;
    private EditText reviewEditText;
    private Button deleteButton, editButton;

    private ImageView[] stars = new ImageView[5];
    private int currentRating = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        dbHelper = new DatabaseHelper(this);
        movieId = getIntent().getIntExtra("MOVIE_ID", -1);

        if (movieId == -1) {
            Toast.makeText(this, "Ошибка: фильм не найден", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupStars();
        loadMovieData();

        deleteButton.setOnClickListener(v -> showDeleteDialog());
        editButton.setOnClickListener(v -> openEditMode());
    }

    private void initViews() {
        posterImageView = findViewById(R.id.posterImageView);
        posterContainer = findViewById(R.id.posterContainer);
        movieTitle = findViewById(R.id.movieTitle);
        movieGenre = findViewById(R.id.movieGenre);
        statusBadge = findViewById(R.id.statusBadge);
        userNotes = findViewById(R.id.userNotes);
        dateAdded = findViewById(R.id.dateAdded);
        reviewEditText = findViewById(R.id.reviewEditText);
        deleteButton = findViewById(R.id.deleteButton);
        editButton = findViewById(R.id.editButton);

        stars[0] = findViewById(R.id.star1);
        stars[1] = findViewById(R.id.star2);
        stars[2] = findViewById(R.id.star3);
        stars[3] = findViewById(R.id.star4);
        stars[4] = findViewById(R.id.star5);
    }

    private void setupStars() {
        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i;
            stars[i].setOnClickListener(v -> {
                setRating(starIndex + 1);
                saveRatingAndReview();
            });
        }
    }

    private void setRating(int rating) {
        currentRating = rating;
        for (int i = 0; i < stars.length; i++) {
            if (i < rating) {
                stars[i].setImageResource(android.R.drawable.star_big_on);
            } else {
                stars[i].setImageResource(android.R.drawable.star_big_off);
            }
        }
    }

    private void loadMovieData() {
        currentMovie = dbHelper.getMovie(movieId);
        if (currentMovie == null) {
            Toast.makeText(this, "Фильм не найден", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        movieTitle.setText(currentMovie.getTitle());
        movieGenre.setText("Жанр: " + currentMovie.getGenre());
        statusBadge.setText(currentMovie.getStatus());

        switch (currentMovie.getStatus()) {
            case "К просмотру":
                statusBadge.setBackgroundResource(R.drawable.status_to_watch);
                statusBadge.setTextColor(getResources().getColor(android.R.color.black));
                break;
            case "В процессе":
                statusBadge.setBackgroundResource(R.drawable.status_watching);
                statusBadge.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case "Просмотрено":
                statusBadge.setBackgroundResource(R.drawable.status_watched);
                statusBadge.setTextColor(getResources().getColor(android.R.color.white));
                break;
        }

        if (currentMovie.getNotes() != null && !currentMovie.getNotes().isEmpty()) {
            userNotes.setText(currentMovie.getNotes());
        } else {
            userNotes.setText("Нет заметок");
        }

        dateAdded.setText("Дата добавления: " + currentMovie.getDateAdded());

        if (currentMovie.getPosterUrl() != null && !currentMovie.getPosterUrl().isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(currentMovie.getPosterUrl(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                posterImageView.setImageBitmap(decodedByte);
                posterImageView.setClipToOutline(true);
            } catch (Exception e) {
                e.printStackTrace();
                posterImageView.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            posterImageView.setImageResource(R.drawable.ic_launcher_background);
        }

        setRating(currentMovie.getRating());

        if (currentMovie.getReview() != null && !currentMovie.getReview().isEmpty()) {
            reviewEditText.setText(currentMovie.getReview());
        } else {
            reviewEditText.setText("");
        }
    }

    private void saveRatingAndReview() {

        String review = reviewEditText.getText().toString().trim();
        currentMovie.setRating(currentRating);
        currentMovie.setReview(review);
        dbHelper.updateMovie(currentMovie);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveRatingAndReview();
    }

    private void openEditMode() {
        Intent intent = new Intent(MovieDetailsActivity.this, AddEditMovieActivity.class);
        intent.putExtra("MOVIE_ID", movieId);
        startActivity(intent);
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Удалить фильм?")
                .setMessage("Вы уверены, что хотите удалить \"" + currentMovie.getTitle() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    dbHelper.deleteMovie(movieId);
                    Toast.makeText(this, "Фильм удален", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMovieData();
    }
}