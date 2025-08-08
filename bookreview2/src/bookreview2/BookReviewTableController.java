package bookreview2;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.sql.*;
import java.io.IOException;
import java.net.URL;

public class BookReviewTableController {

    @FXML private TableView<BookReview> reviewTable;
    @FXML private TableColumn<BookReview, String> titleColumn;
    @FXML private TableColumn<BookReview, String> authorColumn;
    @FXML private TableColumn<BookReview, String> reviewColumn;

    @FXML private Button backButton;
    @FXML private Button viewButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    private ObservableList<BookReview> reviewList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        reviewColumn.setCellValueFactory(new PropertyValueFactory<>("review"));

        loadReviewsFromDB();
    }

    private void loadReviewsFromDB() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookreviewdb", "root", "sql452")) {
            String sql = "SELECT * FROM reviews";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            reviewList.clear();
            while (rs.next()) {
                reviewList.add(new BookReview(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getString("review")));
            }

            reviewTable.setItems(reviewList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleView() {
        BookReview selected = reviewTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            new Alert(Alert.AlertType.INFORMATION, selected.getReview()).showAndWait();
        }
    }

    @FXML
    private void handleDelete() {
        BookReview selected = reviewTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookreviewdb", "root", "sql452")) {
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM reviews WHERE id = ?");
                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();
                reviewList.remove(selected);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleUpdate() {
        BookReview selected = reviewTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog(selected.getReview());
            dialog.setHeaderText("Update Review");
            dialog.setContentText("New review:");

            dialog.showAndWait().ifPresent(newReview -> {
                try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookreviewdb", "root", "sql452")) {
                    PreparedStatement stmt = conn.prepareStatement("UPDATE reviews SET review = ? WHERE id = ?");
                    stmt.setString(1, newReview);
                    stmt.setInt(2, selected.getId());
                    stmt.executeUpdate();
                    selected.setReview(newReview);
                    reviewTable.refresh();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            URL fxmlLocation = getClass().getResource("addbookreview.fxml");
            System.out.println("FXML location: " + fxmlLocation);

            if (fxmlLocation == null) {
                throw new RuntimeException("Cannot find addbookreview.fxml!");
            }

            Parent root = FXMLLoader.load(fxmlLocation);
            Scene scene = new Scene(root);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Add Book Review");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class BookReview {
        private final int id;
        private final String title;
        private final String author;
        private String review;

        public BookReview(int id, String title, String author, String review) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.review = review;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public String getReview() { return review; }
        public void setReview(String review) { this.review = review; }
    }
}
