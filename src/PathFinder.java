// PROG2 VT23, Inlämningsuppgift, del 2
// Grupp 222
// Martin Lönn Andersson malo2669

import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;

public class PathFinder extends Application {

    private Stage stage;
    private Scene scene;
    private BorderPane root;
    private Pane outputArea;
    private Button newPlaceButton;

    private final ListGraph<Place> graph = new ListGraph<>();

    private boolean changed = false;
    private boolean mapIsPresent = false;

    private Place selectedPlace1;
    private Place selectedPlace2;

    private SelectionClickHandler selectionClickHandler;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        // root
        root = new BorderPane();
        root.setStyle("-fx-font-size: 14");

        // vbox
        VBox vbox = new VBox();
        root.setTop(vbox);

        // menubar
        MenuBar menuBar = new MenuBar();
        menuBar.setId("menu");
        vbox.getChildren().add(menuBar);

        // filemenu
        Menu fileMenu = new Menu("File");
        fileMenu.setId("menuFile");
        menuBar.getMenus().add(fileMenu);

        MenuItem newMapItem = new MenuItem("New Map");
        newMapItem.setId("menuNewMap");
        fileMenu.getItems().add(newMapItem);
        newMapItem.setOnAction(new NewMapHandler());

        MenuItem openItem = new MenuItem("Open");
        openItem.setId("menuOpenFile");
        fileMenu.getItems().add(openItem);
        openItem.setOnAction(new OpenHandler());

        MenuItem saveItem = new MenuItem("Save");
        saveItem.setId("menuSaveFile");
        fileMenu.getItems().add(saveItem);
        saveItem.setOnAction(new SaveHandler());

        MenuItem saveImageItem = new MenuItem("Save Image");
        saveImageItem.setId("menuSaveImage");
        fileMenu.getItems().add(saveImageItem);
        saveImageItem.setOnAction(new SaveImageHandler());

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setId("menuExit");
        fileMenu.getItems().add(exitItem);
        exitItem.setOnAction(new ExitItemHandler());

