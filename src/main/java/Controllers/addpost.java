package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.example.entities.Post;
import org.example.services.ContentModerationService;
import org.example.services.PostService;
import org.example.utils.MediaUtils;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class addpost implements Initializable {

    @FXML
    private TextArea contentArea;
    @FXML
    private TextField hashtagsField;

    @FXML
    private FlowPane imagesFlowPane;

    @FXML
    private FlowPane videosFlowPane;

    private AppNavigator navigator;
    private final PostService postService = new PostService();
    private final ContentModerationService moderationService = new ContentModerationService();
    private Post postToEdit = null;

    public void setNavigator(AppNavigator navigator) {
        this.navigator = navigator;
    }

    private final List<File> selectedImages = new ArrayList<>();
    private final List<File> selectedVideos = new ArrayList<>();

    private static final String[] IMAGE_EXT = {"*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp", "*.webp"};
    private static final String[] VIDEO_EXT = {"*.mp4", "*.webm", "*.avi", "*.mkv", "*.mov"};

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @FXML
    private void handleAddImages() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sélectionner des images");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", IMAGE_EXT)
        );
        List<File> files = chooser.showOpenMultipleDialog(contentArea.getScene().getWindow());
        if (files != null && !files.isEmpty()) {
            for (File f : files) {
                if (!selectedImages.contains(f)) {
                    selectedImages.add(f);
                }
            }
            refreshImagesPreview();
        }
    }

    @FXML
    private void handleAddVideos() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sélectionner des vidéos");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Vidéos", VIDEO_EXT)
        );
        List<File> files = chooser.showOpenMultipleDialog(contentArea.getScene().getWindow());
        if (files != null && !files.isEmpty()) {
            for (File f : files) {
                if (!selectedVideos.contains(f)) {
                    selectedVideos.add(f);
                }
            }
            refreshVideosPreview();
        }
    }

    private void refreshImagesPreview() {
        imagesFlowPane.getChildren().clear();
        for (int i = 0; i < selectedImages.size(); i++) {
            final int idx = i;
            File f = selectedImages.get(i);
            VBox thumb = createImageThumb(f);
            Button remove = new Button("✕");
            remove.getStyleClass().add("remove-btn");
            remove.setOnAction(e -> {
                selectedImages.remove(idx);
                refreshImagesPreview();
            });
            VBox box = new VBox(4);
            box.getStyleClass().add("media-thumb");
            box.setAlignment(Pos.TOP_CENTER);
            box.getChildren().addAll(thumb, remove);
            imagesFlowPane.getChildren().add(box);
        }
    }

    private VBox createImageThumb(File f) {
        ImageView iv = new ImageView();
        try {
            Image img = new Image(f.toURI().toString(), 80, 80, true, true);
            iv.setImage(img);
        } catch (Exception ignored) {
        }
        iv.setFitWidth(80);
        iv.setFitHeight(80);
        iv.setPreserveRatio(true);
        VBox v = new VBox(iv);
        v.setPadding(new Insets(4));
        return v;
    }

    private void refreshVideosPreview() {
        videosFlowPane.getChildren().clear();
        for (int i = 0; i < selectedVideos.size(); i++) {
            final int idx = i;
            File f = selectedVideos.get(i);
            Label name = new Label(f.getName().length() > 20 ? f.getName().substring(0, 17) + "..." : f.getName());
            name.getStyleClass().add("post-card-media-label");
            name.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 11;");
            VBox thumb = new VBox(4);
            thumb.getStyleClass().add("media-thumb");
            thumb.setAlignment(Pos.CENTER);
            thumb.setMinSize(100, 60);
            Label icon = new Label("▶");
            icon.setStyle("-fx-font-size: 24; -fx-text-fill: #FFD700;");
            thumb.getChildren().addAll(icon, name);
            Button remove = new Button("✕");
            remove.getStyleClass().add("remove-btn");
            remove.setOnAction(e -> {
                selectedVideos.remove(idx);
                refreshVideosPreview();
            });
            VBox box = new VBox(4);
            box.getStyleClass().add("media-thumb");
            box.setAlignment(Pos.TOP_CENTER);
            box.getChildren().addAll(thumb, remove);
            videosFlowPane.getChildren().add(box);
        }
    }

    @FXML
    private void handleSave() {
        String content = contentArea.getText() != null ? contentArea.getText().trim() : "";
        boolean hasContent = !content.isEmpty();
        boolean hasImages = !selectedImages.isEmpty();
        boolean hasVideos = !selectedVideos.isEmpty();

        if (!hasContent && !hasImages && !hasVideos) {
            showAlert("Erreur", "Le post doit contenir du texte, au moins une image ou au moins une vidéo.");
            return;
        }
        if (hasContent) {
            ContentModerationService.ModerationResult result = moderationService.checkPost(content);
            if (!result.isAllowed()) {
                showAlert("Contenu non autorisé", result.getRejectionReason());
                return;
            }
        }

        try {
            List<String> imagePaths = new ArrayList<>();
            List<String> videoPaths = new ArrayList<>();
            if (hasImages) {
                imagePaths = MediaUtils.copyFilesToUploads(selectedImages);
            }
            if (hasVideos) {
                videoPaths = MediaUtils.copyFilesToUploads(selectedVideos);
            }

            Post post = new Post();
            post.setContent(hasContent ? content : "");
            String hashtags = hashtagsField.getText() != null ? hashtagsField.getText().trim() : "";
            post.setHashtags(hashtags.isEmpty() ? null : hashtags);
            post.setImagePaths(imagePaths);
            post.setVideoPaths(videoPaths);
            post.setCreatedAt(LocalDateTime.now());

            if (postToEdit != null) {
                post.setId(postToEdit.getId());
                post.setUpdatedAt(LocalDateTime.now());
                postService.modifie(postToEdit.getId(), post);
                showAlert("Succès", "Post modifié avec succès");
            } else {
                postService.ajouter(post);
                showAlert("Succès", "Post publié avec succès");
            }

            if (navigator != null) navigator.goBack();

        } catch (IOException e) {
            showAlert("Erreur", "Impossible de copier les fichiers : " + e.getMessage());
        } catch (SQLException e) {
            showAlert("Erreur", "Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        if (navigator != null) navigator.goBack();
    }

    public void setPostToEdit(Post post) {
        this.postToEdit = post;
        selectedImages.clear();
        selectedVideos.clear();
        if (post != null) {
            contentArea.setText(post.getContent() != null ? post.getContent() : "");
            hashtagsField.setText(post.getHashtags() != null ? post.getHashtags() : "");
            for (String p : post.getImagePaths()) {
                File f = new File(p);
                if (f.exists()) selectedImages.add(f);
            }
            for (String p : post.getVideoPaths()) {
                File f = new File(p);
                if (f.exists()) selectedVideos.add(f);
            }
            refreshImagesPreview();
            refreshVideosPreview();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
