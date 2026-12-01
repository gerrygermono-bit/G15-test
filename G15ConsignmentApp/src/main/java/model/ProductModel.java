package model;

import util.DBConnector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductModel {

    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY category, prodname, prodcode";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) products.add(mapProduct(rs));
        }
        return products;
    }

    public List<Product> searchProducts(String keyword) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = """
            SELECT * FROM products
            WHERE prodcode LIKE ? OR prodname LIKE ? OR category LIKE ?
               OR unit LIKE ? OR prodst LIKE ?
            ORDER BY category, prodname, prodcode
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String search = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 5; i++) pstmt.setString(i, search);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) products.add(mapProduct(rs));
            }
        }
        return products;
    }

    public Product getProduct(String prodCode) throws SQLException {
        String sql = "SELECT * FROM products WHERE prodcode = ?";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prodCode);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapProduct(rs);
            }
        }
        return null;
    }

    public void addProduct(Product product) throws SQLException {
        validateProduct(product);
        String sql = """
            INSERT INTO products (prodcode, prodname, category, unit, listprc, prodst, regdate)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            setProductParameters(pstmt, product);
            pstmt.executeUpdate();
        }
    }

    public void updateProduct(Product product) throws SQLException {
        validateProduct(product);
        Product existing = getProduct(product.prodCode);
        if (existing == null) throw new SQLException("Product not found.");
        if (!existing.unit.equals(product.unit) && hasPlacements(product.prodCode)) {
            throw new SQLException("The registered unit cannot be changed because this product has placement history.");
        }
        String sql = """
            UPDATE products SET prodname = ?, category = ?, unit = ?, listprc = ?, prodst = ?, regdate = ?
            WHERE prodcode = ?
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.prodName.trim());
            pstmt.setString(2, product.category.trim());
            pstmt.setString(3, product.unit.trim());
            pstmt.setBigDecimal(4, product.listPrice);
            pstmt.setString(5, product.prodState.trim());
            pstmt.setDate(6, Date.valueOf(product.regDate));
            pstmt.setString(7, product.prodCode.trim());
            int rows = pstmt.executeUpdate();
            if (rows == 0) throw new SQLException("Product not found.");
        }
    }

    public void deleteProduct(String prodCode) throws SQLException {
        if (hasPlacements(prodCode)) {
            throw new SQLException("Cannot delete this product because it has placement history. Discontinue it instead.");
        }
        String sql = "DELETE FROM products WHERE prodcode = ?";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prodCode);
            if (pstmt.executeUpdate() == 0) throw new SQLException("Product not found.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new SQLException("Cannot delete this product because it has placement history. Discontinue it instead.");
            }
            throw e;
        }
    }

    public void discontinueProduct(String prodCode) throws SQLException {
        String sql = "UPDATE products SET prodst = 'Discontinued' WHERE prodcode = ?";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prodCode);
            if (pstmt.executeUpdate() == 0) throw new SQLException("Product not found.");
        }
    }

    public boolean hasPlacements(String prodCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM placements WHERE prodcode = ?";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prodCode);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Placement> getPlacementsByProduct(String prodCode) throws SQLException {
        List<Placement> placements = new ArrayList<>();
        String sql = """
            SELECT place_no, delivref, store_no, placedt, qty, refprice
            FROM v_placements
            WHERE prodcode = ?
            ORDER BY placedt DESC, place_no
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prodCode);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    placements.add(new Placement(
                            rs.getString("place_no"),
                            rs.getString("delivref"),
                            rs.getString("store_no"),
                            rs.getDate("placedt").toLocalDate(),
                            rs.getInt("qty"),
                            rs.getBigDecimal("refprice")
                    ));
                }
            }
        }
        return placements;
    }

    private void validateProduct(Product product) {
        if (product == null
                || isBlank(product.prodCode) || isBlank(product.prodName)
                || isBlank(product.category) || isBlank(product.unit)
                || product.listPrice == null || product.regDate == null
                || isBlank(product.prodState)) {
            throw new IllegalArgumentException("Please complete all required product fields.");
        }
        if (product.listPrice.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Product price must be greater than zero.");
        }
        if (!List.of("Stationery", "Homeware", "Accessories", "Giftware").contains(product.category.trim())) {
            throw new IllegalArgumentException("Invalid product category.");
        }
        if (!List.of("Piece", "Pack").contains(product.unit.trim())) {
            throw new IllegalArgumentException("Invalid product unit.");
        }
        if (!List.of("Active", "Discontinued").contains(product.prodState.trim())) {
            throw new IllegalArgumentException("Invalid product state.");
        }
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }

    private Product mapProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("prodcode"),
                rs.getString("prodname"),
                rs.getString("category"),
                rs.getString("unit"),
                rs.getBigDecimal("listprc"),
                rs.getString("prodst"),
                rs.getDate("regdate").toLocalDate()
        );
    }

    public static class Product {
        public String prodCode;
        public String prodName;
        public String category;
        public String unit;
        public java.math.BigDecimal listPrice;
        public String prodState;
        public java.time.LocalDate regDate;

        public Product(String prodCode, String prodName,
                       String category, String unit,
                       java.math.BigDecimal listPrice,
                       String prodState,
                       java.time.LocalDate regDate) {
            this.prodCode = prodCode;
            this.prodName = prodName;
            this.category = category;
            this.unit = unit;
            this.listPrice = listPrice;
            this.prodState = prodState;
            this.regDate = regDate;
        }
    }

    public static class Placement {
        public String placeNo;
        public String deliveryRef;
        public String storeNo;
        public java.time.LocalDate placementDate;
        public int quantity;
        public java.math.BigDecimal referencePrice;

        public Placement(String placeNo, String deliveryRef,
                        String storeNo,
                        java.time.LocalDate placementDate,
                        int quantity,
                        java.math.BigDecimal referencePrice) {
            this.placeNo = placeNo;
            this.deliveryRef = deliveryRef;
            this.storeNo = storeNo;
            this.placementDate = placementDate;
            this.quantity = quantity;
            this.referencePrice = referencePrice;
        }
    }

    private void setProductParameters(PreparedStatement pstmt, Product product) throws SQLException {
        pstmt.setString(1, product.prodCode.trim());
        pstmt.setString(2, product.prodName.trim());
        pstmt.setString(3, product.category.trim());
        pstmt.setString(4, product.unit.trim());
        pstmt.setBigDecimal(5, product.listPrice);
        pstmt.setString(6, product.prodState.trim());
        pstmt.setDate(7, Date.valueOf(product.regDate));
    }
}
