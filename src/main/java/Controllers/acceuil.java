package Controllers;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.example.entities.Post;
import org.example.services.*;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;

public class acceuil implements Initializable {
    private AppNavigator navigator;

    @FXML
    private ListView<Post> postsListView;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> hashtagCombo;
    @FXML
    private DatePicker dateFrom;
    @FXML
    private DatePicker dateTo;

    private final PostService postService = new PostService();
    private final ActivityService activityService = new ActivityService();
    private final CommentService commentService = new CommentService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        postsListView.setCellFactory(lv -> new PostCell(activityService, commentService));
        loadHashtags();
        loadPosts();
        postsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Post selected = postsListView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    openDetails(selected);
                }
            }
        });
    }

    private void openDetails(Post post) {
        if (post != null && post.getId() != null && navigator != null) {
            navigator.showDetails(post.getId());
        }
    }

    public void setNavigator(AppNavigator navigator) {
        this.navigator = navigator;
    }

    private void loadHashtags() {
        List<String> tags = postService.getDistinctHashtags();
            if (hashtagCombo != null) {
            hashtagCombo.getItems().clear();
            hashtagCombo.getItems().add("");
            hashtagCombo.getItems().addAll(tags);
        }
    }

    private void loadPosts() {
        loadHashtags();
        applyFilters();
    }

    @FXML
    private void applyFilters() {
        try {
            String search = searchField != null && searchField.getText() != null ? searchField.getText().trim() : "";
            String hashtag = hashtagCombo != null && hashtagCombo.getValue() != null ? hashtagCombo.getValue().trim() : "";
            LocalDateTime from = dateFrom != null && dateFrom.getValue() != null
                    ? dateFrom.getValue().atStartOfDay() : null;
            LocalDateTime to = dateTo != null && dateTo.getValue() != null
                    ? dateTo.getValue().atTime(LocalTime.MAX) : null;

            List<Post> posts;
            if (search.isEmpty() && hashtag.isEmpty() && from == null && to == null) {
                posts = postService.afficher();
            } else {
                posts = postService.filterPosts(search.isEmpty() ? null : search,
                        hashtag.isEmpty() ? null : hashtag, from, to);
            }
            postsListView.getItems().setAll(posts);

            if (posts.isEmpty() && !postService.isConnected()) {
                showAlert("Information", "Base de données non disponible — mode hors-ligne.");
            }
        } catch (SQLException e) {
            showAlert("Erreur", "Chargement: " + e.getMessage());
        }
    }

    @FXML
    private void clearFilters() {
        if (searchField != null) searchField.clear();
        if (hashtagCombo != null) hashtagCombo.setValue("");
        if (dateFrom != null) dateFrom.setValue(null);
        if (dateTo != null) dateTo.setValue(null);
        loadHashtags();
        applyFilters();
    }

    @FXML
    private void handleAdmin() {
        if (navigator != null) navigator.showAdminLogin();
    }

    @FXML
    private void handleAddPost() {
        if (navigator != null) navigator.showAddPost(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
