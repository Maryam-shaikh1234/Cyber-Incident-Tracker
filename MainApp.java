import java.nio.charset.StandardCharsets;
import java.util.Base64;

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
import javafx.scene.layout.Region;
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

public class MainApp extends Application {

    // ---------- Cyber theme (embedded CSS, no extra file needed) ----------
    private static final String CSS = String.join("\n",
        ".root { -fx-background-color: #070b14; -fx-font-family: 'Segoe UI', 'Arial'; -fx-font-size: 13px; }",

        /* Header */
        ".header { -fx-background-color: linear-gradient(to right, #0a1224, #0d1f3c 60%, #0a1224);",
        "  -fx-border-color: #00e5ff; -fx-border-width: 0 0 2 0; }",
        ".title-label { -fx-text-fill: #00e5ff; -fx-font-size: 22px; -fx-font-weight: bold; -fx-font-family: 'Consolas', 'Courier New', monospace;",
        "  -fx-effect: dropshadow(gaussian, rgba(0,229,255,0.7), 12, 0.3, 0, 0); }",
        ".subtitle-label { -fx-text-fill: #6f8fb3; -fx-font-size: 11px; -fx-font-family: 'Consolas', 'Courier New', monospace; }",
        ".shield { -fx-text-fill: #00ff9c; -fx-font-size: 34px; -fx-effect: dropshadow(gaussian, rgba(0,255,156,0.8), 14, 0.3, 0, 0); }",

        /* Stat cards */
        ".stat-card { -fx-background-color: #0c1628; -fx-border-color: #1c3150; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 16 8 16; }",
        ".stat-value { -fx-font-size: 22px; -fx-font-weight: bold; -fx-font-family: 'Consolas', 'Courier New', monospace; }",
        ".stat-caption { -fx-text-fill: #6f8fb3; -fx-font-size: 10px; }",
        ".stat-total .stat-value { -fx-text-fill: #00e5ff; }",
        ".stat-pending .stat-value { -fx-text-fill: #ffb454; }",
        ".stat-investigating .stat-value { -fx-text-fill: #4da3ff; }",
        ".stat-resolved .stat-value { -fx-text-fill: #00ff9c; }",

        /* Form panel */
        ".form-panel { -fx-background-color: #0a111f; -fx-border-color: #16263d; -fx-border-width: 0 1 0 0; }",
        ".section-title { -fx-text-fill: #00e5ff; -fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Consolas', 'Courier New', monospace; }",
        ".field-label { -fx-text-fill: #8fb0d6; -fx-font-size: 12px; }",

        ".text-field, .text-area { -fx-background-color: #0d1a2e; -fx-text-fill: #e6f1ff; -fx-prompt-text-fill: #4a6485;",
        "  -fx-border-color: #1f3a5c; -fx-border-radius: 4; -fx-background-radius: 4; -fx-highlight-fill: #00e5ff; -fx-highlight-text-fill: #001018; }",
        ".text-area .content { -fx-background-color: #0d1a2e; -fx-background-radius: 4; }",
        ".text-area .scroll-pane { -fx-background-color: transparent; }",
        ".text-field:focused, .text-area:focused, .combo-box:focused {",
        "  -fx-border-color: #00e5ff; -fx-effect: dropshadow(gaussian, rgba(0,229,255,0.45), 8, 0.2, 0, 0); }",

        ".combo-box { -fx-background-color: #0d1a2e; -fx-border-color: #1f3a5c; -fx-border-radius: 4; -fx-background-radius: 4; }",
        ".combo-box .list-cell { -fx-text-fill: #e6f1ff; -fx-background-color: transparent; }",
        ".combo-box .arrow-button { -fx-background-color: transparent; }",
        ".combo-box .arrow { -fx-background-color: #00e5ff; }",
        ".combo-box-popup .list-view { -fx-background-color: #0d1a2e; -fx-border-color: #00e5ff; }",
        ".combo-box-popup .list-cell { -fx-background-color: #0d1a2e; -fx-text-fill: #e6f1ff; -fx-padding: 6 10 6 10; }",
        ".combo-box-popup .list-cell:filled:hover, .combo-box-popup .list-cell:filled:selected { -fx-background-color: #0f3a52; -fx-text-fill: #00e5ff; }",

        /* Buttons */
        ".cyber-btn { -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 4; -fx-border-radius: 4; -fx-cursor: hand; -fx-border-width: 1; }",
        ".cyber-btn:hover { -fx-scale-x: 1.03; -fx-scale-y: 1.03; }",
        ".cyber-btn:pressed { -fx-opacity: 0.8; }",
        ".btn-add { -fx-background-color: #0a3d4f; -fx-border-color: #00e5ff; -fx-text-fill: #00e5ff; }",
        ".btn-add:hover { -fx-effect: dropshadow(gaussian, #00e5ff, 12, 0.3, 0, 0); }",
        ".btn-update { -fx-background-color: #0b3d2e; -fx-border-color: #00ff9c; -fx-text-fill: #00ff9c; }",
        ".btn-update:hover { -fx-effect: dropshadow(gaussian, #00ff9c, 12, 0.3, 0, 0); }",
        ".btn-search { -fx-background-color: #1a2a55; -fx-border-color: #4da3ff; -fx-text-fill: #4da3ff; }",
        ".btn-search:hover { -fx-effect: dropshadow(gaussian, #4da3ff, 12, 0.3, 0, 0); }",
        ".btn-delete { -fx-background-color: #4a1220; -fx-border-color: #ff4d6d; -fx-text-fill: #ff4d6d; }",
        ".btn-delete:hover { -fx-effect: dropshadow(gaussian, #ff4d6d, 12, 0.3, 0, 0); }",
        ".btn-clear { -fx-background-color: #1a2332; -fx-border-color: #5c7089; -fx-text-fill: #9fb3c8; }",
        ".btn-clear:hover { -fx-effect: dropshadow(gaussian, #5c7089, 10, 0.3, 0, 0); }",

        /* Table */
        ".table-view { -fx-background-color: #0a111f; -fx-border-color: #16263d; -fx-control-inner-background: #0a111f;",
        "  -fx-table-cell-border-color: #111e33; -fx-background-insets: 0; }",
        ".table-view .column-header-background { -fx-background-color: #0d1f3c; }",
        ".table-view .column-header, .table-view .filler { -fx-background-color: #0d1f3c; -fx-border-color: #00e5ff; -fx-border-width: 0 0 2 0; -fx-size: 36; }",
        ".table-view .column-header .label { -fx-text-fill: #00e5ff; -fx-font-weight: bold; -fx-font-family: 'Consolas', 'Courier New', monospace; }",
        ".table-row-cell { -fx-background-color: #0a111f; -fx-text-fill: #cfe3ff; -fx-cell-size: 36; }",
        ".table-row-cell:odd { -fx-background-color: #0c1526; }",
        ".table-row-cell:hover { -fx-background-color: #10294a; }",
        ".table-row-cell:selected { -fx-background-color: #0f3a52; -fx-border-color: #00e5ff; -fx-border-width: 0 0 0 3; }",
        ".table-cell { -fx-text-fill: #cfe3ff; -fx-alignment: CENTER-LEFT; -fx-padding: 0 10 0 10; }",
        ".table-view .placeholder .label { -fx-text-fill: #4a6485; -fx-font-family: 'Consolas', 'Courier New', monospace; }",
        ".scroll-bar { -fx-background-color: #0a111f; }",
        ".scroll-bar .thumb { -fx-background-color: #1f3a5c; -fx-background-radius: 4; }",
        ".scroll-bar .increment-button, .scroll-bar .decrement-button { -fx-padding: 0; }",
        ".scroll-bar .increment-arrow, .scroll-bar .decrement-arrow { -fx-padding: 0; }",
        ".corner { -fx-background-color: #0a111f; }",

        /* Footer */
        ".footer { -fx-background-color: #060a12; -fx-border-color: #16263d; -fx-border-width: 1 0 0 0; }",
        ".footer-label { -fx-text-fill: #6f8fb3; -fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px; }",
        ".online-dot { -fx-text-fill: #00ff9c; -fx-effect: dropshadow(gaussian, #00ff9c, 8, 0.4, 0, 0); }",

        /* Dialogs */
        ".dialog-pane { -fx-background-color: #0a111f; -fx-border-color: #00e5ff; -fx-border-width: 1; }",
        ".dialog-pane .content.label { -fx-text-fill: #e6f1ff; -fx-font-size: 13px; }",
        ".dialog-pane .header-panel { -fx-background-color: #0d1f3c; }",
        ".dialog-pane .header-panel .label { -fx-text-fill: #00e5ff; -fx-font-weight: bold; }",
        ".dialog-pane > .button-bar > .container { -fx-background-color: #0a111f; }",
        ".dialog-pane .button { -fx-background-color: #0a3d4f; -fx-text-fill: #00e5ff; -fx-border-color: #00e5ff; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand; }",
        ".dialog-pane .button:hover { -fx-effect: dropshadow(gaussian, #00e5ff, 10, 0.3, 0, 0); }"
    );

