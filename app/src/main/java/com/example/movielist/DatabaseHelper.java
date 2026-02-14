package com.example.movielist;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MovieList.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_MOVIES = "movies";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_POSTER = "poster_url";
    private static final String COLUMN_GENRE = "genre";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_PRIORITY = "priority";
    private static final String COLUMN_RATING = "rating";
    private static final String COLUMN_NOTES = "notes";
    private static final String COLUMN_REVIEW = "review";
    private static final String COLUMN_DATE = "date_added";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_MOVIES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT NOT NULL, " +
                    COLUMN_POSTER + " TEXT, " +
                    COLUMN_GENRE + " TEXT, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_PRIORITY + " TEXT, " +
                    COLUMN_RATING + " INTEGER DEFAULT 0, " +
                    COLUMN_NOTES + " TEXT, " +
                    COLUMN_REVIEW + " TEXT, " +
                    COLUMN_DATE + " TEXT" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_MOVIES + " ADD COLUMN " + COLUMN_REVIEW + " TEXT");
        }
    }

    public long addMovie(Movie movie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, movie.getTitle());
        values.put(COLUMN_POSTER, movie.getPosterUrl());
        values.put(COLUMN_GENRE, movie.getGenre());
        values.put(COLUMN_STATUS, movie.getStatus());
        values.put(COLUMN_PRIORITY, movie.getPriority());
        values.put(COLUMN_RATING, movie.getRating());
        values.put(COLUMN_NOTES, movie.getNotes());
        values.put(COLUMN_REVIEW, movie.getReview());
        values.put(COLUMN_DATE, movie.getDateAdded());

        long id = db.insert(TABLE_MOVIES, null, values);
        db.close();
        return id;
    }

    public List<Movie> getAllMovies() {
        List<Movie> movieList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_MOVIES + " ORDER BY " + COLUMN_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Movie movie = new Movie();
                movie.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                movie.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                movie.setPosterUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER)));
                movie.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
                movie.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                movie.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
                movie.setRating(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
                movie.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES)));
                movie.setReview(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW)));
                movie.setDateAdded(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));

                movieList.add(movie);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return movieList;
    }

    public List<Movie> getMoviesByStatus(String status) {
        List<Movie> movieList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_MOVIES +
                " WHERE " + COLUMN_STATUS + " = ? ORDER BY " + COLUMN_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{status});

        if (cursor.moveToFirst()) {
            do {
                Movie movie = new Movie();
                movie.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                movie.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                movie.setPosterUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER)));
                movie.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
                movie.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                movie.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
                movie.setRating(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
                movie.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES)));
                movie.setReview(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW)));
                movie.setDateAdded(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));

                movieList.add(movie);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return movieList;
    }

    public Movie getMovie(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        Movie movie = null;
        if (cursor != null && cursor.moveToFirst()) {
            movie = new Movie();
            movie.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            movie.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
            movie.setPosterUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER)));
            movie.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
            movie.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
            movie.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
            movie.setRating(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RATING)));
            movie.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES)));
            movie.setReview(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REVIEW)));
            movie.setDateAdded(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
            cursor.close();
        }

        db.close();
        return movie;
    }

    public int updateMovie(Movie movie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, movie.getTitle());
        values.put(COLUMN_POSTER, movie.getPosterUrl());
        values.put(COLUMN_GENRE, movie.getGenre());
        values.put(COLUMN_STATUS, movie.getStatus());
        values.put(COLUMN_PRIORITY, movie.getPriority());
        values.put(COLUMN_RATING, movie.getRating());
        values.put(COLUMN_NOTES, movie.getNotes());
        values.put(COLUMN_REVIEW, movie.getReview());
        values.put(COLUMN_DATE, movie.getDateAdded());

        int rowsAffected = db.update(TABLE_MOVIES, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(movie.getId())});
        db.close();
        return rowsAffected;
    }

    public void deleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MOVIES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}