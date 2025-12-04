
package main.java.org.td1.dao;


import org.td1.model.Category;
import org.td1.model.Product;
import org.td1.util.DBConnection;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    // ------------------------------------------
    // 1. Get all categories
    // ------------------------------------------
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();

        String sql = "SELECT id, name FROM product_category";

        try (Connection conn = DBConnection.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categories.add(new Category(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return categories;
    }

    
    // Helper : get categories for a product
    
    private List<Category> getCategoriesForProduct(int productId) throws SQLException {
        List<Category> list = new ArrayList<>();

        String sql = "SELECT id, name FROM product_category WHERE product_id = ?";

        try (Connection conn = DBConnection.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
        }
        return list;
    }

    
    // 2. Get products with pagination
    
    public List<Product> getProductList(int page, int size) {

        int offset = (page - 1) * size;

        List<Product> products = new ArrayList<>();

        String sql = """
            SELECT id, name, price, creation_datetime 
            FROM product 
            ORDER BY id 
            LIMIT ? 
            OFFSET ?;
        """;

        try (Connection conn = DBConnection.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, size);
            stmt.setInt(2, offset);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int productId = rs.getInt("id");

                List<Category> catList = getCategoriesForProduct(productId);

                products.add(new Product(
                        productId,
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getTimestamp("creation_datetime").toInstant(),
                        catList
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return products;
    }

    
    //3. Get filtered products (NO pagination)
   
    public List<Product> getProductsByCriteria(
            String productName,
            String categoryName,
            Instant creationMin,
            Instant creationMax
    ) {
        List<Product> products = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT DISTINCT p.id, p.name, p.price, p.creation_datetime
            FROM product p
            LEFT JOIN product_category pc ON p.id = pc.product_id
            WHERE 1=1
        """);

        List<Object> parameters = new ArrayList<>();

        if (productName != null) {
            sql.append(" AND p.name ILIKE ? ");
            parameters.add("%" + productName + "%");
        }

        if (categoryName != null) {
            sql.append(" AND pc.name ILIKE ? ");
            parameters.add("%" + categoryName + "%");
        }

        if (creationMin != null) {
            sql.append(" AND p.creation_datetime >= ? ");
            parameters.add(Timestamp.from(creationMin));
        }

        if (creationMax != null) {
            sql.append(" AND p.creation_datetime <= ? ");
            parameters.add(Timestamp.from(creationMax));
        }

        try (Connection conn = DBConnection.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int productId = rs.getInt("id");
                List<Category> catList = getCategoriesForProduct(productId);

                products.add(new Product(
                        productId,
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getTimestamp("creation_datetime").toInstant(),
                        catList
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return products;
    }

   
    // 4. Get filtered products WITH pagination
    
    public List<Product> getProductsByCriteria(
            String productName,
            String categoryName,
            Instant creationMin,
            Instant creationMax,
            int page,
            int size
    ) {

        List<Product> filtered = getProductsByCriteria(productName, categoryName, creationMin, creationMax);

        int start = (page - 1) * size;
        int end = Math.min(start + size, filtered.size());

        if (start >= filtered.size()) return new ArrayList<>();

        return filtered.subList(start, end);
    }
}