        // buttons
        FlowPane controls = new FlowPane();
        vbox.getChildren().add(controls);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(5));
        controls.setHgap(5);

        Button findPathButton = new Button("Find Path");
        findPathButton.setId("btnFindPath");
        findPathButton.setOnAction(new FindPathHandler());

        Button showConnectionButton = new Button("Show Connection");
        showConnectionButton.setId("btnShowConnection");
        showConnectionButton.setOnAction(new ShowConnectionHandler());

        newPlaceButton = new Button("New Place");
        newPlaceButton.setId("btnNewPlace");
        newPlaceButton.setOnAction(new NewPlaceHandler());

        Button newConnectionButton = new Button("New Connection");
        newConnectionButton.setId("btnNewConnection");
        newConnectionButton.setOnAction(new NewConnectionHandler());

        Button changeConnectionButton = new Button("Change Connection");
        changeConnectionButton.setId("btnChangeConnection");
        changeConnectionButton.setOnAction(new ChangeConnectionHandler());

        controls.getChildren().addAll(findPathButton, showConnectionButton, newPlaceButton, newConnectionButton, changeConnectionButton);

        // handler för att klicka på noder
        selectionClickHandler = new SelectionClickHandler();

        // output area
        outputArea = new Pane();
        outputArea.setId("outputArea");
        root.setCenter(outputArea);

        // scene
        scene = new Scene(root, 700, 75);
        stage.setResizable(false);
        stage.setTitle("PathFinder");
        stage.setScene(scene);
        stage.setOnCloseRequest(new ExitHandler());
        stage.show();
    }

    class NewMapHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            if (changed) {
                Optional<ButtonType> answer = newAlert(Alert.AlertType.CONFIRMATION,
                                                        "Warning!",
                                                        null,
                                                        "Unsaved changes, continue anyway?")
                                                        .showAndWait();

                if (answer.isPresent() && answer.get() != ButtonType.OK) {
                    event.consume();
                } else {
                    newMap();
                }
            } else {
                newMap();
            }
        }
    }

    class OpenHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            if (changed) {
                Optional<ButtonType> answer = newAlert(Alert.AlertType.CONFIRMATION,
                                                        "Warning!",
                                                        null,
                                                        "Unsaved changes, continue anyway?").showAndWait();

                if (answer.isPresent() && answer.get() != ButtonType.OK) {
                    event.consume();
                } else {
                    openMap();
                }
            } else {
                openMap();
            }
        }
    }

    class SaveHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            save();
            changed = false;
        }
    }

    class SaveImageHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            try {
                WritableImage image = root.snapshot(null, null);
                BufferedImage bimage = SwingFXUtils.fromFXImage(image, null);
                ImageIO.write(bimage, "png", new File("capture.png"));

            } catch(IOException e) {
                newAlert(Alert.AlertType.ERROR, null, "I/O Error!", null);
            }
        }
    }

    class ExitItemHandler implements EventHandler<ActionEvent> {
        public void handle(ActionEvent event) {
            stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
        }
    }

    class ExitHandler implements EventHandler<WindowEvent> {
        @Override
        public void handle(WindowEvent event) {
            if (changed) {
                Optional<ButtonType> answer = newAlert(Alert.AlertType.CONFIRMATION,
                                                        "Warning!",
                                                        null,
                                                        "Unsaved changes, continue anyway?")
                                                        .showAndWait();

                if (answer.isPresent() && answer.get() != ButtonType.OK) {
                    event.consume();
                }
            }
        }
    }

    class SelectionClickHandler implements EventHandler<MouseEvent> {
        @Override
        public void handle(MouseEvent event) {
            Place p = (Place)event.getSource();

            if (selectedPlace1 == null && p != selectedPlace2) {
                selectedPlace1 = p;
                selectedPlace1.paintSelected();

            } else if (selectedPlace2 == null && p != selectedPlace1) {

                selectedPlace2 = p;
                selectedPlace2.paintSelected();

            } else if (p == selectedPlace1) {

                Objects.requireNonNull(selectedPlace1).paintDeselected();
                selectedPlace1 = null;

            } else if (p == selectedPlace2) {

                selectedPlace2.paintDeselected();
                selectedPlace2 = null;
            }
        }
    }

    class FindPathHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            if (mapIsPresent) {

                if (selectedPlace1 == null || selectedPlace2 == null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "Two places must be selected!", null).showAndWait();

                } else {
                    List<Edge<Place>> path = graph.getPath(selectedPlace1, selectedPlace2);

                    StringBuilder message = new StringBuilder();
                    int total = 0;

                    if (!(path == null)) {
                        for (Edge<Place> e : path) {
                            message.append(e.toString()).append("\n");
                            total += e.getWeight();
                        }
                    }

                    message.append("Total ").append(total);

                    newAlert(Alert.AlertType.INFORMATION, "Message", "The path from " + selectedPlace1 + " to " + selectedPlace2 + ":", message.toString()).showAndWait();
                }
            }
        }
    }

    class ShowConnectionHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            if (mapIsPresent) {

                if (selectedPlace1 == null || selectedPlace2 == null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "Two places must be selected!", null).showAndWait();

                } else if (graph.getEdgeBetween(selectedPlace1, selectedPlace2) == null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "A connection doesn't exist between these places!", null).showAndWait();

                } else {

                    String edgeName = graph.getEdgeBetween(selectedPlace1, selectedPlace2).getName();
                    String edgeWeight = Integer.toString(graph.getEdgeBetween(selectedPlace1, selectedPlace2).getWeight());

                    TextField edgeNameField = new TextField(edgeName);
                    edgeNameField.setEditable(false);

                    TextField edgeWeightField = new TextField(edgeWeight);
                    edgeWeightField.setEditable(false);

                    Alert alert = showConnectionAlert(edgeNameField, edgeWeightField);

                    alert.showAndWait();
                }
            }
        }
    }

    class NewPlaceHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {

            if (mapIsPresent) {
                scene.setCursor(Cursor.CROSSHAIR);
                newPlaceButton.setDisable(true);

                NewPlaceClickHandler newPlaceHandler = new NewPlaceClickHandler();
                outputArea.setOnMouseClicked(newPlaceHandler);

                changed = true;
            }
        }
    }

    class NewPlaceClickHandler implements EventHandler<MouseEvent> {
        @Override
        public void handle(MouseEvent event) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Name");

            GridPane grid = new GridPane();
            grid.setPadding(new Insets(10));
            grid.setAlignment(Pos.CENTER);
            grid.setHgap(5);
            grid.setVgap(5);

            TextField placeNameField = new TextField();
            grid.addRow(0, new Label("Name of place:"), placeNameField);

            alert.getDialogPane().setContent(grid);

            Optional<ButtonType> answer = alert.showAndWait();

            if (answer.isPresent() && answer.get() == ButtonType.OK) {

                if (placeNameField.getText().isEmpty()) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "Invalid name!", null).showAndWait();

                } else {

                    String placeName = placeNameField.getText();

                    Place p = new Place(placeName, event.getX(), event.getY());
                    p.setId(placeName);
                    p.setOnMouseClicked(selectionClickHandler);
                    graph.add(p);
                    outputArea.getChildren().add(p);
                }
            }
            scene.setCursor(Cursor.DEFAULT);
            newPlaceButton.setDisable(false);
            outputArea.setOnMouseClicked(null);
        }
    }

    class NewConnectionHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            if (mapIsPresent) {

                if (selectedPlace1 == null || selectedPlace2 == null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "Two places must be selected!", null).showAndWait();

                } else if (graph.getEdgeBetween(selectedPlace1, selectedPlace2) != null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "A connection already exists between these places!", null).showAndWait();

                } else {

                    TextField edgeNameField = new TextField();
                    TextField edgeWeightField = new TextField();

                    Alert alert = showConnectionAlert(edgeNameField, edgeWeightField);

                    Optional<ButtonType> answer = alert.showAndWait();

                    if (answer.isPresent() && answer.get() != ButtonType.OK) {
                        event.consume();
                    }

                    else if (edgeNameField.getText().isEmpty() || !(isNumber(edgeWeightField.getText()))) {

                        newAlert(Alert.AlertType.ERROR, "Error!", "Invalid name or time!", null).showAndWait();

                    } else {
                        String edgeName = edgeNameField.getText();
                        int edgeWeight  = Integer.parseInt(edgeWeightField.getText());

                        graph.connect(selectedPlace1, selectedPlace2, edgeName, edgeWeight);

                        EdgeLine edgeLine = new EdgeLine(selectedPlace1, selectedPlace2);
                        outputArea.getChildren().add(edgeLine);

                        changed = true;
                    }
                }
            }
        }
    }

    class ChangeConnectionHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent event) {
            if (mapIsPresent) {

                if (selectedPlace1 == null || selectedPlace2 == null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "Two places must be selected!", null).showAndWait();

                } else if (graph.getEdgeBetween(selectedPlace1, selectedPlace2) == null) {

                    newAlert(Alert.AlertType.ERROR, "Error!", "A connection doesn't exist between these places!", null).showAndWait();

                } else {

                    String edgeName = graph.getEdgeBetween(selectedPlace1, selectedPlace2).getName();

                    TextField edgeNameField = new TextField(edgeName);
                    edgeNameField.setDisable(true);

                    TextField edgeWeightField = new TextField();

                    Alert alert = showConnectionAlert(edgeNameField, edgeWeightField);

                    Optional<ButtonType> answer = alert.showAndWait();

                    if (answer.isPresent() && answer.get() != ButtonType.OK) {
                        event.consume();
                    }

                    else if (edgeWeightField.getText().isEmpty() || !(isNumber(edgeWeightField.getText()))) {

                        newAlert(Alert.AlertType.ERROR, "Error!", "Invalid time!", null).showAndWait();

                    } else {

                        int edgeWeight  = Integer.parseInt(edgeWeightField.getText());

                        graph.setConnectionWeight(selectedPlace1, selectedPlace2, edgeWeight);

                        changed = true;
                    }
                }
            }
        }
    }

    // rensar grafen & output area
    private void clearWindow() {
        graph.clear();
        outputArea.getChildren().clear();
        selectedPlace1 = selectedPlace2 = null;
    }

    // skapar bildbakgrunden
    private void setBackground(String fileName) {
        Image image = new Image(fileName);
        ImageView imageView = new ImageView(image);

        outputArea.getChildren().add(imageView);

        stage.setWidth(image.getWidth());
        stage.setHeight(image.getHeight());
    }

    // laddar in graf från en fil
    private void loadGraph() {
        try {
            Map<String, Place> cityToNode = new HashMap<>();

            FileReader reader = new FileReader("europa.graph");
            BufferedReader in = new BufferedReader(reader);

            String line;

            setBackground(in.readLine()); // första raden - bakgrunden

            // andra raden - innehåller info om alla noder
            line = in.readLine();
            String[] tokens = line.split(";");

            String name;
            double x;
            double y;

            for (int i = 0; i < tokens.length; i += 3) {
                name = tokens[i];
                x = Double.parseDouble(tokens[i + 1]);
                y = Double.parseDouble(tokens[i + 2]);

                Place node = new Place(name, x, y);
                node.setId(name);

                cityToNode.put(name, node);
                graph.add(node);
            }

            for (Place p : graph.getNodes()) {
                outputArea.getChildren().add(p);
                p.setOnMouseClicked(selectionClickHandler);
            }

            // resterande rader - info om kanter
            while ((line = in.readLine()) != null) {
                tokens = line.split(";");

                Place from = cityToNode.get(tokens[0]);
                Place to = cityToNode.get(tokens[1]);

                if (!(graph.pathExists(from, to))) {
                    String edgeName = tokens[2];
                    int edgeWeight = Integer.parseInt(tokens[3]);

                    graph.connect(from, to, edgeName, edgeWeight);

                    EdgeLine edgeLine = new EdgeLine(from, to);
                    outputArea.getChildren().add(edgeLine);
                }
            }

            reader.close();
            in.close();

        } catch(IOException e) {
            newAlert(Alert.AlertType.ERROR, "Error!", "I/O Error!", null).showAndWait();
        }
    }

    // sparar grafen till en fil
    private void save() {
        try {
            PrintWriter print = new PrintWriter("europa.graph");

            print.println("file:europa.gif");

            for (Place p : graph.getNodes()) {
                print.print(p.getName() + ";" + p.getX() + ";" + p.getY() + ";");
            }

            print.println();

            for (Place p : graph.getNodes()) {

                for (Edge<Place> e : graph.getEdgesFrom(p)) {
                    print.println(p.getName() + ";" + e.getDestination() + ";" + e.getName() + ";" + e.getWeight());
                }
            }

            print.close();
            changed = false;

        } catch (FileNotFoundException e) {
            newAlert(Alert.AlertType.ERROR, "Error!", "Can't open file!", null).showAndWait();
        }
    }

    // kollar om en sträng är en integer
    private boolean isNumber(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch(NumberFormatException e) {
            return false;
        }
    }

    // visar en alert
    private Alert newAlert(Alert.AlertType alertType, String title, String headerText, String contentText) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(headerText);
        alert.setContentText(contentText);
        return alert;
    }

    // visar en alert för en kant
    private Alert showConnectionAlert(TextField edgeNameField, TextField edgeWeightField) {
        Alert alert = newAlert(Alert.AlertType.CONFIRMATION, null, "Connection from " + selectedPlace1.getName() + " to " + selectedPlace2.getName(), null);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);

        grid.addRow(0, new Label("Name:"), edgeNameField);
        grid.addRow(1, new Label("Time:"), edgeWeightField);

        alert.getDialogPane().setContent(grid);

        return alert;
    }

    // skapar ny tom graf & fönster
    private void newMap() {
        clearWindow();
        setBackground("file:europa.gif");
        changed = true;
        mapIsPresent = true;
    }

    // öppnar graf från fil
    private void openMap() {
        clearWindow();
        loadGraph();
        changed = false;
        mapIsPresent = true;
    }

}