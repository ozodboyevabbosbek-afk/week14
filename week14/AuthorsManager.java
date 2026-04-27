package com.example.week14;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorsManager extends Application {
    private TableView<Author> tableView = new TableView<>();
    private TextField firstNameField = new TextField();
    private TextField lastNameField = new TextField();

    @Override
    public void start(Stage stage) {
        stage.setTitle("Authors Manager");


        TableColumn<Author, Integer> idCol = new TableColumn<>("AuthorID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("authorID"));

        TableColumn<Author, String> fnCol = new TableColumn<>("First Name");
        fnCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Author, String> lnCol = new TableColumn<>("Last Name");
        lnCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        tableView.getColumns().addAll(idCol, fnCol, lnCol);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> addAuthor());

        Button updateButton = new Button("Update");
        updateButton.setOnAction(e -> updateAuthor());

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> deleteAuthor());

        firstNameField.setPromptText("First Name");
        lastNameField.setPromptText("Last Name");

        HBox inputBus = new HBox(10, firstNameField, lastNameField, addButton, updateButton, deleteButton);
        VBox root = new VBox(10, tableView, inputBus);
        root.setPadding(new Insets(15));

        loadAuthors();

        stage.setScene(new Scene(root, 550, 400));
        stage.show();
    }

    private void loadAuthors() {
        List<Author> list = new ArrayList<>();
        String sql = "SELECT * FROM Authors";
        try (Connection c = DatabaseUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Author(rs.getInt("AuthorID"), rs.getString("FirstName"), rs.getString("LastName")));
            }
            tableView.getItems().setAll(list);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void addAuthor() {
        String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.executeUpdate();
            firstNameField.clear(); lastNameField.clear();
            loadAuthors();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void updateAuthor() {
        Author selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String sql = "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.setInt(3, selected.getAuthorID());
            ps.executeUpdate();
            loadAuthors();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void deleteAuthor() {
        Author selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String sql = "DELETE FROM Authors WHERE AuthorID=?";
        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, selected.getAuthorID());
            ps.executeUpdate();
            loadAuthors();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void main(String[] args) { launch(args); }
}