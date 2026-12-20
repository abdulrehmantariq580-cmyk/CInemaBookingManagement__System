package com.cinemabooking.cinemabookingsystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DATABASE_DIRECTORY = "data";
    private static final String DATABASE_FILENAME = "cinebook.db";

    public static Path getDatabasePath() {
        return Paths.get(System.getProperty("user.dir"), DATABASE_DIRECTORY, DATABASE_FILENAME).toAbsolutePath();
    }

    public static Connection getConnection() throws SQLException {
        try {
            Path databasePath = getDatabasePath();
            Files.createDirectories(databasePath.getParent());
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databasePath);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA busy_timeout = 5000");
            }
            return connection;
        } catch (java.io.IOException ex) {
            throw new SQLException("Could not create the local database folder.", ex);
        }
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(
                "CREATE TABLE IF NOT EXISTS CinemaRooms (" +
                "room_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "room_name TEXT NOT NULL UNIQUE, " +
                "floor_name TEXT NOT NULL, " +
                "seat_rows INTEGER NOT NULL CHECK (seat_rows BETWEEN 1 AND 26), " +
                "seat_columns INTEGER NOT NULL CHECK (seat_columns BETWEEN 1 AND 30))"
            );
            seedDefaultRooms(connection);

            statement.execute(
                "CREATE TABLE IF NOT EXISTS Movies (" +
                "movie_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, genre TEXT NOT NULL, duration_minutes INTEGER NOT NULL, " +
                "show_time TEXT NOT NULL, show_date TEXT NOT NULL, ticket_price REAL NOT NULL, " +
                "trailer_url TEXT, room_id INTEGER, poster_path TEXT, " +
                "FOREIGN KEY (room_id) REFERENCES CinemaRooms(room_id))"
            );
            addColumnIfMissing(connection, "Movies", "room_id", "INTEGER");
            addColumnIfMissing(connection, "Movies", "poster_path", "TEXT");
            statement.execute(
                "UPDATE Movies SET room_id = ((movie_id - 1) % 4) + 1 WHERE room_id IS NULL"
            );

            statement.execute(
                "CREATE TABLE IF NOT EXISTS Bookings (" +
                "booking_id TEXT PRIMARY KEY, movie_id INTEGER NOT NULL, " +
                "total_amount REAL NOT NULL, is_paid INTEGER NOT NULL DEFAULT 0, " +
                "booking_time TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (movie_id) REFERENCES Movies(movie_id))"
            );
            statement.execute(
                "CREATE TABLE IF NOT EXISTS BookedSeats (" +
                "seat_id INTEGER PRIMARY KEY AUTOINCREMENT, booking_id TEXT NOT NULL, " +
                "movie_id INTEGER NOT NULL, seat_label TEXT NOT NULL, " +
                "FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id) ON DELETE CASCADE, " +
                "FOREIGN KEY (movie_id) REFERENCES Movies(movie_id), " +
                "UNIQUE (movie_id, seat_label))"
            );
            removeUnbookedDefaultMovieDuplicates(connection);
            seedDefaultMovies(connection);
        }
    }

    private static void removeUnbookedDefaultMovieDuplicates(Connection connection) throws SQLException {
        String findIds =
            "SELECT movie_id FROM Movies WHERE title = ? COLLATE NOCASE AND genre = ? " +
            "AND duration_minutes = ? AND show_time = ? AND ticket_price = ? " +
            "AND COALESCE(trailer_url, '') = COALESCE(?, '') AND room_id = ? ORDER BY movie_id";
        String hasBookings = "SELECT 1 FROM Bookings WHERE movie_id = ? LIMIT 1";
        String hasSeats = "SELECT 1 FROM BookedSeats WHERE movie_id = ? LIMIT 1";
        String deleteMovie = "DELETE FROM Movies WHERE movie_id = ?";

        boolean originalAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (PreparedStatement find = connection.prepareStatement(findIds);
             PreparedStatement bookingCheck = connection.prepareStatement(hasBookings);
             PreparedStatement seatCheck = connection.prepareStatement(hasSeats);
             PreparedStatement delete = connection.prepareStatement(deleteMovie)) {
            for (Movie defaultMovie : getDefaultMovieList()) {
                find.setString(1, defaultMovie.getTitle());
                find.setString(2, defaultMovie.getGenre());
                find.setInt(3, defaultMovie.getDurationMinutes());
                find.setString(4, defaultMovie.getShowTime());
                find.setDouble(5, defaultMovie.getTicketPrice());
                find.setString(6, defaultMovie.getTrailerUrl());
                find.setInt(7, defaultMovie.getRoomId());
                List<Integer> movieIds = new ArrayList<>();
                try (ResultSet results = find.executeQuery()) {
                    while (results.next()) {
                        movieIds.add(results.getInt("movie_id"));
                    }
                }

                for (int i = 1; i < movieIds.size(); i++) {
                    int duplicateId = movieIds.get(i);
                    bookingCheck.setInt(1, duplicateId);
                    seatCheck.setInt(1, duplicateId);
                    boolean hasBooking;
                    boolean hasBookedSeat;
                    try (ResultSet results = bookingCheck.executeQuery()) {
                        hasBooking = results.next();
                    }
                    try (ResultSet results = seatCheck.executeQuery()) {
                        hasBookedSeat = results.next();
                    }
                    if (!hasBooking && !hasBookedSeat) {
                        delete.setInt(1, duplicateId);
                        delete.addBatch();
                    }
                }
            }
            delete.executeBatch();
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    private static void addColumnIfMissing(Connection connection, String table, String column, String type)
            throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet columns = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (columns.next()) {
                if (column.equalsIgnoreCase(columns.getString("name"))) {
                    return;
                }
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
        }
    }

    private static void seedDefaultRooms(Connection connection) throws SQLException {
        String sql = "INSERT OR IGNORE INTO CinemaRooms (room_name, floor_name, seat_rows, seat_columns) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (CinemaRoom room : getDefaultRooms()) {
                statement.setString(1, room.getName());
                statement.setString(2, room.getFloorName());
                statement.setInt(3, room.getSeatRows());
                statement.setInt(4, room.getSeatColumns());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public static List<CinemaRoom> getDefaultRooms() {
        List<CinemaRoom> rooms = new ArrayList<>();
        rooms.add(new CinemaRoom(1, "Screen 1", "Ground Floor", 5, 6));
        rooms.add(new CinemaRoom(2, "Screen 2", "Ground Floor", 5, 6));
        rooms.add(new CinemaRoom(3, "Screen 3", "First Floor", 5, 6));
        rooms.add(new CinemaRoom(4, "Screen 4", "First Floor", 5, 6));
        return rooms;
    }

    public static List<CinemaRoom> loadRooms() throws SQLException {
        List<CinemaRoom> rooms = new ArrayList<>();
        String sql = "SELECT room_id, room_name, floor_name, seat_rows, seat_columns " +
                     "FROM CinemaRooms ORDER BY floor_name, room_name";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                rooms.add(new CinemaRoom(
                    results.getInt("room_id"),
                    results.getString("room_name"),
                    results.getString("floor_name"),
                    results.getInt("seat_rows"),
                    results.getInt("seat_columns")
                ));
            }
        }
        return rooms;
    }

    public static void createRoom(String name, String floorName, int rows, int columns) throws SQLException {
        validateRoomDetails(name, floorName, rows, columns);
        String sql = "INSERT INTO CinemaRooms (room_name, floor_name, seat_rows, seat_columns) VALUES (?, ?, ?, ?)";
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, floorName.trim());
            statement.setInt(3, rows);
            statement.setInt(4, columns);
            statement.executeUpdate();
        }
    }

    public static void updateRoom(CinemaRoom room, String name, String floorName, int rows, int columns)
            throws SQLException {
        validateRoomDetails(name, floorName, rows, columns);
        String sql = "UPDATE CinemaRooms SET room_name = ?, floor_name = ?, seat_rows = ?, seat_columns = ? WHERE room_id = ?";
        try (Connection connection = getConnection()) {
            ensureBookedSeatsFit(connection, "m.room_id", room.getId(), rows, columns);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, name.trim());
                statement.setString(2, floorName.trim());
                statement.setInt(3, rows);
                statement.setInt(4, columns);
                statement.setInt(5, room.getId());
                if (statement.executeUpdate() == 0) {
                    throw new SQLException("The selected cinema room no longer exists.");
                }
            }
        }
    }

    public static void assignMovieToRoom(int movieId, int roomId) throws SQLException {
        try (Connection connection = getConnection()) {
            int rows;
            int columns;
            try (PreparedStatement query = connection.prepareStatement(
                    "SELECT seat_rows, seat_columns FROM CinemaRooms WHERE room_id = ?")) {
                query.setInt(1, roomId);
                try (ResultSet results = query.executeQuery()) {
                    if (!results.next()) {
                        throw new SQLException("The selected cinema room no longer exists.");
                    }
                    rows = results.getInt("seat_rows");
                    columns = results.getInt("seat_columns");
                }
            }

            ensureBookedSeatsFit(connection, "m.movie_id", movieId, rows, columns);
            String conflictSql =
                "SELECT COUNT(*) FROM Movies target " +
                "JOIN Movies scheduled ON scheduled.room_id = ? " +
                "AND scheduled.show_date = target.show_date " +
                "AND scheduled.show_time = target.show_time " +
                "AND scheduled.movie_id <> target.movie_id " +
                "WHERE target.movie_id = ?";
            try (PreparedStatement query = connection.prepareStatement(conflictSql)) {
                query.setInt(1, roomId);
                query.setInt(2, movieId);
                try (ResultSet results = query.executeQuery()) {
                    if (results.next() && results.getInt(1) > 0) {
                        throw new SQLException("Another movie is already scheduled in this room at the same date and time.");
                    }
                }
            }

            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE Movies SET room_id = ? WHERE movie_id = ?")) {
                update.setInt(1, roomId);
                update.setInt(2, movieId);
                if (update.executeUpdate() == 0) {
                    throw new SQLException("The selected movie no longer exists.");
                }
            }
        }
    }

    private static void ensureBookedSeatsFit(Connection connection, String targetColumn, int targetId,
            int rows, int columns) throws SQLException {
        String sql = "SELECT bs.seat_label FROM BookedSeats bs " +
                     "JOIN Movies m ON m.movie_id = bs.movie_id WHERE " + targetColumn + " = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, targetId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    String seat = results.getString("seat_label");
                    if (seat == null || seat.length() < 2) {
                        throw new SQLException("A saved booking contains an invalid seat label; layout was not changed.");
                    }
                    int row = Character.toUpperCase(seat.charAt(0)) - 'A';
                    int column;
                    try {
                        column = Integer.parseInt(seat.substring(1));
                    } catch (NumberFormatException ex) {
                        throw new SQLException("A saved booking contains an invalid seat label; layout was not changed.", ex);
                    }
                    if (row < 0 || row >= rows || column < 1 || column > columns) {
                        throw new SQLException("The new layout would remove seats used by existing bookings.");
                    }
                }
            }
        }
    }

    private static void validateRoomDetails(String name, String floorName, int rows, int columns) throws SQLException {
        if (name == null || name.trim().isEmpty() || floorName == null || floorName.trim().isEmpty()) {
            throw new SQLException("Enter both a room name and floor name.");
        }
        if (rows < 1 || rows > 26 || columns < 1 || columns > 30) {
            throw new SQLException("Room layouts support 1-26 rows and 1-30 columns.");
        }
    }

    public static ArrayList<Movie> getDefaultMovieList() {
        ArrayList<Movie> movies = new ArrayList<>();
        LocalDate date = LocalDate.now();
        movies.add(new Movie(0, "Avengers: Endgame", "Sci-Fi", 180, "03:00 PM", date, 3000, "https://www.youtube.com/watch?v=TcMBFSGVi1c"));
        movies.add(new Movie(0, "Inception", "Thriller", 148, "06:30 PM", date, 2550, "https://www.youtube.com/watch?v=YoHD9XEInc0"));
        movies.add(new Movie(0, "Interstellar", "Sci-Fi", 169, "09:30 PM", date, 2400, "https://www.youtube.com/watch?v=zSWdZVtXT7E"));
        movies.add(new Movie(0, "The Dark Knight", "Action", 152, "01:00 PM", date, 2200, "https://www.youtube.com/watch?v=kmJLuwP3MbY"));
        movies.add(new Movie(0, "Oppenheimer", "Drama", 180, "04:15 PM", date, 2800, "https://www.youtube.com/watch?v=bK6ldnjE3Y0"));
        movies.add(new Movie(0, "Dune: Part Two", "Sci-Fi", 166, "07:00 PM", date, 2900, "https://www.youtube.com/watch?v=U2Qp5pL3ovA"));
        movies.add(new Movie(0, "Spider-Man: No Way Home", "Action", 148, "02:30 PM", date, 2600, "https://www.youtube.com/watch?v=JfVOs4VSpmA"));
        movies.add(new Movie(0, "Avatar: The Way of Water", "Sci-Fi", 192, "05:00 PM", date, 3100, "https://www.youtube.com/watch?v=d9MyW72ELq0"));
        movies.add(new Movie(0, "Joker", "Thriller", 122, "08:45 PM", date, 2100, "https://www.youtube.com/watch?v=xRjvmVaFHkk"));
        movies.add(new Movie(0, "Gladiator II", "Action", 148, "03:30 PM", date, 2700, "https://www.youtube.com/watch?v=70LcDk0Tkw4"));
        movies.add(new Movie(0, "Top Gun: Maverick", "Action", 130, "06:00 PM", date, 2500, "https://www.youtube.com/watch?v=qSqVVswa420"));
        movies.add(new Movie(0, "John Wick: Chapter 4", "Action", 169, "10:00 PM", date, 2450, "https://www.youtube.com/watch?v=qEVUtrk8_B4"));
        movies.add(new Movie(0, "The Batman", "Thriller", 176, "08:00 PM", date, 2350, "https://www.youtube.com/watch?v=mqqft2x_Aa4"));
        movies.add(new Movie(0, "Kung Fu Panda 4", "Animation", 94, "12:00 PM", date, 1600, "https://www.youtube.com/watch?v=GXyyhfYIwTc"));
        movies.add(new Movie(0, "Inside Out 2", "Animation", 96, "01:45 PM", date, 1650, "https://www.youtube.com/watch?v=N16f2dG5YFE"));
        movies.add(new Movie(0, "The Matrix", "Sci-Fi", 136, "09:00 PM", date, 2000, "https://www.youtube.com/watch?v=D4eJx-0g3Do"));
        movies.add(new Movie(0, "The Shawshank Redemption", "Drama", 142, "04:00 PM", date, 1900, "https://www.youtube.com/watch?v=PLl99DlL6b4"));
        movies.add(new Movie(0, "Parasite", "Thriller", 132, "07:30 PM", date, 2150, "https://www.youtube.com/watch?v=isOGD_7hNIY"));
        movies.add(new Movie(0, "Mission: Impossible - Dead Reckoning", "Action", 163, "05:30 PM", date, 2650, "https://www.youtube.com/watch?v=avz06PDqDbM"));
        movies.add(new Movie(0, "The Legend of Maula Jatt", "Action", 153, "08:15 PM", date, 2500, "https://www.youtube.com/watch?v=pEWqOAcYgpQ"));
        for (int i = 0; i < movies.size(); i++) {
            movies.get(i).setRoomId((i % 4) + 1);
        }
        return movies;
    }

    private static void seedDefaultMovies(Connection connection) throws SQLException {
        String insertSql =
            "INSERT INTO Movies " +
            "(title, genre, duration_minutes, show_time, show_date, ticket_price, trailer_url, room_id) " +
            "SELECT ?, ?, ?, ?, ?, ?, ?, ? " +
            "WHERE NOT EXISTS (SELECT 1 FROM Movies WHERE title = ? COLLATE NOCASE)";
        String trailerSql =
            "UPDATE Movies SET trailer_url = ? WHERE title = ? " +
            "AND (trailer_url IS NULL OR TRIM(trailer_url) = '')";
        try (PreparedStatement insert = connection.prepareStatement(insertSql);
             PreparedStatement updateTrailer = connection.prepareStatement(trailerSql)) {
            for (Movie movie : getDefaultMovieList()) {
                insert.setString(1, movie.getTitle());
                insert.setString(2, movie.getGenre());
                insert.setInt(3, movie.getDurationMinutes());
                insert.setString(4, movie.getShowTime());
                insert.setString(5, movie.getShowDate().toString());
                insert.setDouble(6, movie.getTicketPrice());
                insert.setString(7, movie.getTrailerUrl());
                insert.setInt(8, movie.getRoomId());
                insert.setString(9, movie.getTitle());
                insert.addBatch();

                updateTrailer.setString(1, movie.getTrailerUrl());
                updateTrailer.setString(2, movie.getTitle());
                updateTrailer.addBatch();
            }
            insert.executeBatch();
            updateTrailer.executeBatch();
        }
    }

    public static void addMovie(String title, String genre, int durationMinutes, String showTime,
            LocalDate showDate, double ticketPrice, String trailerUrl, int roomId, String posterPath)
            throws SQLException {
        String sql = "INSERT INTO Movies " +
            "(title, genre, duration_minutes, show_time, show_date, ticket_price, trailer_url, room_id, poster_path) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ensureRoomSlotAvailable(connection, roomId, showDate, showTime, 0);
            statement.setString(1, title);
            statement.setString(2, genre);
            statement.setInt(3, durationMinutes);
            statement.setString(4, showTime);
            statement.setString(5, showDate.toString());
            statement.setDouble(6, ticketPrice);
            statement.setString(7, trailerUrl);
            statement.setInt(8, roomId);
            statement.setString(9, posterPath);
            statement.executeUpdate();
        }
    }

    private static void ensureRoomSlotAvailable(Connection connection, int roomId, LocalDate showDate,
            String showTime, int excludedMovieId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Movies WHERE room_id = ? AND show_date = ? " +
                     "AND show_time = ? AND movie_id <> ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            statement.setString(2, showDate.toString());
            statement.setString(3, showTime);
            statement.setInt(4, excludedMovieId);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next() && results.getInt(1) > 0) {
                    throw new SQLException("Another movie is already scheduled in this room at the same date and time.");
                }
            }
        }
    }

    public static class DashboardStats {
        private final int totalMovies;
        private final int totalBookings;
        private final int totalBookedSeats;
        private final double totalRevenue;

        public DashboardStats(int totalMovies, int totalBookings, int totalBookedSeats, double totalRevenue) {
            this.totalMovies = totalMovies;
            this.totalBookings = totalBookings;
            this.totalBookedSeats = totalBookedSeats;
            this.totalRevenue = totalRevenue;
        }
        public int getTotalMovies() { return totalMovies; }
        public int getTotalBookings() { return totalBookings; }
        public int getTotalBookedSeats() { return totalBookedSeats; }
        public double getTotalRevenue() { return totalRevenue; }
    }

    public static DashboardStats loadDashboardStats() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM Movies) AS total_movies, " +
            "(SELECT COUNT(*) FROM Bookings) AS total_bookings, " +
            "(SELECT COUNT(*) FROM BookedSeats) AS total_seats, " +
            "(SELECT COALESCE(SUM(total_amount), 0) FROM Bookings) AS total_revenue";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                return new DashboardStats(
                    results.getInt("total_movies"),
                    results.getInt("total_bookings"),
                    results.getInt("total_seats"),
                    results.getDouble("total_revenue")
                );
            }
        }
        return new DashboardStats(0, 0, 0, 0.0);
    }

    public static ArrayList<Movie> loadMovies() throws SQLException {
        ArrayList<Movie> movies = new ArrayList<>();
        String sql = "SELECT movie_id, title, genre, duration_minutes, show_time, show_date, " +
                     "ticket_price, trailer_url, room_id, poster_path FROM Movies ORDER BY movie_id";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                movies.add(new Movie(
                    results.getInt("movie_id"),
                    results.getString("title"),
                    results.getString("genre"),
                    results.getInt("duration_minutes"),
                    results.getString("show_time"),
                    LocalDate.parse(results.getString("show_date")),
                    results.getDouble("ticket_price"),
                    results.getString("trailer_url"),
                    results.getInt("room_id"),
                    results.getString("poster_path")
                ));
            }
        }
        return movies;
    }

    public static List<String> loadBookedSeatsForMovie(int movieId) throws SQLException {
        List<String> seats = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT seat_label FROM BookedSeats WHERE movie_id = ?")) {
            statement.setInt(1, movieId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    seats.add(results.getString("seat_label"));
                }
            }
        }
        return seats;
    }

    public static String generateNextBookingId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTR(booking_id, 3) AS INTEGER)), 1000) + 1 AS next_id FROM Bookings";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                return "TX" + results.getInt("next_id");
            }
        }
        return "TX1001";
    }

    public static void saveBooking(Booking booking) throws SQLException {
        String insertBooking = "INSERT INTO Bookings (booking_id, movie_id, total_amount, is_paid) VALUES (?, ?, ?, ?)";
        String insertSeat = "INSERT INTO BookedSeats (booking_id, movie_id, seat_label) VALUES (?, ?, ?)";
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(insertBooking)) {
                    statement.setString(1, booking.getBookingID());
                    statement.setInt(2, booking.getMovie().getId());
                    statement.setDouble(3, booking.getTotalAmount());
                    statement.setBoolean(4, booking.isPaid());
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(insertSeat)) {
                    for (String seat : booking.getSelectedSeats()) {
                        statement.setString(1, booking.getBookingID());
                        statement.setInt(2, booking.getMovie().getId());
                        statement.setString(3, seat);
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public static class BookingRecord {
        private final String bookingId;
        private final String movieTitle;
        private final String showTime;
        private final String seats;
        private final double totalAmount;
        private final String bookingTime;

        public BookingRecord(String bookingId, String movieTitle, String showTime, String seats,
                double totalAmount, String bookingTime) {
            this.bookingId = bookingId;
            this.movieTitle = movieTitle;
            this.showTime = showTime;
            this.seats = seats;
            this.totalAmount = totalAmount;
            this.bookingTime = bookingTime;
        }
        public String getBookingId() { return bookingId; }
        public String getMovieTitle() { return movieTitle; }
        public String getShowTime() { return showTime; }
        public String getSeats() { return seats; }
        public double getTotalAmount() { return totalAmount; }
        public String getBookingTime() { return bookingTime; }
    }

    public static List<BookingRecord> loadBookingHistory() throws SQLException {
        List<BookingRecord> records = new ArrayList<>();
        String sql =
            "SELECT b.booking_id, m.title, m.show_time, " +
            "COALESCE(GROUP_CONCAT(bs.seat_label, ', '), '') AS seats, " +
            "b.total_amount, strftime('%Y-%m-%d %H:%M:%S', b.booking_time) AS booked_at " +
            "FROM Bookings b JOIN Movies m ON b.movie_id = m.movie_id " +
            "LEFT JOIN BookedSeats bs ON b.booking_id = bs.booking_id " +
            "GROUP BY b.booking_id, m.title, m.show_time, b.total_amount, b.booking_time " +
            "ORDER BY b.booking_time DESC";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                records.add(new BookingRecord(
                    results.getString("booking_id"),
                    results.getString("title"),
                    results.getString("show_time"),
                    results.getString("seats"),
                    results.getDouble("total_amount"),
                    results.getString("booked_at")
                ));
            }
        }
        return records;
    }
}
