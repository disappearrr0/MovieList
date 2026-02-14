package com.example.movielist;

public class Movie {
    private int id;
    private String title;
    private String posterUrl;
    private String genre;
    private String status;
    private String priority;
    private int rating;
    private String notes;
    private String review;
    private String dateAdded;

    public Movie() {
    }

    public Movie(int id, String title, String posterUrl, String genre, String status,
                 String priority, int rating, String notes, String review, String dateAdded) {
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.genre = genre;
        this.status = status;
        this.priority = priority;
        this.rating = rating;
        this.notes = notes;
        this.review = review;
        this.dateAdded = dateAdded;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public String getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(String dateAdded) {
        this.dateAdded = dateAdded;
    }
}