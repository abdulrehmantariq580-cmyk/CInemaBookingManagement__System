package com.cinemabooking.cinemabookingsystem;

public class CinemaHall {
    private int rows;
    private int cols;
    private boolean[][] seats; // true if booked, false if available

    public CinemaHall(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.seats = new boolean[rows][cols];
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    public boolean isSeatBooked(int row, int col) {
        return seats[row][col];
    }

    public boolean bookSeat(int row, int col) {
        if (!seats[row][col]) {
            seats[row][col] = true;
            return true;
        }
        return false;
    }

    public void resetSeats() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                seats[i][j] = false;
            }
        }
    }
}