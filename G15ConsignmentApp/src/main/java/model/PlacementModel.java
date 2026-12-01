package model;

import util.DBConnector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlacementModel {

    public static class StoreOption {
        public String storeNo;
        public String storeName;
        public String status;
        public StoreOption(String storeNo, String storeName, String status) {
            this.storeNo = storeNo; this.storeName = storeName; this.status = status;
        }
        @Override public String toString() { return storeNo + " - " + storeName + " (" + status + ")"; }
    }

    public static class ProductOption {
        public String productCode;
        public String productName;
        public String unit;
        public String status;
        public ProductOption(String productCode, String productName, String unit, String status) {
            this.productCode = productCode; this.productName = productName; this.unit = unit; this.status = status;
        }
        @Override public String toString() { return productCode + " - " + productName + " (" + unit + ", " + status + ")"; }
    }

    public static class PlacementRow {
        public String placeNo;
        public String deliveryRef;
        public String storeName;
        public String productName;
        public String date;
        public int quantity;
        public int remainingQuantity;
        public String unit;
        public double referencePrice;
        public double commission;
        public int dueDays;
        public String remarks;
        public PlacementRow(String placeNo, String deliveryRef, String storeName, String productName,
                            String date, int quantity, int remainingQuantity, String unit,
                            double referencePrice, double commission, int dueDays, String remarks) {
            this.placeNo = placeNo; this.deliveryRef = deliveryRef; this.storeName = storeName;
            this.productName = productName; this.date = date; this.quantity = quantity;
            this.remainingQuantity = remainingQuantity; this.unit = unit; this.referencePrice = referencePrice;
            this.commission = commission; this.dueDays = dueDays; this.remarks = remarks;
        }
    }

    public List<StoreOption> getStores() throws SQLException {
        List<StoreOption> stores = new ArrayList<>();
        String sql = "SELECT store_no, storname, storest FROM stores ORDER BY storname, store_no";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) stores.add(new StoreOption(rs.getString("store_no"), rs.getString("storname"), rs.getString("storest")));
        }
        return stores;
    }

    public List<ProductOption> getProducts() throws SQLException {
        List<ProductOption> products = new ArrayList<>();
        String sql = "SELECT prodcode, prodname, unit, prodst FROM products ORDER BY category, prodname, prodcode";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) products.add(new ProductOption(rs.getString("prodcode"), rs.getString("prodname"), rs.getString("unit"), rs.getString("prodst")));
        }
        return products;
    }

    public List<PlacementRow> getAllPlacements() throws SQLException {
        List<PlacementRow> placements = new ArrayList<>();
        String sql = """
            SELECT p.place_no, p.delivref, s.storname, pr.prodname, p.placedt, p.qty,
                   p.qty - COALESCE(m.total_moved, 0) AS remaining_qty,
                   pr.unit, p.refprice, p.commrate, p.due_days, p.remarks
            FROM v_placements p
            JOIN stores s ON p.store_no = s.store_no
            JOIN products pr ON p.prodcode = pr.prodcode
            LEFT JOIN (SELECT place_no, SUM(qty) AS total_moved FROM movements GROUP BY place_no) m ON p.place_no = m.place_no
            ORDER BY p.placedt DESC, p.place_no ASC
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) placements.add(mapRow(rs));
        }
        return placements;
    }

    public List<PlacementRow> searchPlacements(String keyword, String startDate, String endDate) throws SQLException {
        List<PlacementRow> placements = new ArrayList<>();
        java.sql.Date start = parseDateNullable(startDate, "Start date");
        java.sql.Date end = parseDateNullable(endDate, "End date");
        if (start != null && end != null && start.after(end)) throw new SQLException("The start date cannot be later than the end date.");

        String sql = """
            SELECT p.place_no, p.delivref, s.storname, pr.prodname, p.placedt, p.qty,
                   p.qty - COALESCE(m.total_moved, 0) AS remaining_qty,
                   pr.unit, p.refprice, p.commrate, p.due_days, p.remarks
            FROM v_placements p
            JOIN stores s ON p.store_no = s.store_no
            JOIN products pr ON p.prodcode = pr.prodcode
            LEFT JOIN (SELECT place_no, SUM(qty) AS total_moved FROM movements GROUP BY place_no) m ON p.place_no = m.place_no
            WHERE (? = '' OR p.place_no LIKE ? OR p.delivref LIKE ? OR s.storname LIKE ? OR s.store_no LIKE ? OR pr.prodname LIKE ? OR pr.prodcode LIKE ?)
              AND (? IS NULL OR p.placedt >= ?) AND (? IS NULL OR p.placedt <= ?)
            ORDER BY p.placedt DESC, p.place_no ASC
            """;
        String search = keyword == null ? "" : keyword.trim();
        String pattern = "%" + search + "%";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, search);
            for (int i = 2; i <= 7; i++) stmt.setString(i, pattern);
            stmt.setDate(8, start); stmt.setDate(9, start);
            stmt.setDate(10, end); stmt.setDate(11, end);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) placements.add(mapRow(rs));
            }
        }
        return placements;
    }

    public void addPlacement(String placeNo, String deliveryRef, String storeNo, String productCode,
                             String placementDate, String quantity, String referencePrice,
                             String commission, String dueDays, String remarks) throws SQLException {
        validatePlacementInput(placeNo, deliveryRef, placementDate, quantity, referencePrice, commission, dueDays);
        int qty = Integer.parseInt(quantity.trim());
        int days = Integer.parseInt(dueDays.trim());
        java.math.BigDecimal price = new java.math.BigDecimal(referencePrice.trim());
        java.math.BigDecimal rate = new java.math.BigDecimal(commission.trim());
        java.sql.Date date = java.sql.Date.valueOf(placementDate.trim());

        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ensureDelivery(conn, deliveryRef.trim(), storeNo, date);
                String sql = """
                    INSERT INTO placements (place_no, delivref, prodcode, qty, refprice, commrate, due_days, remarks)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """;
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, placeNo.trim());
                    stmt.setString(2, deliveryRef.trim());
                    stmt.setString(3, productCode);
                    stmt.setInt(4, qty);
                    stmt.setBigDecimal(5, price);
                    stmt.setBigDecimal(6, rate);
                    stmt.setInt(7, days);
                    stmt.setString(8, blankToNull(remarks));
                    stmt.executeUpdate();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e instanceof SQLException ? (SQLException) e : new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updatePlacement(String originalPlaceNo, String deliveryRef, String storeNo, String productCode,
                                String placementDate, String quantity, String referencePrice,
                                String commission, String dueDays, String remarks) throws SQLException {
        validatePlacementInput(originalPlaceNo, deliveryRef, placementDate, quantity, referencePrice, commission, dueDays);
        int qty = Integer.parseInt(quantity.trim());
        int days = Integer.parseInt(dueDays.trim());
        java.math.BigDecimal price = new java.math.BigDecimal(referencePrice.trim());
        java.math.BigDecimal rate = new java.math.BigDecimal(commission.trim());
        java.sql.Date date = java.sql.Date.valueOf(placementDate.trim());

        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (hasMovements(conn, originalPlaceNo)) {
                    throw new SQLException("This placement has movement history. Updates are restricted to protect existing records.");
                }
                ensureDelivery(conn, deliveryRef.trim(), storeNo, date);
                String sql = """
                    UPDATE placements SET delivref = ?, prodcode = ?, qty = ?, refprice = ?, commrate = ?, due_days = ?, remarks = ?
                    WHERE place_no = ?
                    """;
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, deliveryRef.trim());
                    stmt.setString(2, productCode);
                    stmt.setInt(3, qty);
                    stmt.setBigDecimal(4, price);
                    stmt.setBigDecimal(5, rate);
                    stmt.setInt(6, days);
                    stmt.setString(7, blankToNull(remarks));
                    stmt.setString(8, originalPlaceNo);
                    if (stmt.executeUpdate() == 0) throw new SQLException("Placement not found.");
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e instanceof SQLException ? (SQLException) e : new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deletePlacement(String placeNo) throws SQLException {
        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (hasMovements(conn, placeNo)) {
                    throw new SQLException("Cannot delete this placement because it has movement history.");
                }
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM placements WHERE place_no = ?")) {
                    stmt.setString(1, placeNo);
                    if (stmt.executeUpdate() == 0) throw new SQLException("Placement not found.");
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e instanceof SQLException ? (SQLException) e : new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Object[]> getMovementHistory(String placeNo) throws SQLException {
        List<Object[]> history = new ArrayList<>();
        String sql = """
            SELECT move_no, movetype, eventdt, recorddt, qty, storeref, saleprc, saleref, retwhy, itemcond, remarks
            FROM v_movements WHERE place_no = ? ORDER BY eventdt DESC, move_no ASC
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, placeNo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    history.add(new Object[]{rs.getString("move_no"), rs.getString("movetype"), rs.getDate("eventdt"),
                            rs.getDate("recorddt"), rs.getInt("qty"), rs.getString("storeref"), rs.getBigDecimal("saleprc"),
                            rs.getString("saleref"), rs.getString("retwhy"), rs.getString("itemcond"), rs.getString("remarks")});
                }
            }
        }
        return history;
    }

    private void ensureDelivery(Connection conn, String delivRef, String storeNo, java.sql.Date date) throws SQLException {
        String sel = "SELECT store_no, delivdt FROM deliveries WHERE delivref = ?";
        try (PreparedStatement ps = conn.prepareStatement(sel)) {
            ps.setString(1, delivRef);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (!rs.getString("store_no").equals(storeNo) || !rs.getDate("delivdt").equals(date)) {
                        throw new SQLException("Lines sharing a delivery reference must have the same store and placement date.");
                    }
                    return;
                }
            }
        }
        try (PreparedStatement ins = conn.prepareStatement("INSERT INTO deliveries (delivref, store_no, delivdt) VALUES (?, ?, ?)")) {
            ins.setString(1, delivRef);
            ins.setString(2, storeNo);
            ins.setDate(3, date);
            ins.executeUpdate();
        }
    }

    private boolean hasMovements(Connection conn, String placeNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM movements WHERE place_no = ?")) {
            ps.setString(1, placeNo);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    private void validatePlacementInput(String placeNo, String deliveryRef, String placementDate, String quantity,
                                        String referencePrice, String commission, String dueDays) throws SQLException {
        if (isBlank(placeNo) || isBlank(deliveryRef)) throw new SQLException("Placement and delivery references are required.");
        try {
            int qty = Integer.parseInt(quantity.trim());
            int days = Integer.parseInt(dueDays.trim());
            java.math.BigDecimal price = new java.math.BigDecimal(referencePrice.trim());
            java.math.BigDecimal rate = new java.math.BigDecimal(commission.trim());
            java.sql.Date.valueOf(placementDate.trim());
            if (qty <= 0 || days <= 0 || price.compareTo(java.math.BigDecimal.ZERO) <= 0
                    || rate.compareTo(java.math.BigDecimal.ZERO) < 0 || rate.compareTo(new java.math.BigDecimal("100")) > 0) {
                throw new SQLException("Quantity, price, and due days must be positive. Commission must be from 0 to 100.");
            }
        } catch (SQLException e) { throw e; }
        catch (Exception e) { throw new SQLException("Please enter valid numbers and a date in YYYY-MM-DD format."); }
    }

    private java.sql.Date parseDateNullable(String value, String label) throws SQLException {
        if (value == null || value.isBlank()) return null;
        try { return java.sql.Date.valueOf(value.trim()); }
        catch (IllegalArgumentException e) { throw new SQLException(label + " must use YYYY-MM-DD format."); }
    }

    private PlacementRow mapRow(ResultSet rs) throws SQLException {
        return new PlacementRow(rs.getString("place_no"), rs.getString("delivref"), rs.getString("storname"),
                rs.getString("prodname"), rs.getString("placedt"), rs.getInt("qty"), rs.getInt("remaining_qty"),
                rs.getString("unit"), rs.getDouble("refprice"), rs.getDouble("commrate"), rs.getInt("due_days"), rs.getString("remarks"));
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
    private String blankToNull(String s) { return isBlank(s) ? null : s.trim(); }
}
