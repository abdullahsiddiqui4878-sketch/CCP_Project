import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

class Node {
    int id;
    String type;
    String description;
    String date;
    String status;
    Node next;

    Node(int id, String type, String description, String date, String status) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.date = date;
        this.status = status;
        this.next = null;
    }
}

public class MainnApp extends Application {

    private Node head = null;

    private TextField idField;
    private ComboBox<String> typeBox;
    private TextArea descriptionArea;
    private TextField dateField;
    private ComboBox<String> statusBox;
    private TableView<Node> table;
    private Label summaryLabel;
    private Label messageLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Cyber Incident Tracking System");

        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        root.setLeft(buildForm());
        root.setCenter(buildTable());
        root.setBottom(buildFooter());

        Scene scene = new Scene(root, 980, 620);
        stage.setScene(scene);
        stage.setMinWidth(860);
        stage.setMinHeight(560);
        stage.show();

        refreshTable();
    }

    private HBox buildHeader() {
        Label title = new Label("CYBER INCIDENT TRACKING SYSTEM");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label subtitle = new Label("Linked-list incident register");
        subtitle.setStyle("-fx-text-fill: #c5d4e8; -fx-font-size: 12px;");

        VBox titles = new VBox(4, title, subtitle);
        HBox header = new HBox(titles);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: #0f2744;");
        return header;
    }

    private VBox buildForm() {
        idField = new TextField();
        idField.setPromptText("e.g. 101");

        typeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Phishing", "Malware", "Hacking"));
        typeBox.setPromptText("Select type");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("What happened?");
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);

        dateField = new TextField();
        dateField.setPromptText("e.g. 2026-12-03");

        statusBox = new ComboBox<>(FXCollections.observableArrayList(
                "Pending", "Investigating", "Resolved"));
        statusBox.setPromptText("Select status");
        statusBox.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(label("Incident ID"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(label("Type"), 0, 1);
        grid.add(typeBox, 1, 1);
        grid.add(label("Description"), 0, 2);
        grid.add(descriptionArea, 1, 2);
        grid.add(label("Reported Date"), 0, 3);
        grid.add(dateField, 1, 3);
        grid.add(label("Status"), 0, 4);
        grid.add(statusBox, 1, 4);
        GridPane.setHgrow(idField, Priority.ALWAYS);

        Button addButton = button("Add Incident", "#1d4e89");
        Button updateButton = button("Update Status", "#0f6e6e");
        Button searchButton = button("Search", "#3d5a80");
        Button deleteButton = button("Delete", "#9b2335");
        Button clearButton = button("Clear Form", "#5c6770");

        addButton.setOnAction(e -> addIncident());
        updateButton.setOnAction(e -> updateIncident());
        searchButton.setOnAction(e -> searchIncident());
        deleteButton.setOnAction(e -> deleteIncident());
        clearButton.setOnAction(e -> clearForm());

        HBox row1 = new HBox(8, addButton, updateButton);
        HBox row2 = new HBox(8, searchButton, deleteButton);
        HBox row3 = new HBox(8, clearButton);

        VBox form = new VBox(14, sectionTitle("Incident Details"), grid, row1, row2, row3);
        form.setPadding(new Insets(16));
        form.setPrefWidth(390);
        form.setStyle("-fx-background-color: #f4f7fb;");
        return form;
    }

    private VBox buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No incidents found"));

        TableColumn<Node, Integer> idCol = new TableColumn<>("Incident ID");
        idCol.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().id));
        idCol.setMaxWidth(110);

        TableColumn<Node, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type));
        typeCol.setMaxWidth(130);

        TableColumn<Node, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().description));

        TableColumn<Node, String> dateCol = new TableColumn<>("Reported Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().date));
        dateCol.setMaxWidth(140);

        TableColumn<Node, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status));
        statusCol.setMaxWidth(130);
        statusCol.setCellFactory(col -> new TableCell<Node, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                switch (item) {
                    case "Pending":
                        setStyle("-fx-text-fill: #b86e00; -fx-font-weight: bold;");
                        break;
                    case "Investigating":
                        setStyle("-fx-text-fill: #1d4e89; -fx-font-weight: bold;");
                        break;
                    case "Resolved":
                        setStyle("-fx-text-fill: #1b7a3a; -fx-font-weight: bold;");
                        break;
                    default:
                        setStyle("");
                        break;
                }
            }
        });

        table.getColumns().add(idCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(descriptionCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(statusCol);

        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldNode, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });

        VBox box = new VBox(10, sectionTitle("All Incidents"), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        box.setPadding(new Insets(16));
        return box;
    }

    private HBox buildFooter() {
        summaryLabel = new Label();
        summaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f2744;");

        messageLabel = new Label("Ready");
        messageLabel.setStyle("-fx-text-fill: #3d5a80;");

        HBox footer = new HBox(20, summaryLabel, messageLabel);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 16, 10, 16));
        footer.setStyle("-fx-background-color: #e7eef6; -fx-border-color: #d0dbe8; -fx-border-width: 1 0 0 0;");
        HBox.setHgrow(messageLabel, Priority.ALWAYS);
        return footer;
    }

    private void addIncident() {
        Integer id = readId();
        if (id == null) {
            return;
        }
        if (searchNode(id) != null) {
            showMessage("Incident ID already exists.", true);
            return;
        }

        String type = typeBox.getValue();
        String description = descriptionArea.getText().trim();
        String date = dateField.getText().trim();
        String status = statusBox.getValue();

        if (type == null || description.isEmpty() || date.isEmpty() || status == null) {
            showMessage("Fill in type, description, date, and status.", true);
            return;
        }

        Node newNode = new Node(id, type, description, date, status);

        if (head == null) {
            head = newNode;
        } else {
            Node temp = head;
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newNode;
        }

        refreshTable();
        selectById(id);
        showMessage("Incident added successfully.", false);
    }

    private void searchIncident() {
        Integer id = readId();
        if (id == null) {
            return;
        }

        Node temp = searchNode(id);
        if (temp == null) {
            table.getSelectionModel().clearSelection();
            showMessage("Incident not found.", true);
            return;
        }

        fillForm(temp);
        selectById(id);
        showMessage("Incident found.", false);
    }

    private void updateIncident() {
        Integer id = readId();
        if (id == null) {
            return;
        }

        Node temp = searchNode(id);
        if (temp == null) {
            showMessage("Incident not found.", true);
            return;
        }

        String status = statusBox.getValue();
        if (status == null) {
            showMessage("Select the new status.", true);
            return;
        }

        temp.status = status;
        refreshTable();
        selectById(id);
        showMessage("Incident updated successfully. Status is now " + status + ".", false);
    }

    private void deleteIncident() {
        Integer id = readId();
        if (id == null) {
            return;
        }
        if (head == null) {
            showMessage("List is empty.", true);
            return;
        }
        if (searchNode(id) == null) {
            showMessage("Incident not found.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Incident");
        confirm.setHeaderText("Delete incident " + id + "?");
        confirm.setContentText("This removes the incident from the linked list.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        if (head.id == id) {
            head = head.next;
        } else {
            Node temp = head;
            while (temp.next != null && temp.next.id != id) {
                temp = temp.next;
            }
            if (temp.next == null) {
                showMessage("Incident not found.", true);
                return;
            }
            temp.next = temp.next.next;
        }

        clearForm();
        refreshTable();
        showMessage("Incident deleted successfully.", false);
    }

    private Node searchNode(int id) {
        Node temp = head;
        while (temp != null) {
            if (temp.id == id) {
                return temp;
            }
            temp = temp.next;
        }
        return null;
    }

    private void refreshTable() {
        javafx.collections.ObservableList<Node> items = FXCollections.observableArrayList();
        Node temp = head;
        int pending = 0;
        int investigating = 0;
        int resolved = 0;

        while (temp != null) {
            items.add(temp);
            if ("Pending".equals(temp.status)) {
                pending++;
            } else if ("Investigating".equals(temp.status)) {
                investigating++;
            } else if ("Resolved".equals(temp.status)) {
                resolved++;
            }
            temp = temp.next;
        }

        table.setItems(items);
        summaryLabel.setText("Total: " + items.size()
                + "    Pending: " + pending
                + "    Investigating: " + investigating
                + "    Resolved: " + resolved);
    }

    private void selectById(int id) {
        for (Node node : table.getItems()) {
            if (node.id == id) {
                table.getSelectionModel().select(node);
                table.scrollTo(node);
                return;
            }
        }
    }

    private void fillForm(Node node) {
        idField.setText(String.valueOf(node.id));
        typeBox.setValue(node.type);
        descriptionArea.setText(node.description);
        dateField.setText(node.date);
        statusBox.setValue(node.status);
    }

    private void clearForm() {
        idField.clear();
        typeBox.setValue(null);
        descriptionArea.clear();
        dateField.clear();
        statusBox.setValue(null);
        table.getSelectionModel().clearSelection();
        messageLabel.setText("Form cleared");
        messageLabel.setStyle("-fx-text-fill: #3d5a80;");
    }

    private Integer readId() {
        String text = idField.getText().trim();
        if (text.isEmpty()) {
            showMessage("Enter an incident ID.", true);
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            showMessage("Incident ID must be a whole number.", true);
            return null;
        }
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setStyle(error
                ? "-fx-text-fill: #9b2335; -fx-font-weight: bold;"
                : "-fx-text-fill: #1b7a3a; -fx-font-weight: bold;");

        Alert alert = new Alert(error ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(error ? "Check the form" : "Cyber Incident Tracking System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Label label(String text) {
        Label result = new Label(text);
        result.setStyle("-fx-text-fill: #243447;");
        return result;
    }

    private Label sectionTitle(String text) {
        Label result = new Label(text);
        result.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f2744;");
        return result;
    }

    private Button button(String text, String color) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: " + color + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 4;"
                + "-fx-cursor: hand;");
        return button;
    }
}