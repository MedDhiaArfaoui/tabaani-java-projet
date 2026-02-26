package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.example.entities.Post;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.ResourceBundle;

public class MainController implements Initializable, AppNavigator {

    @FXML private StackPane contentPane;
    @FXML private Button backBtn;

    private final Deque<ViewState> viewStack = new ArrayDeque<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showHome();
    }

    @Override
    public void goBack() {
        if (viewStack.size() <= 1) return;
        viewStack.pop();
        ViewState prev = viewStack.peek();
        if (prev != null) loadView(prev);
        updateBackButton();
    }

    @Override
    public void showHome() {
        viewStack.clear();
        viewStack.push(ViewState.HOME);
        loadView(ViewState.HOME);
        updateBackButton();
    }

    @Override
    public void showAddPost(Post toEdit) {
        viewStack.push(new ViewState(ViewState.Type.ADD_POST, toEdit, -1));
        loadView(viewStack.peek());
        updateBackButton();
    }

    @Override
    public void showDetails(int postId) {
        viewStack.push(new ViewState(ViewState.Type.DETAILS, null, postId));
        loadView(viewStack.peek());
        updateBackButton();
    }

    @Override
    public void showAdminLogin() {
        viewStack.push(ViewState.ADMIN_LOGIN);
        loadView(ViewState.ADMIN_LOGIN);
        updateBackButton();
    }

    @Override
    public void showAdminDashboard() {
        viewStack.pop();
        viewStack.push(ViewState.ADMIN_DASHBOARD);
        loadView(ViewState.ADMIN_DASHBOARD);
        updateBackButton();
    }

    private void updateBackButton() {
        boolean show = viewStack.size() > 1;
        backBtn.setVisible(show);
        backBtn.setManaged(show);
    }

    private void loadView(ViewState state) {
        try {
            Parent root = loadViewContent(state);
            contentPane.getChildren().clear();
            contentPane.getChildren().add(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Parent loadViewContent(ViewState state) throws IOException {
        switch (state.type) {
            case HOME:
                FXMLLoader homeLoader = new FXMLLoader(getClass().getResource("/Fxml/acceuil.fxml"));
                Parent homeRoot = homeLoader.load();
                acceuil homeCtrl = homeLoader.getController();
                homeCtrl.setNavigator(this);
                return homeRoot;

            case ADD_POST:
                FXMLLoader addLoader = new FXMLLoader(getClass().getResource("/Fxml/addpost.fxml"));
                Parent addRoot = addLoader.load();
                addpost addCtrl = addLoader.getController();
                addCtrl.setNavigator(this);
                addCtrl.setPostToEdit(state.postToEdit);
                return addRoot;

            case DETAILS:
                FXMLLoader detailsLoader = new FXMLLoader(getClass().getResource("/Fxml/PostDetails.fxml"));
                Parent detailsRoot = detailsLoader.load();
                Details detailsCtrl = detailsLoader.getController();
                detailsCtrl.setNavigator(this);
                detailsCtrl.setPostId(state.postId);
                detailsCtrl.setRefreshCallback(this::refreshHomeIfVisible);
                return detailsRoot;

            case ADMIN_LOGIN:
                FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/Fxml/admin-login.fxml"));
                Parent loginRoot = loginLoader.load();
                AdminLoginController loginCtrl = loginLoader.getController();
                loginCtrl.setNavigator(this);
                return loginRoot;

            case ADMIN_DASHBOARD:
                FXMLLoader dashLoader = new FXMLLoader(getClass().getResource("/Fxml/admin-dashboard.fxml"));
                Parent dashRoot = dashLoader.load();
                AdminDashboardController dashCtrl = dashLoader.getController();
                dashCtrl.setNavigator(this);
                return dashRoot;

            default:
                return loadViewContent(ViewState.HOME);
        }
    }

    private void refreshHomeIfVisible() {
        if (!viewStack.isEmpty() && viewStack.peek().type == ViewState.Type.HOME) {
            loadView(ViewState.HOME);
        }
    }

    @FXML
    private void handleBack() {
        goBack();
    }

    @FXML
    private void handleAdmin() {
        showAdminLogin();
    }

    @FXML
    private void handleAddPost() {
        showAddPost(null);
    }

    private static class ViewState {
        enum Type { HOME, ADD_POST, DETAILS, ADMIN_LOGIN, ADMIN_DASHBOARD }
        final Type type;
        final Post postToEdit;
        final int postId;

        static final ViewState HOME = new ViewState(Type.HOME, null, -1);
        static final ViewState ADMIN_LOGIN = new ViewState(Type.ADMIN_LOGIN, null, -1);
        static final ViewState ADMIN_DASHBOARD = new ViewState(Type.ADMIN_DASHBOARD, null, -1);

        ViewState(Type type, Post postToEdit, int postId) {
            this.type = type;
            this.postToEdit = postToEdit;
            this.postId = postId;
        }
    }
}
