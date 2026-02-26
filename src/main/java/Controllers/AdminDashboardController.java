package Controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.entities.Comment;
import org.example.entities.Post;
import org.example.services.AdminService;
import org.example.services.PostService;

import java.io.IOException;
import java.util.Map;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class AdminDashboardController implements Initializable {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int PREVIEW_LEN = 80;

    @FXML private Label lblPostsCount;
    @FXML private Label lblCommentsCount;
    @FXML private Label lblHashtagsCount;
    @FXML private TabPane tabPane;
    @FXML private TableView<Post> postsTable;
    @FXML private TableColumn<Post, Number> colPostId;
    @FXML private TableColumn<Post, String> colPostContent;
    @FXML private TableColumn<Post, String> colPostDate;
    @FXML private TableColumn<Post, Void> colPostAction;
    @FXML private TableView<Comment> commentsTable;
    @FXML private TableColumn<Comment, Number> colCommentId;
    @FXML private TableColumn<Comment, Number> colCommentPostId;
    @FXML private TableColumn<Comment, String> colCommentContent;
    @FXML private TableColumn<Comment, String> colCommentUser;
    @FXML private TableColumn<Comment, String> colCommentDate;
    @FXML private TableColumn<Comment, Void> colCommentAction;
    @FXML private TableView<Map.Entry<String, Integer>> hashtagsTable;
    @FXML private TableColumn<Map.Entry<String, Integer>, String> colHashtagName;
    @FXML private TableColumn<Map.Entry<String, Integer>, Number> colHashtagCount;
    @FXML private TableColumn<Map.Entry<String, Integer>, Void> colHashtagAction;
    @FXML private TextField newHashtagField;

    private AppNavigator navigator;
    private final AdminService adminService = new AdminService();
    private final PostService postService = new PostService();

    public void setNavigator(AppNavigator navigator) {
        this.navigator = navigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        initPostsColumns();
        initCommentsColumns();
        initHashtagsColumns();
        refreshAll();
    }

    private void initPostsColumns() {
        colPostId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colPostContent.setCellValueFactory(c -> {
            String s = c.getValue().getContent();
            if (s == null) s = "";
            if (s.length() > PREVIEW_LEN) s = s.substring(0, PREVIEW_LEN) + "...";
            return new SimpleStringProperty(s);
        });
        colPostDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(DF) : ""));
        colPostAction.setCellFactory(col -> {
            TableCell<Post, Void> cell = new TableCell<>() {
                final Button btn = new Button("Supprimer");
                { btn.getStyleClass().add("dashboard-button-danger"); }
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                        setGraphic(null);
                    } else {
                        Post p = getTableRow().getItem();
                        btn.setOnAction(e -> deletePost(p.getId()));
                        setGraphic(btn);
                    }
                }
            };
            return cell;
        });
    }

    private void initCommentsColumns() {
        colCommentId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colCommentPostId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPostId()));
        colCommentContent.setCellValueFactory(c -> {
            String s = c.getValue().getContent();
            if (s == null) s = "";
            if (s.length() > PREVIEW_LEN) s = s.substring(0, PREVIEW_LEN) + "...";
            return new SimpleStringProperty(s);
        });
        colCommentUser.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUserKey() != null ? c.getValue().getUserKey() : ""));
        colCommentDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(DF) : ""));
        colCommentAction.setCellFactory(col -> {
            TableCell<Comment, Void> cell = new TableCell<>() {
                final Button btn = new Button("Supprimer");
                { btn.getStyleClass().add("dashboard-button-danger"); }
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                        setGraphic(null);
                    } else {
                        Comment c = getTableRow().getItem();
                        btn.setOnAction(e -> deleteComment(c.getId()));
                        setGraphic(btn);
                    }
                }
            };
            return cell;
        });
    }

    private void initHashtagsColumns() {
        colHashtagName.setCellValueFactory(c -> new SimpleStringProperty("#" + (c.getValue() != null ? c.getValue().getKey() : "")));
        colHashtagCount.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue() != null ? c.getValue().getValue() : 0));
        colHashtagAction.setCellFactory(col -> {
            TableCell<Map.Entry<String, Integer>, Void> cell = new TableCell<>() {
                final Button btn = new Button("Supprimer");
                { btn.getStyleClass().add("dashboard-button-danger"); }
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                        setGraphic(null);
                    } else {
                        Map.Entry<String, Integer> entry = getTableRow().getItem();
                        String tag = entry.getKey();
                        int count = entry.getValue() != null ? entry.getValue() : 0;
                        btn.setOnAction(e -> deleteHashtag(tag, count));
                        setGraphic(btn);
                    }
                }
            };
            return cell;
        });
    }

    private void deletePost(int postId) {
        if (!confirm("Supprimer la publication #" + postId + " ?")) return;
        try {
            adminService.deletePost(postId);
            showAlert("Succès", "Publication supprimée.");
            refreshAll();
        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    private void deleteComment(int commentId) {
        if (!confirm("Supprimer le commentaire #" + commentId + " ?")) return;
        try {
            adminService.deleteComment(commentId);
            showAlert("Succès", "Commentaire supprimé.");
            refreshAll();
        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    private void deleteHashtag(String tag, int count) {
        String msg = count > 0
                ? "Supprimer le hashtag #" + tag + " de tous les posts (" + count + " occurrence(s)) ?"
                : "Supprimer le hashtag #" + tag + " de la liste recommandée ?";
        if (!confirm(msg)) return;
        try {
            if (count > 0) {
                postService.removeHashtagFromAllPosts(tag);
            } else {
                postService.removeRecommendedHashtag(tag);
            }
            showAlert("Succès", "Hashtag supprimé.");
            refreshAll();
        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        } catch (IOException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleAddHashtag() {
        if (newHashtagField == null) return;
        String tag = newHashtagField.getText() != null ? newHashtagField.getText().trim() : "";
        if (tag.isEmpty()) {
            showAlert("Attention", "Saisissez un hashtag.");
            return;
        }
        try {
            postService.addRecommendedHashtag(tag);
            newHashtagField.clear();
            showAlert("Succès", "Hashtag ajouté.");
            refreshAll();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'écrire le fichier : " + e.getMessage());
        }
    }

    @FXML
    private void refreshAll() {
        int postsCount = 0, commentsCount = 0, hashtagsCount = 0;
        try {
            List<Post> posts = adminService.getAllPosts();
            postsCount = posts.size();
            postsTable.getItems().setAll(posts);
        } catch (SQLException e) {
            postsTable.getItems().clear();
        }
        try {
            List<Comment> comments = adminService.getAllComments();
            commentsCount = comments.size();
            commentsTable.getItems().setAll(comments);
        } catch (SQLException e) {
            commentsTable.getItems().clear();
        }
        try {
            List<Map.Entry<String, Integer>> tags = postService.getHashtagsWithCount();
            hashtagsCount = tags.size();
            hashtagsTable.getItems().setAll(tags);
        } catch (SQLException e) {
            hashtagsTable.getItems().clear();
        }

        lblPostsCount.setText(String.valueOf(postsCount));
        lblCommentsCount.setText(String.valueOf(commentsCount));
        lblHashtagsCount.setText(String.valueOf(hashtagsCount));
    }

    @FXML
    private void handleRetour() {
        if (navigator != null) navigator.showHome();
    }

    private boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirmer");
        a.setHeaderText(null);
        a.setContentText(message);
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
