package com.example.movielist;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private Context context;
    private List<Movie> movieList;
    private List<Movie> movieListFull;
    private OnMovieClickListener listener;

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    public MovieAdapter(Context context, List<Movie> movieList, OnMovieClickListener listener) {
        this.context = context;
        this.movieList = movieList;
        this.movieListFull = new ArrayList<>(movieList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.titleTextView.setText(movie.getTitle());
        holder.genreTextView.setText(movie.getGenre());

        if (movie.getPosterUrl() != null && !movie.getPosterUrl().isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(movie.getPosterUrl(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.posterImageView.setImageBitmap(decodedByte);
            } catch (Exception e) {
                holder.posterImageView.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            holder.posterImageView.setImageResource(R.drawable.ic_launcher_background);
        }

        holder.statusTextView.setText(movie.getStatus());
        switch (movie.getStatus()) {
            case "К просмотру":
                holder.statusTextView.setBackgroundResource(R.drawable.status_to_watch);
                break;
            case "В процессе":
                holder.statusTextView.setBackgroundResource(R.drawable.status_watching);
                break;
            case "Просмотрено":
                holder.statusTextView.setBackgroundResource(R.drawable.status_watched);
                break;
        }

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMovieClick(movie);
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void filterByStatus(String status) {
        movieList.clear();
        if (status.equals("Все")) {
            movieList.addAll(movieListFull);
        } else {
            for (Movie movie : movieListFull) {
                if (movie.getStatus().equals(status)) {
                    movieList.add(movie);
                }
            }
        }
        notifyDataSetChanged();
    }


    public void updateList(List<Movie> newList) {
        movieListFull.clear();
        movieListFull.addAll(newList);
        movieList.clear();
        movieList.addAll(newList);
        notifyDataSetChanged();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView posterImageView;
        TextView titleTextView;
        TextView genreTextView;
        TextView statusTextView;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.movieCardView);
            posterImageView = itemView.findViewById(R.id.posterImageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            genreTextView = itemView.findViewById(R.id.genreTextView);
            statusTextView = itemView.findViewById(R.id.statusTextView);
        }
    }
}