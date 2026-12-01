package ma.ests.biblio.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ma.ests.biblio.controller.DashboardController;
import ma.ests.biblio.model.CompteUtilisateur;
import ma.ests.biblio.model.Livre;

import java.util.List;

public class DashboardView {

    private Stage stage;
    private CompteUtilisateur user;
    private TableView<Livre> table;
    private DashboardController controller;

    public DashboardView(Stage stage, CompteUtilisateur user) {
        this.stage = stage;
        this.user = user;
        this.controller = new DashboardController(this);
    }
    public void refreshTable() {
        table.setItems(FXCollections.observableArrayList(controller.chargerLivres()));
    }
    public void refreshTable(List<Livre> livres) {
        table.setItems(FXCollections.observableArrayList(livres));
    }
    public void show() {
        BorderPane root = new BorderPane();
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(10));


        HBox searchBox = new HBox(5);
        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher par titre ou auteur...");
        Button btnSearch = new Button("🔍 Rechercher");
        btnSearch.setOnAction(e -> {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                refreshTable();
            } else {
                controller.handleRechercherLivres(query);
            }
        });
        searchBox.getChildren().addAll(searchField, btnSearch);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        topBox.getChildren().add(searchBox);


        if ("ADMIN".equals(user.getRole())) {
            Button btnAjouter = new Button("➕ Ajouter");
            btnAjouter.setStyle("-fx-background-color:#2196F3; -fx-text-fill:white;");
            btnAjouter.setOnAction(e -> controller.handleAjouterLivre());
            topBox.getChildren().add(btnAjouter);
        }
        root.setTop(topBox);

        table = new TableView<>();
        TableColumn<Livre, String> c1 = new TableColumn<>("ISBN");
        c1.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<Livre, String> c2 = new TableColumn<>("Titre");
        c2.setCellValueFactory(new PropertyValueFactory<>("titre"));

        TableColumn<Livre, String> c3 = new TableColumn<>("Auteur");
        c3.setCellValueFactory(new PropertyValueFactory<>("auteur"));

        TableColumn<Livre, Integer> c4 = new TableColumn<>("Disponibles");
        c4.setCellValueFactory(new PropertyValueFactory<>("exemplairesDisponibles"));

        TableColumn<Livre, Void> c5 = new TableColumn<>("Actions");
        c5.setCellFactory(param -> new TableCell<>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final Button btnEmprunt = new Button("Emprunter");

            {
                btnModifier.setStyle("-fx-background-color: #FFC107; -fx-text-fill: black;");
                btnSupprimer.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                btnEmprunt.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

                btnModifier.setOnAction(event -> controller.handleModifierLivre(getTableView().getItems().get(getIndex())));
                btnSupprimer.setOnAction(event -> controller.handleSupprimerLivre(getTableView().getItems().get(getIndex())));
                btnEmprunt.setOnAction(event -> controller.handleEmprunt(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(5);
                    if ("ADMIN".equals(user.getRole())) {
                        box.getChildren().addAll(btnModifier, btnSupprimer);
                    } else {
                        box.getChildren().add(btnEmprunt);
                    }
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(c1, c2, c3, c4, c5);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        refreshTable();
        root.setCenter(table);


        TabPane tabPane = new TabPane();
        Tab tabLivres = new Tab("Livres", root);
        tabLivres.setClosable(false);

        if ("ADMIN".equals(user.getRole())) {
            Tab tabAdherents = new Tab("Adhérents");
            tabAdherents.setClosable(false);
            tabAdherents.setOnSelectionChanged(e -> {
                if (tabAdherents.isSelected()) new AdherentView(new Stage()).show();
            });

            Tab tabEmprunts = new Tab("Emprunts");
            tabEmprunts.setClosable(false);
            tabEmprunts.setOnSelectionChanged(e -> {
                if (tabEmprunts.isSelected()) new EmpruntView(new Stage(), user).show();
            });

            tabPane.getTabs().addAll(tabLivres, tabAdherents, tabEmprunts);
        } else {
            tabPane.getTabs().add(tabLivres);
        }

        stage.setScene(new Scene(tabPane, 900, 600));
        stage.setTitle("Dashboard");
        stage.show();
    }

    public Stage getStage() {
        return stage;
    }
}
