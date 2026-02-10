module edu.masanz.da.dcrof.djlcvrecobjfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.slf4j;
    requires ai.djl.api;
    requires java.desktop;

    opens edu.masanz.da.dcrof to javafx.fxml;
    exports edu.masanz.da.dcrof.app;
    opens edu.masanz.da.dcrof.app to javafx.fxml;
    exports edu.masanz.da.dcrof.controller;
    opens edu.masanz.da.dcrof.controller to javafx.fxml;
}