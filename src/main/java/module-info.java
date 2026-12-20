module com.cinemabooking.cinemabookingsystem {
    requires javafx.controls;
    requires javafx.web;
    requires java.sql;
    requires jdk.httpserver;
    requires org.xerial.sqlitejdbc;
    opens com.cinemabooking.cinemabookingsystem to javafx.base;
    exports com.cinemabooking.cinemabookingsystem;
}
