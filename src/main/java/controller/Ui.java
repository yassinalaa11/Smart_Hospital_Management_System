package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import model.Manager.Manager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

/** Small helpers shared by all controllers. */
final class Ui {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    interface Action { void run() throws Exception; }

    private Ui() {}

    static Manager manager() {
        try {
            return Manager.buildManger();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Runs a Manager call; shows the error and returns false if it fails. */
    static boolean run(Action action) {
        try {
            action.run();
            return true;
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            error("Something went wrong: " + e.getMessage());
        }
        return false;
    }

    static void error(String message) { alert(Alert.AlertType.ERROR, "Error", message); }
    static void info(String title, String message) { alert(Alert.AlertType.INFORMATION, title, message); }

    private static void alert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    static <T> void column(TableColumn<T, String> column, Function<T, String> text) {
        column.setCellValueFactory(c -> new SimpleStringProperty(text.apply(c.getValue())));
    }

    /** grid("Label:", field, "Label:", field, ...) */
    static GridPane grid(Object... pairs) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        for (int i = 0; i < pairs.length; i += 2) {
            grid.addRow(i / 2, new Label((String) pairs[i]), (Node) pairs[i + 1]);
        }
        return grid;
    }

    /** A dialog that stays open until the action succeeds. Returns false when cancelled. */
    static boolean form(String title, String okText, Node content, Action action) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        ButtonType ok = new ButtonType(okText, ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().lookupButton(ok).addEventFilter(ActionEvent.ACTION, event -> {
            if (!run(action)) event.consume();
        });
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ok;
    }

    static String pretty(Enum<?> value) {
        String s = value.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    static String money(double value) {
        return String.format(Locale.ENGLISH, "EGP %.2f", value);
    }
}
