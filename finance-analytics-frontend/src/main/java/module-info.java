module org.example.financeanalyticsfrontend {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens org.example.financeanalyticsfrontend to javafx.fxml, com.fasterxml.jackson.databind;

    exports org.example.financeanalyticsfrontend;
}