    private static final String CSS_URI = "data:text/css;base64,"
            + Base64.getEncoder().encodeToString(CSS.getBytes(StandardCharsets.UTF_8));

    // ---------- Data + UI fields ----------
    private Node head = null;

    private TextField idField;
    private ComboBox<String> typeBox;
    private TextArea descriptionArea;
    private TextField dateField;
    private ComboBox<String> statusBox;
    private TableView<Node> table;

    private Label totalValue;
    private Label pendingValue;
    private Label investigatingValue;
    private Label resolvedValue;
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

        Scene scene = new Scene(root, 1120, 680);
        scene.getStylesheets().add(CSS_URI);
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(600);
        stage.show();

        refreshTable();
    }

    // ---------- Layout builders ----------
    private HBox buildHeader() {
        Label shield = new Label("\u26E8");
        shield.getStyleClass().add("shield");

        Label title = new Label("CYBER INCIDENT TRACKER");
        title.getStyleClass().add("title-label");
        Label subtitle = new Label("// threat register  |  linked-list powered");
        subtitle.getStyleClass().add("subtitle-label");
        VBox titles = new VBox(2, title, subtitle);
        titles.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalValue = new Label("0");
        pendingValue = new Label("0");
        investigatingValue = new Label("0");
        resolvedValue = new Label("0");

        HBox header = new HBox(14, shield, titles, spacer,
                statCard("TOTAL", totalValue, "stat-total"),
                statCard("PENDING", pendingValue, "stat-pending"),
                statCard("INVESTIGATING", investigatingValue, "stat-investigating"),
                statCard("RESOLVED", resolvedValue, "stat-resolved"));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 20, 14, 20));
        header.getStyleClass().add("header");
        return header;
    }

    private VBox statCard(String caption, Label value, String styleClass) {
        value.getStyleClass().add("stat-value");
        Label cap = new Label(caption);
        cap.getStyleClass().add("stat-caption");
        VBox card = new VBox(0, value, cap);
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(92);
        card.getStyleClass().addAll("stat-card", styleClass);
        return card;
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
        grid.setVgap(10);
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
        GridPane.setHgrow(typeBox, Priority.ALWAYS);
        GridPane.setHgrow(statusBox, Priority.ALWAYS);

        Button addButton = button("+  Add Incident", "btn-add");
        Button updateButton = button("\u27F3  Update Status", "btn-update");
        Button searchButton = button("\u2315  Search", "btn-search");
        Button deleteButton = button("\u2715  Delete", "btn-delete");
        Button clearButton = button("Clear Form", "btn-clear");
        clearButton.setMaxWidth(Double.MAX_VALUE);

        addButton.setOnAction(e -> addIncident());
        updateButton.setOnAction(e -> updateIncident());
        searchButton.setOnAction(e -> searchIncident());
        deleteButton.setOnAction(e -> deleteIncident());
        clearButton.setOnAction(e -> clearForm());

        HBox row1 = new HBox(10, addButton, updateButton);
        HBox row2 = new HBox(10, searchButton, deleteButton);
        HBox.setHgrow(addButton, Priority.ALWAYS);
        HBox.setHgrow(updateButton, Priority.ALWAYS);
        HBox.setHgrow(searchButton, Priority.ALWAYS);
        HBox.setHgrow(deleteButton, Priority.ALWAYS);

        VBox form = new VBox(16, sectionTitle("> INCIDENT DETAILS"), grid, row1, row2, clearButton);
        form.setPadding(new Insets(18));
        form.setPrefWidth(410);
        form.getStyleClass().add("form-panel");
        return form;
    }

    private VBox buildTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("[ no incidents logged ]"));

        TableColumn<Node, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().id));
        idCol.setMaxWidth(90);
        idCol.setCellFactory(col -> new TableCell<Node, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText("#" + item);
                setStyle("-fx-text-fill: #00e5ff; -fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-weight: bold;");
            }
        });

        TableColumn<Node, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type));
        typeCol.setMaxWidth(140);
        typeCol.setCellFactory(col -> new TableCell<Node, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                String color;
                String icon;
                switch (item) {
                    case "Phishing":
                        color = "#ffb454";
                        icon = "\u2709 ";
                        break;
                    case "Malware":
                        color = "#ff4d6d";
                        icon = "\u2620 ";
                        break;
                    case "Hacking":
                        color = "#b388ff";
                        icon = "\u26A0 ";
                        break;
                    default:
                        color = "#cfe3ff";
                        icon = "";
                        break;
                }
                setText(icon + item);
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });

        TableColumn<Node, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().description));

        TableColumn<Node, String> dateCol = new TableColumn<>("Reported Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().date));
        dateCol.setMaxWidth(150);
        dateCol.setCellFactory(col -> new TableCell<Node, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                setStyle("-fx-text-fill: #8fb0d6; -fx-font-family: 'Consolas', 'Courier New', monospace;");
            }
        });

        TableColumn<Node, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status));
        statusCol.setMaxWidth(150);
        statusCol.setCellFactory(col -> new TableCell<Node, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText("\u25CF " + item);
                switch (item) {
                    case "Pending":
                        setStyle("-fx-text-fill: #ffb454; -fx-font-weight: bold;");
                        break;
                    case "Investigating":
                        setStyle("-fx-text-fill: #4da3ff; -fx-font-weight: bold;");
                        break;
                    case "Resolved":
                        setStyle("-fx-text-fill: #00ff9c; -fx-font-weight: bold;");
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

        VBox box = new VBox(10, sectionTitle("> INCIDENT LOG"), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        box.setPadding(new Insets(18));
        return box;
    }

    private HBox buildFooter() {
        Label dot = new Label("\u25CF");
        dot.getStyleClass().add("online-dot");

        Label sys = new Label("SYSTEM ONLINE");
        sys.getStyleClass().add("footer-label");

        messageLabel = new Label("> Ready");
        messageLabel.getStyleClass().add("footer-label");
        HBox.setHgrow(messageLabel, Priority.ALWAYS);

        HBox footer = new HBox(10, dot, sys, new Label("|"), messageLabel);
        footer.getChildren().get(2).getStyleClass().add("footer-label");
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(9, 18, 9, 18));
        footer.getStyleClass().add("footer");
        return footer;
    }

    // ---------- Linked-list operations (unchanged logic) ----------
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
        confirm.getDialogPane().getStylesheets().add(CSS_URI);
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

    // ---------- UI helpers ----------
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
        table.refresh();
        totalValue.setText(String.valueOf(items.size()));
        pendingValue.setText(String.valueOf(pending));
        investigatingValue.setText(String.valueOf(investigating));
        resolvedValue.setText(String.valueOf(resolved));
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
        messageLabel.setText("> Form cleared");
        messageLabel.setStyle("-fx-text-fill: #6f8fb3;");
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
        messageLabel.setText((error ? "> [ERROR] " : "> [OK] ") + message);
        messageLabel.setStyle(error
                ? "-fx-text-fill: #ff4d6d; -fx-font-weight: bold;"
                : "-fx-text-fill: #00ff9c; -fx-font-weight: bold;");

        Alert alert = new Alert(error ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(error ? "Check the form" : "Cyber Incident Tracking System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(CSS_URI);
        alert.showAndWait();
    }

    private Label label(String text) {
        Label result = new Label(text);
        result.getStyleClass().add("field-label");
        return result;
    }

    private Label sectionTitle(String text) {
        Label result = new Label(text);
        result.getStyleClass().add("section-title");
        return result;
    }

    private Button button(String text, String colorClass) {
        Button button = new Button(text);
        button.setPrefHeight(36);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinWidth(150);
        button.getStyleClass().addAll("cyber-btn", colorClass);
        return button;
    }
}
