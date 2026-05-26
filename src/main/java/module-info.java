module teoria.bancaenlinea {
    requires javafx.controls;
    requires javafx.fxml;

    opens teoria.bancaenlinea to javafx.fxml;
    exports teoria.bancaenlinea;
}
