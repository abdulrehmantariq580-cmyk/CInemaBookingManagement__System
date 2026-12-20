package com.cinemabooking.cinemabookingsystem;

public class CinemaRoom {
    private final int id;
    private final String name;
    private final String floorName;
    private final int seatRows;
    private final int seatColumns;

    public CinemaRoom(int id, String name, String floorName, int seatRows, int seatColumns) {
        this.id = id;
        this.name = name;
        this.floorName = floorName;
        this.seatRows = seatRows;
        this.seatColumns = seatColumns;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getFloorName() { return floorName; }
    public int getSeatRows() { return seatRows; }
    public int getSeatColumns() { return seatColumns; }

    @Override
    public String toString() {
        return name + " · " + floorName;
    }
}
