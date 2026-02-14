package com.example.movielist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private RecyclerView recyclerView;
    private MovieAdapter movieAdapter;
    private DatabaseHelper dbHelper;
    private FloatingActionButton fabAdd;

    private TextView filterToWatch, filterWatching, filterWatched;
    private String currentFilter = "К просмотру";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        initViews();

        loadMovies();

        setupFilters();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditMovieActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        fabAdd = findViewById(R.id.fabAdd);

        filterToWatch = findViewById(R.id.filterAll);
        filterWatching = findViewById(R.id.filterWatching);
        filterWatched = findViewById(R.id.filterWatched);
    }

    private void loadMovies() {
        List<Movie> movies = dbHelper.getMoviesByStatus(currentFilter);
        movieAdapter = new MovieAdapter(this, movies, this);
        recyclerView.setAdapter(movieAdapter);
    }

    private void setupFilters() {
        updateFilterSelection(filterToWatch);

        filterToWatch.setOnClickListener(v -> {
            currentFilter = "К просмотру";
            updateFilterSelection(filterToWatch);
            loadMovies();
        });

        filterWatching.setOnClickListener(v -> {
            currentFilter = "В процессе";
            updateFilterSelection(filterWatching);
            loadMovies();
        });

        filterWatched.setOnClickListener(v -> {
            currentFilter = "Просмотрено";
            updateFilterSelection(filterWatched);
            loadMovies();
        });
    }

    private void updateFilterSelection(TextView selectedFilter) {
        filterToWatch.setBackgroundResource(R.drawable.filter_unselected);
        filterWatching.setBackgroundResource(R.drawable.filter_unselected);
        filterWatched.setBackgroundResource(R.drawable.filter_unselected);

        filterToWatch.setTextColor(getResources().getColor(android.R.color.black));
        filterWatching.setTextColor(getResources().getColor(android.R.color.black));
        filterWatched.setTextColor(getResources().getColor(android.R.color.black));

        if (selectedFilter == filterToWatch) {
            selectedFilter.setBackgroundResource(R.drawable.filter_selected_gray);
        } else if (selectedFilter == filterWatching) {
            selectedFilter.setBackgroundResource(R.drawable.filter_selected_blue);
        } else if (selectedFilter == filterWatched) {
            selectedFilter.setBackgroundResource(R.drawable.filter_selected_green);
        }
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(MainActivity.this, MovieDetailsActivity.class);
        intent.putExtra("MOVIE_ID", movie.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMovies();
    }
}