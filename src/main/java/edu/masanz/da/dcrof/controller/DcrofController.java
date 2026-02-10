package edu.masanz.da.dcrof.controller;

import edu.masanz.da.dcrof.dao.ObjDetDao;
import edu.masanz.da.dcrof.djl.ObjectDetection;
import edu.masanz.da.dcrof.dto.ObjetoDetectado;
import edu.masanz.da.dcrof.dto.Rect;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DcrofController {

    private static final Logger logger = LoggerFactory.getLogger(DcrofController.class);

    @FXML
    private StackPane stackPane;

    @FXML
    private Button loadButton;

    @FXML
    private Button detectButton;

    @FXML
    private Button showButton;

    @FXML
    private Button clearButton;

    @FXML
    private ToggleGroup modeToggleGroup;

    @FXML
    private RadioButton objectsRadioButton;

    @FXML
    private RadioButton classesRadioButton;

    @FXML
    private ListView<String> objectListView;

    @FXML
    private ScrollPane mainScrollPane;

    private double zoomFactor = 1.0;

    private String pathImage;

    private ImageView imageView;

    private Canvas canvas;

    private List<ObjetoDetectado> objetosDetectados;


    public void initialize() {

        objetosDetectados = new ArrayList<>();

        objectListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            logger.info("Selected item: " + newValue);
            selectItem(newValue);
        });

        modeToggleGroup.getSelectedToggle().selectedProperty().addListener((observableValue, aBoolean, value) -> {
                if (modeToggleGroup.getSelectedToggle() != null) {
                    logger.info("Selected mode: " + value);
                    if (value) {
                        selectItems(ObjDetDao.getNombresObjetosDetectados());
                    } else {
                        selectItems(ObjDetDao.getNombresClasesDetectadas());
                    }
                }
        });

        mainScrollPane.addEventFilter(ScrollEvent.ANY, event -> {
            if (event.isControlDown()) { // Solo hace zoom si mantienes CTRL
                double delta = event.getDeltaY();
                if (delta > 0) {
                    zoomFactor *= 1.1; // Zoom In
                } else {
                    zoomFactor /= 1.1; // Zoom Out
                }
                zoomFactor = Math.max(0.1, Math.min(zoomFactor, 10.0));// Limitar el zoom
                stackPane.setScaleX(zoomFactor);
                stackPane.setScaleY(zoomFactor);
                event.consume();// Consumir el evento
                Platform.runLater(() -> {
                    mainScrollPane.setHvalue(0.5);
                    mainScrollPane.setVvalue(0.5);
                });
            }
        });

    }

    @FXML
    void loadImage(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        FileChooser fc = new FileChooser();
        fc.setTitle("Select image");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.bmp")
        );
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            Image originalImage = new Image(file.toURI().toString());
            imageView = new ImageView(originalImage);
            stackPane.getChildren().clear();
            stackPane.getChildren().add(imageView);
            canvas = new Canvas(imageView.getLayoutBounds().getWidth(), imageView.getLayoutBounds().getHeight());
            stackPane.getChildren().add(canvas);
            pathImage = file.getAbsolutePath();
        }else {
            logger.warn("No se ha seleccionado ninguna imagen.");
        }
        zoomFactor = 1.0;
        stackPane.setScaleX(zoomFactor);
        stackPane.setScaleY(zoomFactor);

        Platform.runLater(() -> {
            mainScrollPane.setHvalue(0.5);
            mainScrollPane.setVvalue(0.5);
        });

    }

    @FXML
    void detectObjects(ActionEvent event) {
        try {
            objetosDetectados = ObjectDetection.getObjetosDetectados(pathImage);
            logger.info("detectObjects: {}", objetosDetectados.size());

            //showObjects(event);

            objectListView.getItems().clear();
            objectListView.getSelectionModel().clearSelection();

            if (objectsRadioButton.isSelected()){
                logger.info("Modo: Objetos");
                objectListView.getItems().addAll(ObjDetDao.getNombresObjetosDetectados());
            } else if (classesRadioButton.isSelected()) {
                logger.info("Modo: Clases");
                objectListView.getItems().addAll(ObjDetDao.getNombresClasesDetectadas());
            }

        } catch (Exception e) {
            logger.error("Error al detectar objetos: {}", e.getMessage());
        }

    }
    
    private void selectItem(String value) {
        if (objectsRadioButton.isSelected()){
            logger.info("Modo: Objetos");
            selectItemObject(value);
        } else if (classesRadioButton.isSelected()) {
            logger.info("Modo: Clases");
            selectItemClass(value);
        }
    }

    private void selectItemObject(String value) {
        if (value == null || value.trim().isEmpty()) { return; }
        int id = 0;
        try {
            String sId = value.trim().replaceAll("\s+", "").split("\\.")[0];
            id = Integer.parseInt(sId);
        } catch (NumberFormatException e) { }
        List<ObjetoDetectado> listObjDets = ObjDetDao.getObjetosDetectados(id);
        paint(listObjDets);
    }

    private void selectItemClass(String value) {
        if (value == null || value.trim().isEmpty()) { return; }
        String clase = value.trim().split("\\(")[0].trim();
        List<ObjetoDetectado> listObjDets = ObjDetDao.getObjetosDetectados(clase);
        paint(listObjDets);
    }

    private void selectItems(List<String> listItems) {
        objectListView.getItems().clear();
        objectListView.getSelectionModel().clearSelection();
        objectListView.getItems().addAll(listItems);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0,0, imageView.getLayoutBounds().getWidth(),imageView.getLayoutBounds().getHeight());
    }

    private void paint(List<ObjetoDetectado> listObjDets) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0,0, imageView.getLayoutBounds().getWidth(),imageView.getLayoutBounds().getHeight());
        gc.setStroke(Color.RED);
        int w = Math.max(1, (int) (imageView.getImage().getWidth()/250));
        gc.setLineWidth(w);

        logger.info("paint: {}", listObjDets.size());
        for (ObjetoDetectado objDet : listObjDets) {
            logger.info("Objeto detectado: {}", objDet.desc());
            Rect r = objDet.rect.copy(); // Copiamos el rectángulo para no modificar el original
            r.scale(imageView.getLayoutBounds().getWidth(),imageView.getLayoutBounds().getHeight());
            gc.strokeRect(r.left, r.top, r.width(), r.height());
        }

    }

    @FXML
    void showObjects(ActionEvent event) {
        paint(objetosDetectados);
    }

    @FXML
    void clearObjects(ActionEvent event) {
        canvas.getGraphicsContext2D().clearRect(0,0, imageView.getLayoutBounds().getWidth(),imageView.getLayoutBounds().getHeight());
        objectListView.getSelectionModel().clearSelection();
    }

}