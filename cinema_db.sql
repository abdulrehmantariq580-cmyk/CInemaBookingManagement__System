-- SQLite schema reference for Cinebook Pro.
-- The application creates this database automatically at data/cinebook.db
-- and inserts the default rooms and sample movies on first launch.

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS CinemaRooms (
    room_id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_name TEXT NOT NULL UNIQUE,
    floor_name TEXT NOT NULL,
    seat_rows INTEGER NOT NULL CHECK (seat_rows BETWEEN 1 AND 26),
    seat_columns INTEGER NOT NULL CHECK (seat_columns BETWEEN 1 AND 30)
);

CREATE TABLE IF NOT EXISTS Movies (
    movie_id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    genre TEXT NOT NULL,
    duration_minutes INTEGER NOT NULL,
    show_time TEXT NOT NULL,
    show_date TEXT NOT NULL,
    ticket_price REAL NOT NULL,
    trailer_url TEXT,
    room_id INTEGER,
    poster_path TEXT,
    FOREIGN KEY (room_id) REFERENCES CinemaRooms(room_id)
);

CREATE TABLE IF NOT EXISTS Bookings (
    booking_id TEXT PRIMARY KEY,
    movie_id INTEGER NOT NULL,
    total_amount REAL NOT NULL,
    is_paid INTEGER NOT NULL DEFAULT 0,
    booking_time TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES Movies(movie_id)
);

CREATE TABLE IF NOT EXISTS BookedSeats (
    seat_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id TEXT NOT NULL,
    movie_id INTEGER NOT NULL,
    seat_label TEXT NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES Movies(movie_id),
    UNIQUE (movie_id, seat_label)
);

INSERT OR IGNORE INTO CinemaRooms (room_name, floor_name, seat_rows, seat_columns) VALUES
    ('Screen 1', 'Ground Floor', 5, 6),
    ('Screen 2', 'Ground Floor', 5, 6),
    ('Screen 3', 'First Floor', 5, 6),
    ('Screen 4', 'First Floor', 5, 6);
