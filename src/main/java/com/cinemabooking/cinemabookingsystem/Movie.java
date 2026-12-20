package com.cinemabooking.cinemabookingsystem;

import java.time.LocalDate;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private int durationMinutes;
    private String showTime;
    private LocalDate showDate;
    private double ticketPrice;
    private String trailerUrl;
    private int roomId;
    private String posterPath;

    public Movie(String title, String genre, int durationMinutes, String showTime, double ticketPrice) {
        this(0, title, genre, durationMinutes, showTime, LocalDate.now(), ticketPrice, "");
    }

    public Movie(int id, String title, String genre, int durationMinutes, String showTime, double ticketPrice) {
        this(id, title, genre, durationMinutes, showTime, LocalDate.now(), ticketPrice, "");
    }

    public Movie(int id, String title, String genre, int durationMinutes, String showTime,
            LocalDate showDate, double ticketPrice, String trailerUrl) {
        this(id, title, genre, durationMinutes, showTime, showDate, ticketPrice, trailerUrl, 1);
    }

    public Movie(int id, String title, String genre, int durationMinutes, String showTime,
            LocalDate showDate, double ticketPrice, String trailerUrl, int roomId) {
        this(id, title, genre, durationMinutes, showTime, showDate, ticketPrice, trailerUrl, roomId, null);
    }

    public Movie(int id, String title, String genre, int durationMinutes, String showTime,
            LocalDate showDate, double ticketPrice, String trailerUrl, int roomId, String posterPath) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.showTime = showTime;
        this.showDate = showDate;
        this.ticketPrice = ticketPrice;
        this.trailerUrl = trailerUrl;
        this.roomId = roomId;
        this.posterPath = posterPath;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getShowTime() { return showTime; }
    public LocalDate getShowDate() { return showDate; }
    public double getTicketPrice() { return ticketPrice; }
    public String getTrailerUrl() { return trailerUrl; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public String getPosterPath() { return posterPath; }

    @Override
    public String toString() {
        return title + " (" + showTime + ") - Rs " + ticketPrice;
    }
}