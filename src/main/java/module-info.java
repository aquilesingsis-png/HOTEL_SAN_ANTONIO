module untrm.hotel.san.antonio {
    requires java.desktop;
    requires java.logging;
    requires java.net.http;
    requires java.prefs;
    requires java.sql;

    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;

    requires com.google.gson;
    requires com.google.zxing;
    requires com.google.zxing.javase;
    requires com.zaxxer.hikari;
    requires mysql.connector.j;
    requires bcrypt;
    requires com.sun.jna;
    requires com.sun.jna.platform;
    requires webcam.capture;

    exports untrm.hotel_san_antonio;

    opens untrm.hotel_san_antonio.controlador to javafx.fxml;
}
