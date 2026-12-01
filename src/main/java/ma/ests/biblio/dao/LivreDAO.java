package ma.ests.biblio.dao;

import ma.ests.biblio.model.Categorie;
import ma.ests.biblio.model.Livre;
import ma.ests.biblio.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LivreDAO {

    private static final String LIVRE_SELECT = """
        SELECT l.isbn, l.titre, l.auteur, l.exemplaires_disponibles,
               l.categorie_id, c.nom AS categorie_nom
        FROM livre l
        LEFT JOIN categorie c ON c.id = l.categorie_id
        """;

    public boolean save(Livre livre) {
        String sql = "INSERT INTO livre (isbn, titre, auteur, exemplaires_disponibles, categorie_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, livre.getIsbn());
            statement.setString(2, livre.getTitre());
            statement.setString(3, livre.getAuteur());
            statement.setInt(4, livre.getExemplairesDisponibles());
            setCategorieId(statement, 5, livre.getCategorie());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Livre livre) {
        String sql = "UPDATE livre SET titre=?, auteur=?, exemplaires_disponibles=?, categorie_id=? WHERE isbn=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, livre.getTitre());
            statement.setString(2, livre.getAuteur());
            statement.setInt(3, livre.getExemplairesDisponibles());
            setCategorieId(statement, 4, livre.getCategorie());
            statement.setString(5, livre.getIsbn());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(String isbn) {
        String sql = "DELETE FROM livre WHERE isbn=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Livre> findAll() {
        List<Livre> livres = new ArrayList<>();
        String sql = LIVRE_SELECT + " ORDER BY l.titre";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                livres.add(mapLivre(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return livres;
    }

    public Livre findByIsbn(String isbn) {
        String sql = LIVRE_SELECT + " WHERE l.isbn = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapLivre(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean updateStock(String isbn, int stock) {
        if (stock < 0) {
            return false;
        }
        String sql = "UPDATE livre SET exemplaires_disponibles=? WHERE isbn=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, stock);
            statement.setString(2, isbn);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String generateIsbn() {
        return "ISBN" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 16).toUpperCase();
    }

    public boolean isLivreEmprunte(String isbn) {
        String sql = "SELECT COUNT(*) FROM emprunt WHERE livre_isbn=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Livre mapLivre(ResultSet rs) throws SQLException {
        int categorieId = rs.getInt("categorie_id");
        Categorie categorie = rs.wasNull()
                ? null
                : new Categorie(categorieId, rs.getString("categorie_nom"));
        return new Livre(
                rs.getString("isbn"),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getInt("exemplaires_disponibles"),
                categorie);
    }

    private void setCategorieId(PreparedStatement statement, int index, Categorie categorie)
            throws SQLException {
        if (categorie == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, categorie.getId());
        }
    }
}