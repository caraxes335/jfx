package bookreview2;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class AddReviewController {

    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextArea reviewArea;

    @FXML
    private void handleSave() {
        String title = titleField.getText();
        String author = authorField.getText();
        String review = reviewArea.getText();

        if (title.isEmpty() || author.isEmpty() || review.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "All fields are required!").showAndWait();
            return;
        }

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bookreviewdb", "root", "sql452")) {

            String sql = "INSERT INTO reviews (title, author, review) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setString(3, review);
            stmt.executeUpdate();

            // Navigate to review table
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bookreview2/reviewtable.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Database error occurred.").showAndWait();
        }
    }
}
