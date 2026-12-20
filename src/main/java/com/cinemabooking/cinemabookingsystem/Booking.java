package com.cinemabooking.cinemabookingsystem;

import java.util.ArrayList;

public class Booking {
    private static int idCounter = 1000;
    private String bookingID;
    private Movie movie;
    private ArrayList<String> selectedSeats;
    private double totalAmount;
    private boolean isPaid;

    public Booking(Movie movie, ArrayList<String> selectedSeats) {
        this("TX" + (++idCounter), movie, selectedSeats);
    }

    public Booking(String bookingID, Movie movie, ArrayList<String> selectedSeats) {
        this.bookingID = bookingID;
        this.movie = movie;
        this.selectedSeats = selectedSeats;
        this.totalAmount = movie.getTicketPrice() * selectedSeats.size();
        this.isPaid = false;
    }

    public String getBookingID() { return bookingID; }
    public Movie getMovie() { return movie; }
    public ArrayList<String> getSelectedSeats() { return selectedSeats; }
    public double getTotalAmount() { return totalAmount; }
    public boolean isPaid() { return isPaid; }

    public void setPaid(boolean paid) { this.isPaid = paid; }
}