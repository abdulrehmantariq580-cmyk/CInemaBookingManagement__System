package com.cinemabooking.cinemabookingsystem;

import com.sun.net.httpserver.HttpServer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.IOException;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class App extends Application {
    // Dark palette inspired by the logo's charcoal, orange, and rose colors.
    private static final String BG_APP = "#111116";
    private static final String BG_SURFACE = "#1b1b22";
    private static final String BG_SUBTLE = "#25252d";
    private static final String BORDER_LIGHT = "#3a3a46";
    private static final String BORDER_INPUT = "#4a4a57";
    private static final String TEXT_PRIMARY = "#f5f5f7";
    private static final String TEXT_SECONDARY = "#c9c9d1";
    private static final String TEXT_MUTED = "#9999a5";
    private static final String ACCENT_ORANGE = "#ff742b";
    private static final String ACCENT_ORANGE_SOFT = "#3b261f";
    private static final String ACCENT_RED = "#e23d5a";
    private static final String ACCENT_GOLD = "#ff9b45";
    private static final String SEAT_AVAILABLE = "#22c55e";
    private static final String SEAT_SELECTED = "#ff8a1c";
    private static final String SEAT_BOOKED = "#dc3d56";

    // Layout & Navigation
    private StackPane contentArea;
    private Label headerSectionTitle;
    private Label dbStatusBadge;
    private Label movieCountBadge;
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    // Movie Booking View controls
    private VBox movieListContainer;
    private TextField movieSearchField;
    private ComboBox<String> genreFilterBox;
    private Label movieCountLabel;
    private HBox featuredBanner;
    private GridPane seatGrid;
    private TextArea receiptArea;
    private TextField cardField;
    private Label selectedSeatsLabel;
    private Label totalLabel;
    private Button bookButton;

    // Data & State
    private ArrayList<Movie> movies = new ArrayList<>();
    private List<CinemaRoom> rooms = new ArrayList<>();
    private final List<VBox> movieCardNodes = new ArrayList<>();
    private CinemaHall hall;
    private final ArrayList<String> currentSelectedSeats = new ArrayList<>();
    private Movie selectedMovie;
    private double currentTotal = 0.0;
    private boolean dbConnected = false;
    private String dbErrorMessage = null;
    private Image appIcon;

    @Override
    public void start(Stage primaryStage) {
        appIcon = loadAppIcon();
        primaryStage.getIcons().add(appIcon);
        showSplashAndLaunch(primaryStage);
    }

    // ==================== SPLASH SCREEN ====================
    private void showSplashAndLaunch(Stage primaryStage) {
        Stage splashStage = new Stage(StageStyle.UNDECORATED);
        splashStage.setTitle("CINEBOOK PRO");
        splashStage.getIcons().add(appIcon);

        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20, 44, 24, 44));
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #25232a, #111116, #291c22);" +
            "-fx-border-color: " + ACCENT_ORANGE + ";" +
            "-fx-border-width: 2;"
        );

        Label projectTag = new Label("CINEBOOK PRO");
        projectTag.setStyle(
            "-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_GOLD + ";"
        );

        ImageView logoView = new ImageView(appIcon);
        logoView.setFitWidth(96);
        logoView.setFitHeight(96);
        logoView.setPreserveRatio(true);
        logoView.setSmooth(true);

        Label mainHeading = new Label("CINEMA BOOKING MANAGEMENT SYSTEM");
        mainHeading.setWrapText(true);
        mainHeading.setAlignment(Pos.CENTER);
        mainHeading.setStyle(
            "-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";"
        );

        Label subtitle = new Label("Cinema Ticket Booking with Local SQLite Storage");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(460);
        progressBar.setPrefHeight(10);
        progressBar.setStyle("-fx-accent: " + ACCENT_ORANGE + "; -fx-control-inner-background: " + BG_SUBTLE + ";");

        Label statusLabel = new Label("Initializing Cinema Engine...");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        VBox teamBox = new VBox(5);
        teamBox.setAlignment(Pos.CENTER);
        teamBox.setPadding(new Insets(14, 20, 14, 20));
        teamBox.setMaxWidth(480);
        teamBox.setStyle(
            "-fx-background-color: " + BG_SURFACE + ";" +
            "-fx-border-color: " + BORDER_LIGHT + ";" +
            "-fx-border-radius: 8; -fx-background-radius: 8;"
        );

        Label devTitle = new Label("DEVELOPED BY");
        devTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");

        Label dev1 = new Label("PROJECT TEAM MEMBER 1");
        dev1.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label dev2 = new Label("PROJECT TEAM MEMBER 2");
        dev2.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        teamBox.getChildren().addAll(devTitle, dev1, dev2);

        Region spacer = new Region();
        spacer.setPrefHeight(4);

        root.getChildren().addAll(projectTag, logoView, mainHeading, subtitle, spacer, progressBar, statusLabel, teamBox);

        Scene splashScene = new Scene(root, 640, 410);
        applyDarkTheme(splashScene);
        splashStage.setScene(splashScene);
        splashStage.centerOnScreen();
        splashStage.show();

        final boolean[] dbDone = {false};
        final boolean[] animDone = {false};

        Thread initThread = new Thread(() -> {
            initData();
            Platform.runLater(() -> {
                dbDone[0] = true;
                if (animDone[0]) {
                    splashStage.close();
                    buildMainStage(primaryStage);
                }
            });
        });
        initThread.setDaemon(true);
        initThread.start();

        Timeline timeline = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(progressBar.progressProperty(), 0.0)),
            new KeyFrame(Duration.seconds(0.8),
                e -> statusLabel.setText("Creating or opening the local SQLite database..."),
                new KeyValue(progressBar.progressProperty(), 0.35)),
            new KeyFrame(Duration.seconds(1.8),
                e -> statusLabel.setText("Loading 20 Movies, Banners & Seat Layout..."),
                new KeyValue(progressBar.progressProperty(), 0.75)),
            new KeyFrame(Duration.seconds(2.7),
                e -> statusLabel.setText("Opening Cinema Management Suite..."),
                new KeyValue(progressBar.progressProperty(), 1.0))
        );
        timeline.setOnFinished(e -> {
            animDone[0] = true;
            if (dbDone[0]) {
                splashStage.close();
                buildMainStage(primaryStage);
            }
        });
        timeline.play();
    }

    private Image loadAppIcon() {
        java.net.URL logoResource = App.class.getResource("/images/logo.png");
        if (logoResource == null) {
            throw new IllegalStateException("Missing application logo: /images/logo.png");
        }
        Image logo = new Image(logoResource.toExternalForm());
        if (logo.isError()) {
            throw new IllegalStateException("Could not load application logo", logo.getException());
        }
        return logo;
    }

    // ==================== MAIN SHELL (DARK THEME + LEFT SIDEBAR) ====================
    private void buildMainStage(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_APP + ";");

        root.setLeft(createLeftSidebar());

        BorderPane mainArea = new BorderPane();
        mainArea.setTop(createHeaderBar());

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(16, 18, 18, 18));
        contentArea.setStyle("-fx-background-color: " + BG_APP + ";");
        mainArea.setCenter(contentArea);

        root.setCenter(mainArea);

        // Start on Movie Booking so the full 20-movie list is immediately visible
        navigateTo("Movie Booking");

        Scene scene = new Scene(root, 1340, 780);
        applyDarkTheme(scene);
        primaryStage.setTitle("Cinema Booking Management System");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        if (!dbConnected && dbErrorMessage != null) {
            showAlert(
                Alert.AlertType.WARNING,
                "Local Database Unavailable",
                "Could not open the local database (" + dbErrorMessage + ").\nRunning with sample movies temporarily; bookings and changes will not be saved."
            );
        }
    }

    private VBox createLeftSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(220);
        sidebar.setMinWidth(210);
        sidebar.setPadding(new Insets(18, 12, 18, 12));
        sidebar.setStyle(
            "-fx-background-color: " + BG_SURFACE + ";" +
            "-fx-border-color: " + BORDER_LIGHT + "; -fx-border-width: 0 1 0 0;"
        );

        // Brand block
        VBox brand = new VBox(6);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 8, 16, 8));
        ImageView sidebarLogo = new ImageView(appIcon);
        sidebarLogo.setFitWidth(52);
        sidebarLogo.setFitHeight(52);
        sidebarLogo.setPreserveRatio(true);
        sidebarLogo.setSmooth(true);
        Label brandTitle = new Label("CINEBOOK PRO");
        brandTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");
        Label brandSub = new Label("Database Management");
        brandSub.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_MUTED + ";");
        brand.getChildren().addAll(sidebarLogo, brandTitle, brandSub);

        Separator sep = new Separator();
        sep.setPadding(new Insets(0, 0, 8, 0));

        Label menuLabel = new Label("SECTIONS");
        menuLabel.setPadding(new Insets(0, 8, 4, 8));
        menuLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        navButtons.clear();
        String[] sections = {
            "Dashboard", "Movie Booking", "Movies Catalog", "Booking History",
            "Rooms & Seating", "Analytics & Reports", "About & Team"
        };
        for (String name : sections) {
            Button btn = createNavButton(name);
            navButtons.put(name, btn);
            sidebar.getChildren().add(btn);
        }

        // Insert brand, separator, and menu label at top
        sidebar.getChildren().add(0, brand);
        sidebar.getChildren().add(1, sep);
        sidebar.getChildren().add(2, menuLabel);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox footer = new VBox(3);
        footer.setPadding(new Insets(10, 8, 4, 8));
        footer.setStyle(
            "-fx-background-color: " + BG_SUBTLE + ";" +
            "-fx-border-color: " + BORDER_LIGHT + ";" +
            "-fx-background-radius: 8; -fx-border-radius: 8;"
        );
        Label f1 = new Label("Local SQLite Database");
        f1.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Label f2 = new Label("data\\cinebook.db");
        f2.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT_MUTED + ";");
        footer.getChildren().addAll(f1, f2);

        sidebar.getChildren().addAll(spacer, footer);
        return sidebar;
    }

    private Button createNavButton(String sectionName) {
        Button btn = new Button(sectionName);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 14, 10, 14));
        btn.setStyle(navButtonStyle(false));
        btn.setOnAction(e -> navigateTo(sectionName));
        return btn;
    }

    private String navButtonStyle(boolean active) {
        return "-fx-background-color: " + (active ? ACCENT_ORANGE_SOFT : "transparent") + ";" +
               "-fx-text-fill: " + (active ? ACCENT_ORANGE : TEXT_SECONDARY) + ";" +
               "-fx-font-size: 13px; -fx-font-weight: " + (active ? "bold" : "normal") + ";" +
               "-fx-background-radius: 8; -fx-cursor: hand;" +
               (active ? "-fx-border-color: " + ACCENT_ORANGE + "; -fx-border-radius: 8;" : "");
    }

    private HBox createHeaderBar() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 22, 14, 22));
        header.setStyle(
            "-fx-background-color: " + BG_SURFACE + ";" +
            "-fx-border-color: " + BORDER_LIGHT + "; -fx-border-width: 0 0 1 0;"
        );

        VBox titleGroup = new VBox(2);
        headerSectionTitle = new Label("Movie Booking");
        headerSectionTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Label appSub = new Label("Local SQLite Database  •  Dark Theme");
        appSub.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_MUTED + ";");
        titleGroup.getChildren().addAll(headerSectionTitle, appSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        movieCountBadge = new Label(movies.size() + " Movies Loaded");
        movieCountBadge.setPadding(new Insets(6, 12, 6, 12));
        movieCountBadge.setStyle(
            "-fx-background-color: " + BG_SUBTLE + "; -fx-text-fill: " + TEXT_PRIMARY + ";" +
            "-fx-background-radius: 14; -fx-font-size: 11px; -fx-font-weight: bold;"
        );

        dbStatusBadge = new Label();
        dbStatusBadge.setPadding(new Insets(6, 12, 6, 12));
        updateDbStatusBadge();

        header.getChildren().addAll(titleGroup, spacer, movieCountBadge, dbStatusBadge);
        return header;
    }

    private void updateDbStatusBadge() {
        if (dbStatusBadge == null) {
            return;
        }
        dbStatusBadge.setText(dbConnected ? "● Local Database Ready" : "● Temporary Offline Mode");
        dbStatusBadge.setStyle(
            "-fx-background-radius: 14; -fx-font-size: 11px; -fx-font-weight: bold;" +
            (dbConnected
                ? "-fx-background-color: #193b2b; -fx-text-fill: #86efac;"
                : "-fx-background-color: #3b2d1d; -fx-text-fill: #ffca75;")
        );
    }

    private void navigateTo(String section) {
        headerSectionTitle.setText(section);
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            entry.getValue().setStyle(navButtonStyle(entry.getKey().equals(section)));
        }

        Node view;
        switch (section) {
            case "Dashboard":
                view = createDashboardView();
                break;
            case "Movies Catalog":
                view = createMoviesCatalogView();
                break;
            case "Booking History":
                view = createBookingHistoryView();
                break;
            case "Rooms & Seating":
                view = createRoomsAndSeatingView();
                break;
            case "Analytics & Reports":
                view = createAnalyticsView();
                break;
            case "About & Team":
                view = createAboutView();
                break;
            case "Movie Booking":
            default:
                view = createMovieBookingView();
                break;
        }
        contentArea.getChildren().setAll(view);
    }

    // ==================== SECTION 1: DASHBOARD ====================
    private Node createDashboardView() {
        VBox root = new VBox(18);

        int totalMovies = movies.size();
        int totalBookings = 0;
        int totalSeats = 0;
        double totalRevenue = 0.0;

        if (dbConnected) {
            try {
                DatabaseManager.DashboardStats stats = DatabaseManager.loadDashboardStats();
                totalMovies = stats.getTotalMovies();
                totalBookings = stats.getTotalBookings();
                totalSeats = stats.getTotalBookedSeats();
                totalRevenue = stats.getTotalRevenue();
            } catch (SQLException ignored) {
            }
        }

        HBox kpiRow = new HBox(14);
        kpiRow.getChildren().addAll(
            createKpiCard("Total Movies", String.valueOf(totalMovies), "Active in catalog", ACCENT_ORANGE),
            createKpiCard("Total Bookings", String.valueOf(totalBookings), "Saved in local database", ACCENT_RED),
            createKpiCard("Booked Seats", String.valueOf(totalSeats), "Confirmed tickets", ACCENT_GOLD),
            createKpiCard("Total Revenue", String.format("Rs %.0f", totalRevenue), "Gross ticket sales", "#34d399")
        );

        HBox subHeader = new HBox(10);
        subHeader.setAlignment(Pos.CENTER_LEFT);
        Label featuredTitle = new Label("Featured Movies");
        featuredTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button addMovieBtn = new Button("Add Movie");
        addMovieBtn.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE_SOFT + "; -fx-text-fill: " + ACCENT_ORANGE + ";" +
            "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 14 7 14; -fx-cursor: hand;"
        );
        addMovieBtn.setOnAction(e -> showAddMovieDialog());
        Button viewAllBtn = new Button("Open Full Booking List (" + movies.size() + ")");
        viewAllBtn.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-background-radius: 6; -fx-padding: 7 14 7 14; -fx-cursor: hand;"
        );
        viewAllBtn.setOnAction(e -> navigateTo("Movie Booking"));
        subHeader.getChildren().addAll(featuredTitle, sp, addMovieBtn, viewAllBtn);

        TilePane grid = new TilePane();
        grid.setHgap(14);
        grid.setVgap(14);
        grid.setPrefColumns(4);

        for (Movie m : movies) {
            VBox tile = new VBox(8);
            tile.setPrefWidth(230);
            tile.setPadding(new Insets(10));
            tile.setStyle(surfaceCardStyle());

            Node poster = createPosterView(m, 210, 315);
            Label t = new Label(m.getTitle());
            t.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
            t.setWrapText(true);

            Label meta = new Label(m.getGenre() + " • " + m.getShowTime() + " • " + m.getShowDate());
            meta.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_MUTED + ";");

            VBox bottom = new VBox(6);
            HBox priceRow = new HBox(8);
            priceRow.setAlignment(Pos.CENTER_LEFT);
            Label price = new Label(String.format("Rs %.0f", m.getTicketPrice()));
            price.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #34d399;");
            Region priceSpacer = new Region();
            HBox.setHgrow(priceSpacer, Priority.ALWAYS);
            Button book = new Button("Book");
            book.setStyle(
                "-fx-background-color: " + ACCENT_ORANGE_SOFT + "; -fx-text-fill: " + ACCENT_ORANGE + ";" +
                "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 4 12 4 12; -fx-cursor: hand;"
            );
            book.setOnAction(e -> {
                selectedMovie = m;
                navigateTo("Movie Booking");
            });
            Button viewTrailer = new Button("View Trailer");
            viewTrailer.setMaxWidth(Double.MAX_VALUE);
            viewTrailer.setStyle(
                "-fx-background-color: " + ACCENT_RED + "; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 6; -fx-padding: 5 10 5 10; -fx-cursor: hand;"
            );
            viewTrailer.setOnAction(e -> showTrailer(m));
            priceRow.getChildren().addAll(price, priceSpacer, book);
            bottom.getChildren().addAll(priceRow, viewTrailer);

            tile.getChildren().addAll(poster, t, meta, bottom);
            grid.getChildren().add(tile);
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG_APP + "; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(kpiRow, subHeader, scroll);
        return root;
    }

    private VBox createKpiCard(String label, String value, String hint, String accentColor) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(16));
        card.setStyle(
            surfaceCardStyle() +
            "-fx-border-color: " + BORDER_LIGHT + " " + BORDER_LIGHT + " " + BORDER_LIGHT + " " + accentColor + ";" +
            "-fx-border-width: 1 1 1 4;"
        );
        HBox.setHgrow(card, Priority.ALWAYS);

        Label l = new Label(label);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_SECONDARY + ";");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Label h = new Label(hint);
        h.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_MUTED + ";");

        card.getChildren().addAll(l, v, h);
        return card;
    }

    // ==================== SECTION 2: MOVIE BOOKING (ALL 20 MOVIES) ====================
    private Node createMovieBookingView() {
        HBox body = new HBox(14);

        VBox leftCatalog = createMovieCatalogPanel();
        VBox centerHall = createSeatSelectionPanel();
        VBox rightCheckout = createCheckoutPanel();

        HBox.setHgrow(centerHall, Priority.ALWAYS);
        body.getChildren().addAll(leftCatalog, centerHall, rightCheckout);

        if (selectedMovie == null && !movies.isEmpty()) {
            selectedMovie = movies.get(0);
        }
        refreshFilteredMovieList();
        if (selectedMovie != null) {
            selectMovie(selectedMovie);
        }
        return body;
    }

    private VBox createMovieCatalogPanel() {
        VBox panel = new VBox(8);
        panel.setPrefWidth(315);
        panel.setMinWidth(295);
        panel.setPadding(new Insets(12));
        panel.setStyle(surfaceCardStyle());

        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("1. ALL MOVIES");
        title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        movieCountLabel = new Label(movies.size() + " titles");
        movieCountLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_MUTED + ";");
        titleRow.getChildren().addAll(title, sp, movieCountLabel);

        movieSearchField = new TextField();
        movieSearchField.setPromptText("Search movie title...");
        movieSearchField.setStyle(inputStyle());
        movieSearchField.textProperty().addListener((obs, oldV, newV) -> refreshFilteredMovieList());

        genreFilterBox = new ComboBox<>();
        genreFilterBox.setMaxWidth(Double.MAX_VALUE);
        genreFilterBox.getItems().addAll("All Genres", "Action", "Sci-Fi", "Thriller", "Drama", "Animation");
        genreFilterBox.setValue("All Genres");
        genreFilterBox.setOnAction(e -> refreshFilteredMovieList());

        movieListContainer = new VBox(8);
        movieListContainer.setPadding(new Insets(2));

        ScrollPane scroll = new ScrollPane(movieListContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG_SURFACE + "; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        panel.getChildren().addAll(titleRow, movieSearchField, genreFilterBox, scroll);
        return panel;
    }

    private void refreshFilteredMovieList() {
        if (movieListContainer == null) {
            return;
        }
        String query = movieSearchField != null && movieSearchField.getText() != null
            ? movieSearchField.getText().trim().toLowerCase()
            : "";
        String genre = genreFilterBox != null && genreFilterBox.getValue() != null
            ? genreFilterBox.getValue()
            : "All Genres";

        movieListContainer.getChildren().clear();
        movieCardNodes.clear();

        int count = 0;
        for (Movie movie : movies) {
            boolean matchesQuery = query.isEmpty() || movie.getTitle().toLowerCase().contains(query);
            boolean matchesGenre = genre.equals("All Genres") || movie.getGenre().equalsIgnoreCase(genre);
            if (matchesQuery && matchesGenre) {
                VBox card = createMovieCard(movie);
                card.setStyle(cardStyle(movie == selectedMovie));
                movieCardNodes.add(card);
                movieListContainer.getChildren().add(card);
                count++;
            }
        }
        if (movieCountLabel != null) {
            movieCountLabel.setText(count + " of " + movies.size());
        }
        if (count == 0) {
            Label empty = new Label("No matching movies found.");
            empty.setPadding(new Insets(20));
            empty.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
            movieListContainer.getChildren().add(empty);
        }
    }

    private VBox createMovieCard(Movie movie) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(8));
        card.setUserData(movie);
        card.setStyle(cardStyle(false));

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Node poster = createPosterView(movie, 52, 74);
        VBox info = new VBox(3);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label name = new Label(movie.getTitle());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label genreBadge = new Label(movie.getGenre() + " • " + movie.getDurationMinutes() + " min");
        genreBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT_MUTED + ";");

        Label showTime = new Label("Show: " + movie.getShowTime());
        showTime.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        Label price = new Label(String.format("Rs %.0f", movie.getTicketPrice()));
        price.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #34d399;");

        info.getChildren().addAll(name, genreBadge, showTime, price);
        row.getChildren().addAll(poster, info);
        card.getChildren().add(row);

        card.setOnMouseClicked(e -> selectMovie(movie));
        return card;
    }

    private String cardStyle(boolean selected) {
        return "-fx-background-color: " + (selected ? ACCENT_ORANGE_SOFT : BG_SUBTLE) + ";" +
               "-fx-border-color: " + (selected ? ACCENT_ORANGE : BORDER_LIGHT) + ";" +
               "-fx-border-width: " + (selected ? "2" : "1") + ";" +
               "-fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand;";
    }

    private VBox createSeatSelectionPanel() {
        VBox panel = new VBox(14);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(14));
        panel.setStyle(surfaceCardStyle());

        featuredBanner = new HBox(16);
        featuredBanner.setAlignment(Pos.CENTER_LEFT);
        featuredBanner.setPadding(new Insets(12));
        featuredBanner.setStyle(
            "-fx-background-color: " + BG_SUBTLE + ";" +
            "-fx-border-color: " + BORDER_LIGHT + "; -fx-border-radius: 8; -fx-background-radius: 8;"
        );

        Label seatTitle = new Label("2. SELECT YOUR SEATS");
        seatTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");

        Label screenBanner = new Label("IMAX SCREEN THIS WAY");
        screenBanner.setMaxWidth(Double.MAX_VALUE);
        screenBanner.setAlignment(Pos.CENTER);
        screenBanner.setStyle(
            "-fx-background-color: linear-gradient(to right, #291c22, #36211f, #291c22);" +
            "-fx-text-fill: white; -fx-padding: 8px; -fx-font-weight: bold; -fx-font-size: 12px;" +
            "-fx-border-color: " + ACCENT_ORANGE + "; -fx-border-width: 0 0 3 0; -fx-background-radius: 4;"
        );

        HBox legend = new HBox(18);
        legend.setAlignment(Pos.CENTER);
        legend.getChildren().addAll(
            createLegendItem(SEAT_AVAILABLE, "Available"),
            createLegendItem(SEAT_SELECTED, "Selected"),
            createLegendItem(SEAT_BOOKED, "Booked")
        );

        seatGrid = new GridPane();
        seatGrid.setHgap(10);
        seatGrid.setVgap(10);
        seatGrid.setAlignment(Pos.CENTER);
        ScrollPane seatScroll = new ScrollPane(seatGrid);
        seatScroll.setFitToWidth(true);
        seatScroll.setFitToHeight(true);
        seatScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        seatScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        seatScroll.setStyle("-fx-background: " + BG_SURFACE + "; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(seatScroll, Priority.ALWAYS);

        panel.getChildren().addAll(featuredBanner, seatTitle, screenBanner, legend, seatScroll);
        return panel;
    }

    private HBox createLegendItem(String color, String text) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER);
        Region swatch = new Region();
        swatch.setPrefSize(14, 14);
        swatch.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");
        item.getChildren().addAll(swatch, label);
        return item;
    }

    private VBox createCheckoutPanel() {
        VBox panel = new VBox(10);
        panel.setPrefWidth(300);
        panel.setMinWidth(285);
        panel.setPadding(new Insets(14));
        panel.setStyle(surfaceCardStyle());

        Label billingTitle = new Label("3. CHECKOUT & E-TICKET");
        billingTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");

        selectedSeatsLabel = new Label("Selected Seats: None");
        selectedSeatsLabel.setWrapText(true);
        selectedSeatsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        totalLabel = new Label("Total Amount: Rs 0.00");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #34d399;");

        Label cardLabel = new Label("Payment Card Number:");
        cardLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        cardField = new TextField();
        cardField.setPromptText("Enter 12+ digit card number");
        cardField.setStyle(inputStyle());

        bookButton = new Button("Confirm Booking & Pay");
        bookButton.setMaxWidth(Double.MAX_VALUE);
        bookButton.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-font-size: 13px; -fx-padding: 10; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        bookButton.setOnAction(e -> handleBooking());

        Label receiptTitle = new Label("Digital Ticket Receipt:");
        receiptTitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        receiptArea = new TextArea();
        receiptArea.setEditable(false);
        receiptArea.setStyle(
            "-fx-font-family: 'Consolas', 'Courier New'; -fx-font-size: 11px;" +
            "-fx-control-inner-background: " + BG_SUBTLE + "; -fx-text-fill: " + TEXT_PRIMARY + ";" +
            "-fx-border-color: " + BORDER_LIGHT + "; -fx-border-radius: 6;"
        );
        VBox.setVgrow(receiptArea, Priority.ALWAYS);

        panel.getChildren().addAll(
            billingTitle, selectedSeatsLabel, totalLabel,
            cardLabel, cardField, bookButton, receiptTitle, receiptArea
        );
        return panel;
    }

    // ==================== SECTION 3: MOVIES CATALOG (TABLE + ADD MOVIE) ====================
    private Node createMoviesCatalogView() {
        VBox root = new VBox(14);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(12));
        toolbar.setStyle(surfaceCardStyle());
        Label title = new Label("Movie Catalog");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button addMovie = new Button("Add Movie");
        addMovie.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-background-radius: 6; -fx-padding: 8 16 8 16; -fx-cursor: hand;"
        );
        addMovie.setOnAction(e -> showAddMovieDialog());
        toolbar.getChildren().addAll(title, spacer, addMovie);

        TableView<Movie> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        ObservableList<Movie> tableData = FXCollections.observableArrayList(movies);

        TableColumn<Movie, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(70);

        TableColumn<Movie, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Movie, String> genreCol = new TableColumn<>("Genre");
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));

        TableColumn<Movie, Integer> durCol = new TableColumn<>("Duration (min)");
        durCol.setCellValueFactory(new PropertyValueFactory<>("durationMinutes"));

        TableColumn<Movie, String> timeCol = new TableColumn<>("Showtime");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("showTime"));

        TableColumn<Movie, LocalDate> dateCol = new TableColumn<>("Show Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("showDate"));

        TableColumn<Movie, Double> priceCol = new TableColumn<>("Price (Rs)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("ticketPrice"));

        table.getColumns().addAll(idCol, titleCol, genreCol, durCol, timeCol, dateCol, priceCol);
        table.setItems(tableData);
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(toolbar, table);
        return root;
    }

    private void showAddMovieDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add Movie");
        dialog.getIcons().add(appIcon);
        dialog.initOwner(contentArea.getScene().getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox form = new VBox(12);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: " + BG_SURFACE + ";");

        Label heading = new Label("Add a Movie");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        TextField movieTitle = new TextField();
        movieTitle.setPromptText("Movie title");
        movieTitle.setStyle(inputStyle());

        ComboBox<String> genre = new ComboBox<>(FXCollections.observableArrayList(
            "Action", "Sci-Fi", "Thriller", "Drama", "Animation"
        ));
        genre.setValue("Action");
        genre.setMaxWidth(Double.MAX_VALUE);

        TextField showTime = new TextField();
        showTime.setPromptText("e.g. 07:30 PM");
        showTime.setStyle(inputStyle());

        DatePicker showDate = new DatePicker(LocalDate.now());
        showDate.setMaxWidth(Double.MAX_VALUE);

        TextField ticketPrice = new TextField();
        ticketPrice.setPromptText("Ticket price (Rs)");
        ticketPrice.setStyle(inputStyle());

        TextField trailerUrl = new TextField();
        trailerUrl.setPromptText("YouTube trailer URL");
        trailerUrl.setStyle(inputStyle());

        File[] selectedPoster = {null};
        Label posterFileName = new Label("No poster selected");
        posterFileName.setStyle("-fx-text-fill: " + TEXT_MUTED + ";");
        Button choosePoster = new Button("Choose Poster");
        choosePoster.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose Movie Poster");
            chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Poster images", "*.png", "*.jpg", "*.jpeg")
            );
            File file = chooser.showOpenDialog(dialog);
            if (file == null) {
                return;
            }
            Image image = new Image(file.toURI().toString());
            if (image.isError() || image.getWidth() <= 0 || image.getHeight() <= 0) {
                showAlert(Alert.AlertType.WARNING, "Invalid Poster", "Choose a valid PNG or JPEG image.");
                return;
            }
            selectedPoster[0] = file;
            posterFileName.setText(file.getName());
        });
        HBox posterPicker = new HBox(8, choosePoster, posterFileName);
        posterPicker.setAlignment(Pos.CENTER_LEFT);

        ComboBox<CinemaRoom> roomSelection = new ComboBox<>(FXCollections.observableArrayList(rooms));
        roomSelection.setMaxWidth(Double.MAX_VALUE);
        if (!rooms.isEmpty()) {
            roomSelection.setValue(rooms.get(0));
        }

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(10);
        fields.addRow(0, new Label("Title"), movieTitle);
        fields.addRow(1, new Label("Genre"), genre);
        fields.addRow(2, new Label("Show time"), showTime);
        fields.addRow(3, new Label("Show date"), showDate);
        fields.addRow(4, new Label("Ticket price"), ticketPrice);
        fields.addRow(5, new Label("YouTube trailer"), trailerUrl);
        fields.addRow(6, new Label("Cinema room"), roomSelection);
        fields.addRow(7, new Label("Poster image"), posterPicker);
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(105);
        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setHgrow(Priority.ALWAYS);
        inputColumn.setFillWidth(true);
        fields.getColumnConstraints().addAll(labelColumn, inputColumn);

        Label hint = new Label("Trailer must be a YouTube link. Poster images are copied into the images folder. New movies use a default duration of 120 minutes.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_MUTED + ";");

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> dialog.close());
        Button save = new Button("Save Movie");
        save.setDefaultButton(true);
        save.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-background-radius: 6; -fx-padding: 8 16 8 16; -fx-cursor: hand;"
        );
        HBox actions = new HBox(8, cancel, save);
        actions.setAlignment(Pos.CENTER_RIGHT);

        save.setOnAction(e -> {
            String title = movieTitle.getText().trim();
            String time = showTime.getText().trim();
            String link = trailerUrl.getText().trim();
            LocalDate date = showDate.getValue();
            CinemaRoom room = roomSelection.getValue();
            double price;

            if (title.isEmpty() || time.isEmpty() || date == null || room == null) {
                showAlert(Alert.AlertType.WARNING, "Input Error", "Enter the movie details and select a cinema room.");
                return;
            }
            if (getYouTubeVideoId(link) == null) {
                showAlert(Alert.AlertType.WARNING, "Invalid Trailer Link", "Enter a valid YouTube video URL.");
                return;
            }
            try {
                price = Double.parseDouble(ticketPrice.getText().trim());
                if (!Double.isFinite(price) || price <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Input Error", "Ticket price must be a positive number.");
                return;
            }

            String selectedGenre = genre.getValue();
            Path copiedPoster = null;
            String posterPath = null;
            if (selectedPoster[0] != null) {
                try {
                    copiedPoster = copyPosterToImages(selectedPoster[0], title);
                    posterPath = "images/" + copiedPoster.getFileName().toString();
                } catch (IOException | URISyntaxException ex) {
                    showAlert(Alert.AlertType.ERROR, "Poster Upload Failed", "Could not save the selected poster: " + ex.getMessage());
                    return;
                }
            }

            if (dbConnected) {
                try {
                    DatabaseManager.addMovie(title, selectedGenre, 120, time, date, price, link, room.getId(), posterPath);
                } catch (SQLException ex) {
                    String message = "Could not insert movie: " + ex.getMessage();
                    if (copiedPoster != null) {
                        try {
                            Files.deleteIfExists(copiedPoster);
                        } catch (IOException cleanupError) {
                            message += "\nThe unused poster file could not be removed: " + cleanupError.getMessage();
                        }
                    }
                    showAlert(Alert.AlertType.ERROR, "Database Error", message);
                    return;
                }
                try {
                    movies = DatabaseManager.loadMovies();
                } catch (SQLException ex) {
                    dialog.close();
                    showAlert(Alert.AlertType.WARNING, "Movie Saved", "The movie was saved, but the catalog could not be refreshed: " + ex.getMessage());
                    return;
                }
            } else {
                movies.add(new Movie(movies.size() + 1, title, selectedGenre, 120, time, date, price, link, room.getId(), posterPath));
            }

            dialog.close();
            navigateTo(headerSectionTitle.getText());
            showAlert(Alert.AlertType.INFORMATION, "Movie Added", "'" + title + "' added to catalog.");
        });

        form.getChildren().addAll(heading, fields, hint, actions);
        Scene dialogScene = new Scene(form, 540, 500);
        applyDarkTheme(dialogScene);
        dialog.setScene(dialogScene);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private Path copyPosterToImages(File source, String title) throws IOException, URISyntaxException {
        Path projectImages = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "images");
        Path destinationDirectory;
        if (Files.isDirectory(projectImages)) {
            destinationDirectory = projectImages;
        } else {
            java.net.URL imagesResource = App.class.getResource("/images");
            if (imagesResource != null && "file".equalsIgnoreCase(imagesResource.getProtocol())) {
                destinationDirectory = Paths.get(imagesResource.toURI());
            } else {
                destinationDirectory = Paths.get(System.getProperty("user.dir"), "images");
            }
        }
        Files.createDirectories(destinationDirectory);

        String extension = source.getName().substring(source.getName().lastIndexOf('.') + 1).toLowerCase();
        if (!extension.equals("png") && !extension.equals("jpg") && !extension.equals("jpeg")) {
            throw new IOException("Only PNG and JPEG posters are supported.");
        }
        String filename = toPosterSlug(title) + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;
        Path destination = destinationDirectory.resolve(filename);
        Files.copy(source.toPath(), destination);
        return destination;
    }

    private String getYouTubeVideoId(String trailerUrl) {
        if (trailerUrl == null || trailerUrl.trim().isEmpty()) {
            return null;
        }
        try {
            URI uri = URI.create(trailerUrl.trim());
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null) {
                return null;
            }
            host = host.toLowerCase();
            String videoId = null;
            if (host.equals("youtu.be")) {
                videoId = uri.getPath().replaceFirst("^/", "").split("/")[0];
            } else if (host.equals("youtube.com") || host.equals("www.youtube.com")
                    || host.equals("m.youtube.com") || host.equals("youtube-nocookie.com")
                    || host.equals("www.youtube-nocookie.com")) {
                if (uri.getPath().equals("/watch") && uri.getRawQuery() != null) {
                    for (String parameter : uri.getRawQuery().split("&")) {
                        if (parameter.startsWith("v=")) {
                            videoId = URLDecoder.decode(parameter.substring(2), StandardCharsets.UTF_8);
                            break;
                        }
                    }
                } else {
                    String[] pathParts = uri.getPath().split("/");
                    if (pathParts.length >= 3
                            && (pathParts[1].equals("embed") || pathParts[1].equals("shorts"))) {
                        videoId = pathParts[2];
                    }
                }
            }
            return videoId != null && videoId.matches("[A-Za-z0-9_-]{11}") ? videoId : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String buildYouTubeEmbedHtml(String videoId) {
        return "<!doctype html><html><head><meta charset=\"UTF-8\">" +
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
            "<style>html,body{width:100%;height:100%;margin:0;background:#000;overflow:hidden}" +
            "</style></head><body>" +
            "<iframe width=\"100%\" height=\"100%\" " +
            "src=\"https://www.youtube.com/embed/" + videoId + "?playsinline=1&amp;rel=0\" " +
            "title=\"YouTube video player\" frameborder=\"0\" " +
            "allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; " +
            "picture-in-picture; web-share\" referrerpolicy=\"strict-origin-when-cross-origin\" " +
            "allowfullscreen></iframe></body></html>";
    }

    private HttpServer createTrailerServer(String videoId) throws IOException {
        HttpServer server = HttpServer.create(
            new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0),
            0
        );
        byte[] page = buildYouTubeEmbedHtml(videoId).getBytes(StandardCharsets.UTF_8);
        server.createContext("/trailer", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())
                    || !"/trailer".equals(exchange.getRequestURI().getPath())) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.getResponseHeaders().set("Referrer-Policy", "strict-origin-when-cross-origin");
            exchange.sendResponseHeaders(200, page.length);
            try (OutputStream response = exchange.getResponseBody()) {
                response.write(page);
            }
        });
        server.start();
        return server;
    }

    private void showTrailer(Movie movie) {
        String videoId = getYouTubeVideoId(movie.getTrailerUrl());
        if (videoId == null) {
            showAlert(Alert.AlertType.WARNING, "Trailer Unavailable", "This movie does not have a valid YouTube trailer link.");
            return;
        }

        HttpServer trailerServer;
        try {
            trailerServer = createTrailerServer(videoId);
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Trailer Unavailable", "Could not start the embedded trailer player: " + ex.getMessage());
            return;
        }

        Stage trailerStage = new Stage();
        trailerStage.setTitle(movie.getTitle() + " — Trailer");
        trailerStage.getIcons().add(appIcon);
        Window owner = contentArea.getScene().getWindow();
        trailerStage.initOwner(owner);
        trailerStage.initModality(Modality.APPLICATION_MODAL);

        WebView player = new WebView();
        player.getEngine().setJavaScriptEnabled(true);
        player.getEngine().load("http://127.0.0.1:" + trailerServer.getAddress().getPort() + "/trailer");

        BorderPane root = new BorderPane(player);
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(10, 14, 10, 14));
        toolbar.setStyle("-fx-background-color: " + BG_SURFACE + ";");
        Label title = new Label(movie.getTitle() + " — Official Trailer");
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button openOnYouTube = new Button("Open on YouTube");
        openOnYouTube.setOnAction(e -> getHostServices().showDocument(movie.getTrailerUrl()));
        Button fullscreen = new Button("Full Screen");
        fullscreen.setOnAction(e -> trailerStage.setFullScreen(!trailerStage.isFullScreen()));
        trailerStage.fullScreenProperty().addListener((obs, wasFullScreen, isFullScreen) ->
            fullscreen.setText(isFullScreen ? "Exit Full Screen" : "Full Screen")
        );
        Button close = new Button("Close");
        close.setOnAction(e -> trailerStage.close());

        toolbar.getChildren().addAll(title, spacer, openOnYouTube, fullscreen, close);
        root.setTop(toolbar);
        root.setStyle("-fx-background-color: black;");

        Scene trailerScene = new Scene(root, 960, 600);
        applyDarkTheme(trailerScene);
        trailerStage.setScene(trailerScene);
        trailerStage.setOnHidden(e -> {
            player.getEngine().load("about:blank");
            trailerServer.stop(0);
        });
        trailerStage.show();
    }

    // ==================== SECTION 4: BOOKING HISTORY ====================
    private Node createBookingHistoryView() {
        VBox root = new VBox(12);
        List<DatabaseManager.BookingRecord> allRecords = new ArrayList<>();

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(12));
        toolbar.setStyle(surfaceCardStyle());

        TextField searchField = new TextField();
        searchField.setPromptText("Search by booking ID, movie, or seat...");
        searchField.setStyle(inputStyle());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh Local Records");
        refreshBtn.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-background-radius: 6; -fx-padding: 8 14 8 14; -fx-cursor: hand;"
        );

        toolbar.getChildren().addAll(searchField, refreshBtn);

        TableView<DatabaseManager.BookingRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<DatabaseManager.BookingRecord, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<DatabaseManager.BookingRecord, String> movieCol = new TableColumn<>("Movie");
        movieCol.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));

        TableColumn<DatabaseManager.BookingRecord, String> timeCol = new TableColumn<>("Showtime");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("showTime"));

        TableColumn<DatabaseManager.BookingRecord, String> seatsCol = new TableColumn<>("Seats");
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("seats"));

        TableColumn<DatabaseManager.BookingRecord, Double> amountCol = new TableColumn<>("Amount (Rs)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        TableColumn<DatabaseManager.BookingRecord, String> dateCol = new TableColumn<>("Booked At");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("bookingTime"));

        table.getColumns().addAll(idCol, movieCol, timeCol, seatsCol, amountCol, dateCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        Runnable loadData = () -> {
            if (!dbConnected) {
                table.setPlaceholder(new Label("Local database is unavailable; booking history cannot be loaded."));
                return;
            }
            try {
                allRecords.clear();
                allRecords.addAll(DatabaseManager.loadBookingHistory());
                table.setItems(FXCollections.observableArrayList(allRecords));
            } catch (SQLException ex) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Could not load booking history: " + ex.getMessage());
            }
        };

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String q = newV == null ? "" : newV.trim().toLowerCase();
            if (q.isEmpty()) {
                table.setItems(FXCollections.observableArrayList(allRecords));
                return;
            }
            List<DatabaseManager.BookingRecord> filtered = new ArrayList<>();
            for (DatabaseManager.BookingRecord r : allRecords) {
                if (r.getBookingId().toLowerCase().contains(q)
                        || r.getMovieTitle().toLowerCase().contains(q)
                        || r.getSeats().toLowerCase().contains(q)) {
                    filtered.add(r);
                }
            }
            table.setItems(FXCollections.observableArrayList(filtered));
        });

        refreshBtn.setOnAction(e -> loadData.run());
        loadData.run();

        VBox tableCard = new VBox(table);
        tableCard.setPadding(new Insets(12));
        tableCard.setStyle(surfaceCardStyle());
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        root.getChildren().addAll(toolbar, tableCard);
        return root;
    }

    private Node createAnalyticsView() {
        VBox root = new VBox(14);

        HBox heading = new HBox(10);
        heading.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Analytics & Reports");
        title.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button export = new Button("Export Report CSV");
        export.setDisable(!dbConnected);
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> navigateTo("Analytics & Reports"));
        export.setOnAction(e -> exportMovieReportCsv());
        heading.getChildren().addAll(title, spacer, export, refresh);

        List<DatabaseManager.BookingRecord> bookings = new ArrayList<>();
        Map<String, MovieReportRow> rowsByMovie = new LinkedHashMap<>();
        if (dbConnected) {
            try {
                bookings.addAll(DatabaseManager.loadBookingHistory());
                for (DatabaseManager.BookingRecord booking : bookings) {
                    MovieReportRow row = rowsByMovie.get(booking.getMovieTitle());
                    if (row == null) {
                        row = new MovieReportRow(booking.getMovieTitle());
                        rowsByMovie.put(booking.getMovieTitle(), row);
                    }
                    row.addBooking(booking.getTotalAmount());
                }
            } catch (SQLException ex) {
                showAlert(Alert.AlertType.ERROR, "Report Error", "Could not load booking reports: " + ex.getMessage());
            }
        }

        List<MovieReportRow> reportRows = new ArrayList<>(rowsByMovie.values());
        reportRows.sort((left, right) -> Double.compare(right.getRevenue(), left.getRevenue()));
        double totalRevenue = bookings.stream().mapToDouble(DatabaseManager.BookingRecord::getTotalAmount).sum();
        double averageBooking = bookings.isEmpty() ? 0.0 : totalRevenue / bookings.size();

        HBox metrics = new HBox(12);
        metrics.getChildren().addAll(
            createKpiCard("Total Bookings", String.valueOf(bookings.size()), "Recorded transactions", ACCENT_ORANGE),
            createKpiCard("Total Revenue", String.format("Rs %.2f", totalRevenue), "Across all recorded bookings", ACCENT_RED),
            createKpiCard("Average Booking", String.format("Rs %.2f", averageBooking), "Revenue per booking", ACCENT_GOLD)
        );

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Movie");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Revenue (Rs)");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Revenue by Movie");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCategoryGap(18);
        chart.setPrefHeight(320);
        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        for (int i = 0; i < Math.min(8, reportRows.size()); i++) {
            MovieReportRow row = reportRows.get(i);
            revenueSeries.getData().add(new XYChart.Data<>(row.getMovieTitle(), row.getRevenue()));
        }
        chart.getData().add(revenueSeries);

        TableView<MovieReportRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<MovieReportRow, String> movieColumn = new TableColumn<>("Movie");
        movieColumn.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        TableColumn<MovieReportRow, Integer> countColumn = new TableColumn<>("Bookings");
        countColumn.setCellValueFactory(new PropertyValueFactory<>("bookingCount"));
        TableColumn<MovieReportRow, String> revenueColumn = new TableColumn<>("Revenue (Rs)");
        revenueColumn.setCellValueFactory(new PropertyValueFactory<>("formattedRevenue"));
        table.getColumns().addAll(movieColumn, countColumn, revenueColumn);
        table.setItems(FXCollections.observableArrayList(reportRows));
        table.setPlaceholder(new Label(
            dbConnected ? "No booking records yet." : "Local database is unavailable; reports cannot be loaded."
        ));
        table.setPrefHeight(250);

        VBox chartCard = new VBox(chart);
        chartCard.setPadding(new Insets(14));
        chartCard.setStyle(surfaceCardStyle());
        VBox tableCard = new VBox(8, new Label("Movie Performance"), table);
        tableCard.setPadding(new Insets(14));
        tableCard.setStyle(surfaceCardStyle());

        root.getChildren().addAll(heading, metrics, chartCard, tableCard);
        if (!dbConnected) {
            Label offlineNote = new Label("Reports use saved local bookings and are unavailable while the database cannot be opened.");
            offlineNote.setWrapText(true);
            offlineNote.setStyle("-fx-text-fill: " + TEXT_MUTED + ";");
            root.getChildren().add(1, offlineNote);
        }

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG_APP + "; -fx-background-color: transparent; -fx-border-color: transparent;");
        return scroll;
    }

    private void exportMovieReportCsv() {
        if (!dbConnected) {
            showAlert(Alert.AlertType.WARNING, "Export Unavailable", "Open the local database before exporting the report.");
            return;
        }

        List<DatabaseManager.BookingRecord> bookings;
        try {
            bookings = DatabaseManager.loadBookingHistory();
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "Report Export Failed", "Could not load booking data: " + ex.getMessage());
            return;
        }

        Map<String, MovieReportRow> rowsByMovie = new LinkedHashMap<>();
        for (DatabaseManager.BookingRecord booking : bookings) {
            MovieReportRow row = rowsByMovie.get(booking.getMovieTitle());
            if (row == null) {
                row = new MovieReportRow(booking.getMovieTitle());
                rowsByMovie.put(booking.getMovieTitle(), row);
            }
            row.addBooking(booking.getTotalAmount());
        }
        List<MovieReportRow> rows = new ArrayList<>(rowsByMovie.values());
        rows.sort((left, right) -> Double.compare(right.getRevenue(), left.getRevenue()));

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Movie Report");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        chooser.setInitialFileName("cinema-movie-report-" + LocalDate.now() + ".csv");
        File file = chooser.showSaveDialog(contentArea.getScene().getWindow());
        if (file == null) {
            return;
        }
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        StringBuilder csv = new StringBuilder("Movie,Bookings,Revenue (Rs)\r\n");
        for (MovieReportRow row : rows) {
            appendCsvValue(csv, row.getMovieTitle());
            csv.append(',');
            appendCsvValue(csv, String.valueOf(row.getBookingCount()));
            csv.append(',');
            appendCsvValue(csv, String.format("%.2f", row.getRevenue()));
            csv.append("\r\n");
        }
        try {
            Files.write(file.toPath(), csv.toString().getBytes(StandardCharsets.UTF_8));
            showAlert(Alert.AlertType.INFORMATION, "Export Complete", "Movie report exported to " + file.getName() + ".");
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Export Failed", "Could not write the report file: " + ex.getMessage());
        }
    }

    private void appendCsvValue(StringBuilder csv, String value) {
        String safeValue = value == null ? "" : value;
        int firstNonWhitespace = 0;
        while (firstNonWhitespace < safeValue.length()
                && Character.isWhitespace(safeValue.charAt(firstNonWhitespace))) {
            firstNonWhitespace++;
        }
        if (firstNonWhitespace < safeValue.length()
                && "=+-@".indexOf(safeValue.charAt(firstNonWhitespace)) >= 0) {
            safeValue = "'" + safeValue;
        }
        csv.append('"').append(safeValue.replace("\"", "\"\"")).append('"');
    }

    private static final class MovieReportRow {
        private final String movieTitle;
        private int bookingCount;
        private double revenue;

        private MovieReportRow(String movieTitle) {
            this.movieTitle = movieTitle;
        }

        private void addBooking(double amount) {
            bookingCount++;
            revenue += amount;
        }

        public String getMovieTitle() { return movieTitle; }
        public int getBookingCount() { return bookingCount; }
        public double getRevenue() { return revenue; }
        public String getFormattedRevenue() { return String.format("%.2f", revenue); }
    }

    private Node createRoomsAndSeatingView() {
        VBox root = new VBox(14);

        HBox heading = new HBox(10);
        heading.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Cinema Floor & Room Map");
        title.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addRoom = new Button("＋ Add Room");
        addRoom.setDisable(!dbConnected);
        addRoom.setOnAction(e -> showRoomDialog(null));
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> {
            if (dbConnected) {
                try {
                    movies = DatabaseManager.loadMovies();
                    rooms = DatabaseManager.loadRooms();
                } catch (SQLException ex) {
                    showAlert(Alert.AlertType.ERROR, "Room Map Error", "Could not refresh rooms: " + ex.getMessage());
                }
            }
            navigateTo("Rooms & Seating");
        });
        heading.getChildren().addAll(title, spacer, addRoom, refresh);

        Label intro = new Label(
            "Assign each scheduled movie to a screening room and configure its rows and columns. " +
            "A layout cannot be reduced below seats already used by bookings."
        );
        intro.setWrapText(true);
        intro.setStyle("-fx-text-fill: " + TEXT_MUTED + ";");

        VBox floors = new VBox(16);
        Map<String, TilePane> floorMaps = new LinkedHashMap<>();
        for (CinemaRoom room : rooms) {
            TilePane floorMap = floorMaps.get(room.getFloorName());
            if (floorMap == null) {
                floorMap = new TilePane();
                floorMap.setHgap(12);
                floorMap.setVgap(12);
                floorMap.setPrefColumns(3);
                floorMaps.put(room.getFloorName(), floorMap);
            }

            VBox roomCard = new VBox(10);
            roomCard.setPrefWidth(300);
            roomCard.setMinWidth(260);
            roomCard.setPadding(new Insets(14));
            roomCard.setStyle(surfaceCardStyle());

            Label roomName = new Label(room.getName());
            roomName.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");
            Label layout = new Label(
                room.getSeatRows() + " rows × " + room.getSeatColumns() +
                " columns · " + (room.getSeatRows() * room.getSeatColumns()) + " seats"
            );
            layout.setStyle("-fx-text-fill: " + TEXT_SECONDARY + ";");

            VBox schedule = new VBox(5);
            List<Movie> assignedMovies = new ArrayList<>();
            for (Movie movie : movies) {
                if (movie.getRoomId() == room.getId()) {
                    assignedMovies.add(movie);
                }
            }
            if (assignedMovies.isEmpty()) {
                Label none = new Label("No movies scheduled");
                none.setStyle("-fx-text-fill: " + TEXT_MUTED + ";");
                schedule.getChildren().add(none);
            } else {
                for (Movie movie : assignedMovies) {
                    Label scheduled = new Label(movie.getTitle() + " · " + movie.getShowDate() + " · " + movie.getShowTime());
                    scheduled.setWrapText(true);
                    scheduled.setStyle("-fx-text-fill: " + TEXT_SECONDARY + ";");
                    schedule.getChildren().add(scheduled);
                }
            }

            ComboBox<Movie> moviePicker = new ComboBox<>(FXCollections.observableArrayList(movies));
            moviePicker.setPromptText("Select a movie to assign");
            moviePicker.setMaxWidth(Double.MAX_VALUE);
            Button assign = new Button("Assign Movie");
            assign.setOnAction(e -> {
                Movie movie = moviePicker.getValue();
                if (movie == null) {
                    showAlert(Alert.AlertType.WARNING, "Select a Movie", "Choose a movie before assigning it.");
                    return;
                }
                if (dbConnected) {
                    try {
                        DatabaseManager.assignMovieToRoom(movie.getId(), room.getId());
                        movies = DatabaseManager.loadMovies();
                    } catch (SQLException ex) {
                        showAlert(Alert.AlertType.ERROR, "Assignment Failed", ex.getMessage());
                        return;
                    }
                } else {
                    movie.setRoomId(room.getId());
                }
                navigateTo("Rooms & Seating");
            });

            Button edit = new Button("Edit Room / Seat Layout");
            edit.setMaxWidth(Double.MAX_VALUE);
            edit.setDisable(!dbConnected);
            edit.setOnAction(e -> showRoomDialog(room));

            roomCard.getChildren().addAll(roomName, layout, new Separator(), schedule, moviePicker, assign, edit);
            floorMap.getChildren().add(roomCard);
        }

        for (Map.Entry<String, TilePane> floor : floorMaps.entrySet()) {
            Label floorTitle = new Label(floor.getKey());
            floorTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
            floors.getChildren().addAll(floorTitle, floor.getValue());
        }
        if (floorMaps.isEmpty()) {
            floors.getChildren().add(new Label("No cinema rooms are configured."));
        }

        if (!dbConnected) {
            Label offline = new Label("The local database is unavailable: room creation and layout edits are disabled. Movie reassignment is temporary and will not be saved.");
            offline.setWrapText(true);
            offline.setStyle("-fx-text-fill: " + ACCENT_GOLD + ";");
            root.getChildren().addAll(heading, intro, offline, floors);
        } else {
            root.getChildren().addAll(heading, intro, floors);
        }

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG_APP + "; -fx-background-color: transparent; -fx-border-color: transparent;");
        return scroll;
    }

    private void showRoomDialog(CinemaRoom existingRoom) {
        if (!dbConnected) {
            showAlert(Alert.AlertType.WARNING, "Database Required", "Room and seat-layout changes require the local database file.");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle(existingRoom == null ? "Add Cinema Room" : "Edit Cinema Room");
        dialog.getIcons().add(appIcon);
        dialog.initOwner(contentArea.getScene().getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);

        TextField name = new TextField(existingRoom == null ? "" : existingRoom.getName());
        name.setPromptText("e.g. Screen 5");
        name.setStyle(inputStyle());
        TextField floor = new TextField(existingRoom == null ? "Ground Floor" : existingRoom.getFloorName());
        floor.setPromptText("e.g. First Floor");
        floor.setStyle(inputStyle());
        TextField rows = new TextField(existingRoom == null ? "5" : String.valueOf(existingRoom.getSeatRows()));
        rows.setStyle(inputStyle());
        TextField columns = new TextField(existingRoom == null ? "6" : String.valueOf(existingRoom.getSeatColumns()));
        columns.setStyle(inputStyle());

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(10);
        fields.addRow(0, new Label("Room name"), name);
        fields.addRow(1, new Label("Floor"), floor);
        fields.addRow(2, new Label("Seat rows (1-26)"), rows);
        fields.addRow(3, new Label("Seat columns (1-30)"), columns);
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(135);
        ColumnConstraints inputs = new ColumnConstraints();
        inputs.setHgrow(Priority.ALWAYS);
        fields.getColumnConstraints().addAll(labels, inputs);

        Label preview = new Label();
        preview.setStyle("-fx-text-fill: " + ACCENT_GOLD + ";");
        Runnable refreshPreview = () -> {
            try {
                int rowCount = Integer.parseInt(rows.getText().trim());
                int columnCount = Integer.parseInt(columns.getText().trim());
                preview.setText("Preview: " + rowCount + " × " + columnCount + " = " + (rowCount * columnCount) + " seats");
            } catch (NumberFormatException ex) {
                preview.setText("Enter valid row and column counts to preview the layout.");
            }
        };
        rows.textProperty().addListener((obs, oldValue, newValue) -> refreshPreview.run());
        columns.textProperty().addListener((obs, oldValue, newValue) -> refreshPreview.run());
        refreshPreview.run();

        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> dialog.close());
        Button save = new Button("Save Room Layout");
        save.setDefaultButton(true);
        save.setStyle(
            "-fx-background-color: " + ACCENT_ORANGE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
            "-fx-background-radius: 6; -fx-padding: 8 16 8 16; -fx-cursor: hand;"
        );
        save.setOnAction(e -> {
            try {
                int rowCount = Integer.parseInt(rows.getText().trim());
                int columnCount = Integer.parseInt(columns.getText().trim());
                if (existingRoom == null) {
                    DatabaseManager.createRoom(name.getText(), floor.getText(), rowCount, columnCount);
                } else {
                    DatabaseManager.updateRoom(existingRoom, name.getText(), floor.getText(), rowCount, columnCount);
                }
                rooms = DatabaseManager.loadRooms();
                dialog.close();
                navigateTo("Rooms & Seating");
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Invalid Layout", "Rows and columns must be whole numbers.");
            } catch (SQLException ex) {
                showAlert(Alert.AlertType.ERROR, "Could Not Save Room", ex.getMessage());
            }
        });

        HBox actions = new HBox(8, cancel, save);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox form = new VBox(14, new Label(existingRoom == null ? "Add a cinema room" : "Configure room and seating"), fields, preview, actions);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: " + BG_SURFACE + ";");
        Scene scene = new Scene(form, 500, 330);
        applyDarkTheme(scene);
        dialog.setScene(scene);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    // ==================== SECTION 6: ABOUT & TEAM ====================
    private Node createAboutView() {
        VBox root = new VBox(16);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20));

        VBox card = new VBox(14);
        card.setMaxWidth(720);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setStyle(surfaceCardStyle());

        Label tag = new Label("DATABASE PROJECT");
        tag.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_GOLD + ";");

        Label title = new Label("CINEMA BOOKING MANAGEMENT SYSTEM");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label tech = new Label("Built with JavaFX 17  •  SQLite local database  •  Maven");
        tech.setStyle("-fx-font-size: 13px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        Separator sep = new Separator();
        sep.setMaxWidth(520);

        Label devTitle = new Label("DEVELOPED BY");
        devTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_ORANGE + ";");

        Label dev1 = new Label("PROJECT TEAM MEMBER 1");
        dev1.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label dev2 = new Label("PROJECT TEAM MEMBER 2");
        dev2.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        VBox schemaBox = new VBox(6);
        schemaBox.setMaxWidth(560);
        schemaBox.setPadding(new Insets(14));
        schemaBox.setStyle(
            "-fx-background-color: " + BG_SUBTLE + ";" +
            "-fx-border-color: " + BORDER_LIGHT + "; -fx-border-radius: 8; -fx-background-radius: 8;"
        );
        Label sTitle = new Label("Local SQLite Database (data/cinebook.db)");
        sTitle.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Label s1 = new Label("• dbo.Movies — Movie catalog with showtime, price, and screening-room assignment");
        Label s2 = new Label("• dbo.Bookings — Transaction header with Foreign Key to Movies");
        Label s3 = new Label("• dbo.BookedSeats — Seat reservations with UNIQUE(movie_id, seat_label)");
        Label s4 = new Label("• dbo.CinemaRooms — Floor, room, and configurable seat-layout definitions");
        for (Label l : new Label[]{s1, s2, s3}) {
            l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");
        }
        s4.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");
        schemaBox.getChildren().addAll(sTitle, s1, s2, s3, s4);

        card.getChildren().addAll(tag, title, tech, sep, devTitle, dev1, dev2, schemaBox);
        root.getChildren().add(card);
        return root;
    }

    // ==================== CORE BOOKING & POSTER HELPERS ====================
    private void selectMovie(Movie movie) {
        selectedMovie = movie;
        for (VBox card : movieCardNodes) {
            boolean isSelected = card.getUserData() == movie;
            card.setStyle(cardStyle(isSelected));
        }

        updateFeaturedBanner(movie);

        CinemaRoom room = roomForMovie(movie);
        hall = new CinemaHall(room.getSeatRows(), room.getSeatColumns());
        if (dbConnected && selectedMovie != null) {
            loadBookedSeatsFromDatabase(selectedMovie);
        }
        currentSelectedSeats.clear();
        updateTotal();
        generateSeatGrid();
        if (receiptArea != null) {
            receiptArea.clear();
        }
    }

    private void updateFeaturedBanner(Movie movie) {
        if (featuredBanner == null) {
            return;
        }
        featuredBanner.getChildren().clear();
        Node poster = createPosterView(movie, 74, 104);

        VBox details = new VBox(5);
        Label nowShowing = new Label("SELECTED MOVIE");
        nowShowing.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_GOLD + ";");

        Label title = new Label(movie.getTitle());
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label meta = new Label(
            "Genre: " + movie.getGenre() + "   |   Duration: " + movie.getDurationMinutes() +
            " mins   |   Showtime: " + movie.getShowTime() + "   |   Date: " + movie.getShowDate() +
            "   |   Room: " + roomNameFor(movie.getRoomId())
        );
        meta.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        Label price = new Label(String.format("Ticket Price: Rs %.2f per seat", movie.getTicketPrice()));
        price.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #34d399;");

        details.getChildren().addAll(nowShowing, title, meta, price);
        featuredBanner.getChildren().addAll(poster, details);
    }

    private Node createPosterView(Movie movie, double width, double height) {
        String slug = toPosterSlug(movie.getTitle());
        List<String> candidates = new ArrayList<>();
        String storedPosterPath = normalizePosterPath(movie.getPosterPath());
        if (storedPosterPath != null) {
            candidates.add("/" + storedPosterPath);
        }
        candidates.add("/images/" + slug + ".png");
        candidates.add("/images/" + slug + ".jpg");
        candidates.add("/images/" + slug.split("_")[0] + ".png");
        candidates.add("/images/" + slug.split("_")[0] + ".jpg");

        for (String path : candidates) {
            try (InputStream stream = App.class.getResourceAsStream(path)) {
                if (stream != null) {
                    Image image = new Image(stream);
                    if (!image.isError() && image.getWidth() > 0 && image.getHeight() > 0) {
                        return createPosterFrame(image, width, height);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        if (storedPosterPath != null) {
            try {
                Path workingDirectory = Paths.get(System.getProperty("user.dir")).normalize();
                Path[] roots = {
                    workingDirectory,
                    workingDirectory.resolve("src").resolve("main").resolve("resources").normalize()
                };
                for (Path root : roots) {
                    Path diskPath = root.resolve(storedPosterPath).normalize();
                    if (diskPath.startsWith(root) && Files.isRegularFile(diskPath)) {
                        Image image = new Image(diskPath.toUri().toString());
                        if (!image.isError() && image.getWidth() > 0 && image.getHeight() > 0) {
                            return createPosterFrame(image, width, height);
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // Stylish genre-colored fallback poster badge for movies without an image file yet
        String gradient;
        switch (movie.getGenre().toLowerCase()) {
            case "action":
                gradient = "linear-gradient(to bottom right, #dc3d56, #631d2a)";
                break;
            case "sci-fi":
                gradient = "linear-gradient(to bottom right, #ff742b, #782b25)";
                break;
            case "thriller":
                gradient = "linear-gradient(to bottom right, #393943, #15151b)";
                break;
            case "animation":
                gradient = "linear-gradient(to bottom right, #ff9b45, #d94b32)";
                break;
            default:
                gradient = "linear-gradient(to bottom right, #e23d5a, #64233d)";
                break;
        }

        StackPane fallback = new StackPane();
        fallback.setPrefSize(width, height);
        fallback.setMinSize(width, height);
        fallback.setMaxSize(width, height);
        fallback.setStyle("-fx-background-color: " + gradient + "; -fx-background-radius: 6;");

        VBox textBox = new VBox(2);
        textBox.setAlignment(Pos.CENTER);
        textBox.setPadding(new Insets(4));

        String initials = buildInitials(movie.getTitle());
        Label mono = new Label(initials);
        mono.setStyle("-fx-font-size: " + (height >= 100 ? "18px" : "13px") + "; -fx-font-weight: bold; -fx-text-fill: white;");

        Label tag = new Label(movie.getGenre().toUpperCase());
        tag.setStyle("-fx-font-size: 8px; -fx-font-weight: bold; -fx-text-fill: rgba(255,255,255,0.85);");

        textBox.getChildren().addAll(mono, tag);
        fallback.getChildren().add(textBox);
        return fallback;
    }

    private String normalizePosterPath(String posterPath) {
        if (posterPath == null) {
            return null;
        }
        String normalized = posterPath.replace('\\', '/');
        if (!normalized.startsWith("images/") || normalized.contains("../") || normalized.contains("/..")) {
            return null;
        }
        return normalized;
    }

    private Node createPosterFrame(Image image, double width, double height) {
        ImageView view = new ImageView(image);
        double imageRatio = image.getWidth() / image.getHeight();
        double frameRatio = width / height;
        if (imageRatio > frameRatio) {
            view.setFitHeight(height);
        } else {
            view.setFitWidth(width);
        }
        view.setPreserveRatio(true);

        StackPane frame = new StackPane(view);
        frame.setAlignment(Pos.CENTER);
        frame.setPrefSize(width, height);
        frame.setMinSize(width, height);
        frame.setMaxSize(width, height);
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        frame.setClip(clip);
        return frame;
    }

    private String toPosterSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    private String buildInitials(String title) {
        String[] words = title.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty() && Character.isLetterOrDigit(w.charAt(0))) {
                sb.append(Character.toUpperCase(w.charAt(0)));
                if (sb.length() == 3) break;
            }
        }
        return sb.toString();
    }

    private void initData() {
        try {
            DatabaseManager.initializeDatabase();
            movies = DatabaseManager.loadMovies();
            rooms = DatabaseManager.loadRooms();
            dbConnected = true;
            dbErrorMessage = null;
        } catch (SQLException ex) {
            dbConnected = false;
            dbErrorMessage = ex.getMessage();
            movies = DatabaseManager.getDefaultMovieList();
            rooms = DatabaseManager.getDefaultRooms();
        }
        hall = new CinemaHall(5, 6);
    }

    private CinemaRoom roomForMovie(Movie movie) {
        for (CinemaRoom room : rooms) {
            if (room.getId() == movie.getRoomId()) {
                return room;
            }
        }
        return rooms.isEmpty() ? new CinemaRoom(1, "Screen 1", "Ground Floor", 5, 6) : rooms.get(0);
    }

    private String roomNameFor(int roomId) {
        for (CinemaRoom room : rooms) {
            if (room.getId() == roomId) {
                return room.getName();
            }
        }
        return "Screen " + roomId;
    }

    private void loadBookedSeatsFromDatabase(Movie movie) {
        hall.resetSeats();
        try {
            List<String> bookedSeats = DatabaseManager.loadBookedSeatsForMovie(movie.getId());
            for (String seat : bookedSeats) {
                int row = seat.charAt(0) - 'A';
                int col = Integer.parseInt(seat.substring(1)) - 1;
                if (row >= 0 && row < hall.getRows() && col >= 0 && col < hall.getCols()) {
                    hall.bookSeat(row, col);
                }
            }
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load booked seats: " + ex.getMessage());
        }
    }

    private void generateSeatGrid() {
        if (seatGrid == null) {
            return;
        }
        seatGrid.getChildren().clear();

        for (int r = 0; r < hall.getRows(); r++) {
            char rowLetter = (char) ('A' + r);
            for (int c = 1; c <= hall.getCols(); c++) {
                String seatName = rowLetter + String.valueOf(c);
                ToggleButton seatButton = new ToggleButton(seatName);
                seatButton.setPrefSize(58, 44);

                if (hall.isSeatBooked(r, c - 1)) {
                    seatButton.setStyle(
                        "-fx-background-color: " + SEAT_BOOKED + "; -fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 6; -fx-opacity: 0.85;"
                    );
                    seatButton.setDisable(true);
                } else {
                    seatButton.setStyle(
                        "-fx-background-color: " + SEAT_AVAILABLE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 6; -fx-cursor: hand;"
                    );
                }

                seatButton.setOnAction(e -> {
                    if (seatButton.isSelected()) {
                        seatButton.setStyle(
                            "-fx-background-color: " + SEAT_SELECTED + "; -fx-text-fill: #0f172a; -fx-font-weight: bold;" +
                            "-fx-background-radius: 6; -fx-cursor: hand;"
                        );
                        currentSelectedSeats.add(seatName);
                    } else {
                        seatButton.setStyle(
                            "-fx-background-color: " + SEAT_AVAILABLE + "; -fx-text-fill: white; -fx-font-weight: bold;" +
                            "-fx-background-radius: 6; -fx-cursor: hand;"
                        );
                        currentSelectedSeats.remove(seatName);
                    }
                    updateTotal();
                });

                seatGrid.add(seatButton, c - 1, r);
            }
        }
    }

    private void updateTotal() {
        if (selectedSeatsLabel != null) {
            selectedSeatsLabel.setText(
                currentSelectedSeats.isEmpty()
                    ? "Selected Seats: None"
                    : "Selected Seats: " + String.join(", ", currentSelectedSeats)
            );
        }
        if (selectedMovie != null && totalLabel != null) {
            currentTotal = currentSelectedSeats.size() * selectedMovie.getTicketPrice();
            totalLabel.setText(String.format("Total Amount: Rs %.2f", currentTotal));
        }
    }

    private void handleBooking() {
        if (currentSelectedSeats.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select at least one seat first.");
            return;
        }

        String cardNum = cardField.getText();
        boolean paymentSuccess = PaymentManager.processPayment(cardNum, currentTotal);

        if (!paymentSuccess) {
            showAlert(Alert.AlertType.ERROR, "Payment Failed", "Invalid Card Details! Ensure input length is at least 12 digits.");
            return;
        }

        Booking finalBooking;
        if (dbConnected) {
            try {
                String nextId = DatabaseManager.generateNextBookingId();
                finalBooking = new Booking(nextId, selectedMovie, new ArrayList<>(currentSelectedSeats));
                finalBooking.setPaid(true);
                DatabaseManager.saveBooking(finalBooking);
            } catch (SQLException ex) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Could not save booking to the local database: " + ex.getMessage());
                return;
            }
        } else {
            finalBooking = new Booking(selectedMovie, new ArrayList<>(currentSelectedSeats));
            finalBooking.setPaid(true);
        }

        for (String seat : currentSelectedSeats) {
            int row = seat.charAt(0) - 'A';
            int col = Integer.parseInt(seat.substring(1)) - 1;
            hall.bookSeat(row, col);
        }

        StringBuilder receipt = new StringBuilder();
        receipt.append("==============================\n");
        receipt.append("     CINEBOOK E-TICKET        \n");
        receipt.append("==============================\n");
        receipt.append("Booking ID : ").append(finalBooking.getBookingID()).append("\n");
        receipt.append("Movie      : ").append(finalBooking.getMovie().getTitle()).append("\n");
        receipt.append("Showtime   : ").append(finalBooking.getMovie().getShowTime()).append("\n");
        receipt.append("Show Date  : ").append(finalBooking.getMovie().getShowDate()).append("\n");
        receipt.append("Seats      : ").append(finalBooking.getSelectedSeats()).append("\n");
        receipt.append("Total Paid : Rs ").append(String.format("%.2f", finalBooking.getTotalAmount())).append("\n");
        receipt.append("Status     : CONFIRMED / PAID\n");
        receipt.append("==============================\n");
        receipt.append("    THANK YOU FOR BOOKING!    ");

        receiptArea.setText(receipt.toString());
        showAlert(Alert.AlertType.INFORMATION, "Booking Confirmed", "Tickets booked successfully! ID: " + finalBooking.getBookingID());

        currentSelectedSeats.clear();
        cardField.clear();
        updateTotal();
        generateSeatGrid();
    }

    private String surfaceCardStyle() {
        return "-fx-background-color: " + BG_SURFACE + ";" +
               "-fx-border-color: " + BORDER_LIGHT + "; -fx-border-radius: 10; -fx-background-radius: 10;";
    }

    private String inputStyle() {
        return "-fx-background-color: " + BG_SURFACE + "; -fx-text-fill: " + TEXT_PRIMARY + ";" +
               "-fx-prompt-text-fill: " + TEXT_MUTED + "; -fx-border-color: " + BORDER_INPUT + ";" +
               "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 7;";
    }

    private String darkThemeStylesheet() {
        java.net.URL stylesheet = App.class.getResource("/styles/dark-theme.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Missing dark theme stylesheet: /styles/dark-theme.css");
        }
        return stylesheet.toExternalForm();
    }

    private void applyDarkTheme(Scene scene) {
        scene.getStylesheets().add(darkThemeStylesheet());
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.getDialogPane().getStylesheets().add(darkThemeStylesheet());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
