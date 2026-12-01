package model;

import util.DBConnector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StoreModel {

    public List<Store> getAllStores() throws SQLException {
        List<Store> stores = new ArrayList<>();
        String sql = "SELECT * FROM v_stores ORDER BY storname, store_no";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) stores.add(mapStore(rs));
        }
        return stores;
    }

    public List<Store> searchStores(String keyword) throws SQLException {
        List<Store> stores = new ArrayList<>();
        String sql = """
            SELECT * FROM v_stores
            WHERE store_no LIKE ? OR storname LIKE ? OR address LIKE ?
               OR citycode LIKE ? OR cityname LIKE ? OR contact LIKE ?
               OR COALESCE(phone,'') LIKE ? OR storest LIKE ?
            ORDER BY storname, store_no
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String search = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 8; i++) pstmt.setString(i, search);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) stores.add(mapStore(rs));
            }
        }
        return stores;
    }

    public Store getStore(String storeNo) throws SQLException {
        String sql = "SELECT * FROM v_stores WHERE store_no = ?";
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, storeNo);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapStore(rs);
            }
        }
        return null;
    }

    public void addStore(Store store) throws SQLException {
        validateStore(store);
        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ensureCity(conn, store.cityCode, store.cityName, null);
                String sql = """
                    INSERT INTO stores
                    (store_no, storname, address, citycode, contact, phone, regdate, storest)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """;
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, store.storeNo.trim());
                    pstmt.setString(2, store.storeName.trim());
                    pstmt.setString(3, store.address.trim());
                    pstmt.setString(4, store.cityCode.trim());
                    pstmt.setString(5, store.contact.trim());
                    if (store.phone == null || store.phone.isBlank()) pstmt.setNull(6, Types.VARCHAR);
                    else pstmt.setString(6, store.phone.trim());
                    pstmt.setDate(7, Date.valueOf(store.regDate));
                    pstmt.setString(8, store.storeState.trim());
                    pstmt.executeUpdate();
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

    public void updateStore(Store store) throws SQLException {
        validateStore(store);
        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ensureCity(conn, store.cityCode, store.cityName, store.storeNo);
                String sql = """
                    UPDATE stores SET storname = ?, address = ?, citycode = ?, contact = ?,
                                      phone = ?, regdate = ?, storest = ?
                    WHERE store_no = ?
                    """;
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, store.storeName.trim());
                    pstmt.setString(2, store.address.trim());
                    pstmt.setString(3, store.cityCode.trim());
                    pstmt.setString(4, store.contact.trim());
                    if (store.phone == null || store.phone.isBlank()) pstmt.setNull(5, Types.VARCHAR);
                    else pstmt.setString(5, store.phone.trim());
                    pstmt.setDate(6, Date.valueOf(store.regDate));
                    pstmt.setString(7, store.storeState.trim());
                    pstmt.setString(8, store.storeNo.trim());
                    int rows = pstmt.executeUpdate();
                    if (rows == 0) throw new SQLException("Store not found.");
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

    public void deleteStore(String storeNo) throws SQLException {
        try (Connection conn = DBConnector.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT COUNT(*) FROM placements p JOIN deliveries d ON d.delivref=p.delivref WHERE d.store_no = ?")) {
                check.setString(1, storeNo);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Cannot delete this store because it has placement history.");
                    }
                }
            }
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM stores WHERE store_no = ?")) {
                pstmt.setString(1, storeNo);
                int rows = pstmt.executeUpdate();
                if (rows == 0) throw new SQLException("Store not found.");
            } catch (SQLException e) {
                if (e.getErrorCode() == 1451) {
                    throw new SQLException("Cannot delete this store because it has related records.");
                }
                throw e;
            }
        }
    }

    private void ensureCity(Connection conn, String cityCode, String cityName, String excludedStoreNo) throws SQLException {
        if (cityCode == null || cityCode.isBlank() || cityName == null || cityName.isBlank()) {
            throw new SQLException("City code and city name are required.");
        }
        String code = cityCode.trim();
        String name = cityName.trim();

        String citySql = "SELECT cityname FROM cities WHERE citycode = ?";
        try (PreparedStatement ps = conn.prepareStatement(citySql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String existing = rs.getString("cityname");
                    if (!existing.equals(name)) {
                        throw new SQLException("City code " + code + " is already assigned to '" + existing + "'. Use the existing city name or a different code.");
                    }
                } else {
                    try (PreparedStatement ins = conn.prepareStatement("INSERT INTO cities (citycode, cityname) VALUES (?, ?)")) {
                        ins.setString(1, code);
                        ins.setString(2, name);
                        ins.executeUpdate();
                    }
                }
            }
        }

        String nameSql = "SELECT COUNT(*) FROM cities WHERE cityname = ? AND citycode <> ?";
        try (PreparedStatement ps = conn.prepareStatement(nameSql)) {
            ps.setString(1, name);
            ps.setString(2, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("City name '" + name + "' is already used by a different city code.");
                }
            }
        }

        String otherStoreSql = "SELECT COUNT(*) FROM v_stores WHERE ((citycode = ? AND cityname <> ?) OR (cityname = ? AND citycode <> ?))"
                + (excludedStoreNo != null ? " AND store_no <> ?" : "");
        try (PreparedStatement ps = conn.prepareStatement(otherStoreSql)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, name);
            ps.setString(4, code);
            if (excludedStoreNo != null) ps.setString(5, excludedStoreNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("City code/name conflicts with existing store records.");
                }
            }
        }
    }

    private void validateStore(Store store) {
        if (store == null
                || isBlank(store.storeNo) || isBlank(store.storeName) || isBlank(store.address)
                || isBlank(store.cityCode) || isBlank(store.cityName) || isBlank(store.contact)
                || store.regDate == null || isBlank(store.storeState)) {
            throw new IllegalArgumentException("Please complete all required store fields.");
        }
        if (!List.of("Active", "OnHold", "Closed").contains(store.storeState.trim())) {
            throw new IllegalArgumentException("Invalid store state.");
        }
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }

    private Store mapStore(ResultSet rs) throws SQLException {
        return new Store(
                rs.getString("store_no"),
                rs.getString("storname"),
                rs.getString("address"),
                rs.getString("citycode"),
                rs.getString("cityname"),
                rs.getString("contact"),
                rs.getString("phone"),
                rs.getDate("regdate").toLocalDate(),
                rs.getString("storest")
        );
    }

    public static class Store {
        public String storeNo;
        public String storeName;
        public String address;
        public String cityCode;
        public String cityName;
        public String contact;
        public String phone;
        public java.time.LocalDate regDate;
        public String storeState;

        public Store(String storeNo, String storeName,
                     String address, String cityCode,
                     String cityName, String contact,
                     String phone, java.time.LocalDate regDate,
                     String storeState) {
            this.storeNo = storeNo;
            this.storeName = storeName;
            this.address = address;
            this.cityCode = cityCode;
            this.cityName = cityName;
            this.contact = contact;
            this.phone = phone;
            this.regDate = regDate;
            this.storeState = storeState;
        }
    }
}
