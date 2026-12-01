package model;

import util.DBConnector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovementModel {

    public static class PlacementOption {
        public String placeNo;
        public String storeName;
        public String productName;
        public String unit;
        public int originalQuantity;
        public int remainingQuantity;
        public PlacementOption(String placeNo, String storeName, String productName, String unit,
                               int originalQuantity, int remainingQuantity) {
            this.placeNo = placeNo; this.storeName = storeName; this.productName = productName;
            this.unit = unit; this.originalQuantity = originalQuantity; this.remainingQuantity = remainingQuantity;
        }
        @Override public String toString() {
            return placeNo + " | " + storeName + " | " + productName + " | Remaining: " + remainingQuantity + " " + unit;
        }
    }

    public static class MovementRow {
        public String moveNo;
        public String placeNo;
        public String storeName;
        public String productName;
        public String movementType;
        public String eventDate;
        public String recordDate;
        public int quantity;
        public String unit;
        public String storeRef;
        public double salePrice;
        public String saleRef;
        public String returnReason;
        public String itemCondition;
        public String remarks;
        public MovementRow(String moveNo, String placeNo, String storeName, String productName,
                           String movementType, String eventDate, String recordDate, int quantity,
                           String unit, String storeRef, double salePrice, String saleRef,
                           String returnReason, String itemCondition, String remarks) {
            this.moveNo = moveNo; this.placeNo = placeNo; this.storeName = storeName; this.productName = productName;
            this.movementType = movementType; this.eventDate = eventDate; this.recordDate = recordDate; this.quantity = quantity;
            this.unit = unit; this.storeRef = storeRef; this.salePrice = salePrice; this.saleRef = saleRef;
            this.returnReason = returnReason; this.itemCondition = itemCondition; this.remarks = remarks;
        }
    }

    public List<PlacementOption> getAvailablePlacements() throws SQLException {
        List<PlacementOption> placements = new ArrayList<>();
        String sql = """
            SELECT p.place_no, s.storname, pr.prodname, pr.unit, p.qty,
                   p.qty - COALESCE(m.total_moved, 0) AS remaining_qty
            FROM v_placements p
            JOIN stores s ON p.store_no = s.store_no
            JOIN products pr ON p.prodcode = pr.prodcode
            LEFT JOIN (SELECT place_no, SUM(qty) AS total_moved FROM movements GROUP BY place_no) m ON p.place_no = m.place_no
            ORDER BY p.placedt DESC, p.place_no ASC
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                placements.add(new PlacementOption(rs.getString("place_no"), rs.getString("storname"),
                        rs.getString("prodname"), rs.getString("unit"), rs.getInt("qty"), rs.getInt("remaining_qty")));
            }
        }
        return placements;
    }

    public List<MovementRow> getAllMovements() throws SQLException {
        List<MovementRow> movements = new ArrayList<>();
        String sql = """
            SELECT m.move_no, m.place_no, s.storname, pr.prodname, m.movetype, m.eventdt, m.recorddt,
                   m.qty, pr.unit, m.storeref, m.saleprc, m.saleref, m.retwhy, m.itemcond, m.remarks
            FROM v_movements m
            JOIN v_placements p ON m.place_no = p.place_no
            JOIN stores s ON p.store_no = s.store_no
            JOIN products pr ON p.prodcode = pr.prodcode
            ORDER BY m.eventdt DESC, m.move_no ASC
            """;
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) movements.add(mapRow(rs));
        }
        return movements;
    }

    public List<MovementRow> searchMovements(String keyword, String dateBasis, String startDate, String endDate) throws SQLException {
        java.sql.Date start = parseDateNullable(startDate);
        java.sql.Date end = parseDateNullable(endDate);
        if (start != null && end != null && start.after(end)) throw new SQLException("Start date cannot be later than end date.");
        String dateColumn;
        if ("Event Date".equals(dateBasis)) dateColumn = "m.eventdt";
        else if ("Recording Date".equals(dateBasis)) dateColumn = "m.recorddt";
        else throw new SQLException("Invalid date search basis.");

        String sql = """
            SELECT m.move_no, m.place_no, s.storname, pr.prodname, m.movetype, m.eventdt, m.recorddt,
                   m.qty, pr.unit, m.storeref, m.saleprc, m.saleref, m.retwhy, m.itemcond, m.remarks
            FROM v_movements m
            JOIN v_placements p ON m.place_no = p.place_no
            JOIN stores s ON p.store_no = s.store_no
            JOIN products pr ON p.prodcode = pr.prodcode
            WHERE (? = '' OR m.move_no LIKE ? OR m.place_no LIKE ? OR s.storname LIKE ? OR s.store_no LIKE ?
                   OR pr.prodname LIKE ? OR pr.prodcode LIKE ? OR m.storeref LIKE ? OR COALESCE(m.saleref,'') LIKE ? OR m.movetype LIKE ?)
              AND (? IS NULL OR %s >= ?) AND (? IS NULL OR %s <= ?)
            ORDER BY m.eventdt DESC, m.move_no ASC
            """.formatted(dateColumn, dateColumn);

        String search = keyword == null ? "" : keyword.trim();
        String pattern = "%" + search + "%";
        List<MovementRow> movements = new ArrayList<>();
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, search);
            for (int i = 2; i <= 10; i++) stmt.setString(i, pattern);
            stmt.setDate(11, start); stmt.setDate(12, start);
            stmt.setDate(13, end); stmt.setDate(14, end);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) movements.add(mapRow(rs));
            }
        }
        return movements;
    }

    public void addMovement(String moveNo, String placeNo, String movementType, String eventDate, String recordDate,
                            String quantity, String storeRef, String salePrice, String saleRef,
                            String returnReason, String itemCondition, String remarks) throws SQLException {
        MovementInput in = parseAndValidate(moveNo, placeNo, movementType, eventDate, recordDate, quantity, storeRef,
                salePrice, saleRef, returnReason, itemCondition, remarks, true);
        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PlacementLock pl = lockPlacement(conn, in.placeNo);
                if (in.event.before(pl.placementDate)) throw new SQLException("Movement date cannot be earlier than the placement date.");
                ensureNoDuplicateStoreRef(conn, pl.storeNo, in.placeNo, in.event, in.storeRef, null);
                ensureStockAvailable(conn, in.placeNo, pl.originalQty, in.qty, in.event, null);
                try (PreparedStatement stmt = conn.prepareStatement("""
                        INSERT INTO movements (move_no, place_no, movetype, eventdt, recorddt, qty, storeref, remarks)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        """)) {
                    stmt.setString(1, in.moveNo);
                    stmt.setString(2, in.placeNo);
                    stmt.setString(3, in.movementType);
                    stmt.setDate(4, in.event);
                    stmt.setDate(5, in.recorded);
                    stmt.setInt(6, in.qty);
                    stmt.setString(7, in.storeRef);
                    stmt.setString(8, blankToNull(in.remarks));
                    stmt.executeUpdate();
                }
                insertSubtype(conn, in);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw wrap(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateMovement(String moveNo, String placeNo, String movementType, String eventDate, String recordDate,
                               String quantity, String storeRef, String salePrice, String saleRef,
                               String returnReason, String itemCondition, String remarks) throws SQLException {
        if (isBlank(moveNo)) throw new SQLException("Select a movement to update.");
        MovementInput in = parseAndValidate(moveNo, placeNo, movementType, eventDate, recordDate, quantity, storeRef,
                salePrice, saleRef, returnReason, itemCondition, remarks, false);
        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                lockMovementAndGetType(conn, in.moveNo);
                if (hasRemittanceAllocations(conn, in.moveNo)) {
                    throw new SQLException("This movement already has remittance allocations and cannot be edited. Create a controlled correction only when no receipt allocations depend on it.");
                }
                PlacementLock pl = lockPlacement(conn, in.placeNo);
                if (in.event.before(pl.placementDate)) throw new SQLException("Movement date cannot be earlier than the placement date.");
                ensureNoDuplicateStoreRef(conn, pl.storeNo, in.placeNo, in.event, in.storeRef, in.moveNo);
                ensureStockAvailable(conn, in.placeNo, pl.originalQty, in.qty, in.event, in.moveNo);

                try (PreparedStatement delSale = conn.prepareStatement("DELETE FROM sales WHERE move_no=?")) { delSale.setString(1, in.moveNo); delSale.executeUpdate(); }
                try (PreparedStatement delRet = conn.prepareStatement("DELETE FROM returns WHERE move_no=?")) { delRet.setString(1, in.moveNo); delRet.executeUpdate(); }
                try (PreparedStatement stmt = conn.prepareStatement("""
                        UPDATE movements SET place_no=?, movetype=?, eventdt=?, recorddt=?, qty=?, storeref=?, remarks=?
                        WHERE move_no=?
                        """)) {
                    stmt.setString(1, in.placeNo);
                    stmt.setString(2, in.movementType);
                    stmt.setDate(3, in.event);
                    stmt.setDate(4, in.recorded);
                    stmt.setInt(5, in.qty);
                    stmt.setString(6, in.storeRef);
                    stmt.setString(7, blankToNull(in.remarks));
                    stmt.setString(8, in.moveNo);
                    stmt.executeUpdate();
                }
                insertSubtype(conn, in);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw wrap(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteMovement(String moveNo) throws SQLException {
        if (isBlank(moveNo)) throw new SQLException("Select a movement to delete.");
        try (Connection conn = DBConnector.getConnection()) {
            conn.setAutoCommit(false);
            try {
                lockMovementAndGetType(conn, moveNo.trim());
                if (hasRemittanceAllocations(conn, moveNo.trim())) {
                    throw new SQLException("This movement has remittance allocations and cannot be deleted.");
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM sales WHERE move_no=?")) { ps.setString(1, moveNo.trim()); ps.executeUpdate(); }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM returns WHERE move_no=?")) { ps.setString(1, moveNo.trim()); ps.executeUpdate(); }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM movements WHERE move_no=?")) { ps.setString(1, moveNo.trim()); ps.executeUpdate(); }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw wrap(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private static class MovementInput {
        String moveNo; String placeNo; String movementType; java.sql.Date event; java.sql.Date recorded;
        int qty; String storeRef; java.math.BigDecimal salePrice; String saleRef; String returnReason; String itemCondition; String remarks;
    }
    private static class PlacementLock { int originalQty; java.sql.Date placementDate; String storeNo; }

    private MovementInput parseAndValidate(String moveNo, String placeNo, String movementType, String eventDate, String recordDate,
                                           String quantity, String storeRef, String salePrice, String saleRef,
                                           String returnReason, String itemCondition, String remarks, boolean requireMoveNo) throws SQLException {
        if (requireMoveNo && isBlank(moveNo)) throw new SQLException("Movement reference is required.");
        if (isBlank(placeNo) || isBlank(storeRef) || isBlank(quantity)) throw new SQLException("Placement, store reference, and quantity are required.");
        MovementInput in = new MovementInput();
        in.moveNo = moveNo == null ? "" : moveNo.trim();
        in.placeNo = placeNo.trim();
        in.movementType = movementType;
        in.storeRef = storeRef.trim();
        in.remarks = remarks;
        try {
            in.qty = Integer.parseInt(quantity.trim());
            in.event = java.sql.Date.valueOf(eventDate.trim());
            in.recorded = java.sql.Date.valueOf(recordDate.trim());
            if ("Sale".equals(movementType)) in.salePrice = new java.math.BigDecimal(salePrice.trim());
        } catch (Exception e) {
            throw new SQLException("Please enter valid numbers and dates in YYYY-MM-DD format.");
        }
        if (in.qty <= 0) throw new SQLException("Quantity must be greater than zero.");
        if (in.recorded.before(in.event)) throw new SQLException("Recording date cannot be earlier than the event date.");
        if (!"Sale".equals(in.movementType) && !"Return".equals(in.movementType)) throw new SQLException("Invalid movement type.");
        if ("Sale".equals(in.movementType)) {
            if (in.salePrice == null || in.salePrice.compareTo(java.math.BigDecimal.ZERO) <= 0 || isBlank(saleRef))
                throw new SQLException("A sale requires a positive sale price and a sale reference.");
            in.saleRef = saleRef.trim();
        } else {
            if (returnReason == null || !List.of("Unsold", "Damaged", "StoreClosure", "Other").contains(returnReason))
                throw new SQLException("Select a valid return reason.");
            if (itemCondition == null || !List.of("Saleable", "Damaged", "ForReview").contains(itemCondition))
                throw new SQLException("Select a valid item condition.");
            if ("Other".equals(returnReason) && isBlank(remarks)) throw new SQLException("Please explain the return when the reason is Other.");
            in.returnReason = returnReason; in.itemCondition = itemCondition;
        }
        return in;
    }

    private PlacementLock lockPlacement(Connection conn, String placeNo) throws SQLException {
        String sql = "SELECT p.qty, d.delivdt, d.store_no FROM placements p JOIN deliveries d ON d.delivref=p.delivref WHERE p.place_no=? FOR UPDATE";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, placeNo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new SQLException("Placement not found.");
                PlacementLock p = new PlacementLock();
                p.originalQty = rs.getInt("qty"); p.placementDate = rs.getDate("delivdt"); p.storeNo = rs.getString("store_no");
                return p;
            }
        }
    }

    private String lockMovementAndGetType(Connection conn, String moveNo) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT movetype FROM movements WHERE move_no=? FOR UPDATE")) {
            stmt.setString(1, moveNo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new SQLException("Movement not found.");
                return rs.getString("movetype");
            }
        }
    }

    private void ensureNoDuplicateStoreRef(Connection conn, String storeNo, String placeNo, java.sql.Date eventDate, String storeRef, String excludeMoveNo) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM movements m
            JOIN v_placements p ON p.place_no = m.place_no
            WHERE p.store_no=? AND m.place_no=? AND m.eventdt=? AND m.storeref=?""" + (excludeMoveNo != null ? " AND m.move_no<>?" : "");
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, storeNo); stmt.setString(2, placeNo); stmt.setDate(3, eventDate); stmt.setString(4, storeRef);
            if (excludeMoveNo != null) stmt.setString(5, excludeMoveNo);
            try (ResultSet rs = stmt.executeQuery()) { rs.next(); if (rs.getInt(1) > 0) throw new SQLException("This store reference already exists for this placement and event date."); }
        }
    }

    private void ensureStockAvailable(Connection conn, String placeNo, int originalQty, int qty, java.sql.Date eventDate, String excludeMoveNo) throws SQLException {
        String totalSql = "SELECT COALESCE(SUM(qty),0) FROM movements WHERE place_no=? " + (excludeMoveNo != null ? "AND move_no<>?" : "");
        int alreadyMoved;
        try (PreparedStatement stmt = conn.prepareStatement(totalSql)) {
            stmt.setString(1, placeNo); if (excludeMoveNo != null) stmt.setString(2, excludeMoveNo);
            try (ResultSet rs = stmt.executeQuery()) { rs.next(); alreadyMoved = rs.getInt(1); }
        }
        if (alreadyMoved + qty > originalQty) throw new SQLException("Insufficient remaining stock. Available quantity: " + (originalQty - alreadyMoved));

        String histSql = "SELECT COALESCE(SUM(qty),0) FROM movements WHERE place_no=? AND eventdt<=? " + (excludeMoveNo != null ? "AND move_no<>?" : "");
        int movedByDate;
        try (PreparedStatement stmt = conn.prepareStatement(histSql)) {
            stmt.setString(1, placeNo); stmt.setDate(2, eventDate); if (excludeMoveNo != null) stmt.setString(3, excludeMoveNo);
            try (ResultSet rs = stmt.executeQuery()) { rs.next(); movedByDate = rs.getInt(1); }
        }
        if (movedByDate + qty > originalQty) throw new SQLException("Insufficient stock on this event date. Available quantity: " + (originalQty - movedByDate));
    }

    private void insertSubtype(Connection conn, MovementInput in) throws SQLException {
        if ("Sale".equals(in.movementType)) {
            try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO sales (move_no, movetype, saleprc, saleref) VALUES (?, 'Sale', ?, ?)")) {
                stmt.setString(1, in.moveNo); stmt.setBigDecimal(2, in.salePrice); stmt.setString(3, in.saleRef); stmt.executeUpdate();
            }
        } else {
            try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO returns (move_no, movetype, retwhy, itemcond) VALUES (?, 'Return', ?, ?)")) {
                stmt.setString(1, in.moveNo); stmt.setString(2, in.returnReason); stmt.setString(3, in.itemCondition); stmt.executeUpdate();
            }
        }
    }

    private boolean hasRemittanceAllocations(Connection conn, String moveNo) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM remittances WHERE move_no=?")) {
            stmt.setString(1, moveNo); try (ResultSet rs = stmt.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    private MovementRow mapRow(ResultSet rs) throws SQLException {
        return new MovementRow(rs.getString("move_no"), rs.getString("place_no"), rs.getString("storname"), rs.getString("prodname"),
                rs.getString("movetype"), rs.getString("eventdt"), rs.getString("recorddt"), rs.getInt("qty"), rs.getString("unit"),
                rs.getString("storeref"), rs.getDouble("saleprc"), rs.getString("saleref"), rs.getString("retwhy"), rs.getString("itemcond"), rs.getString("remarks"));
    }

    private java.sql.Date parseDateNullable(String value) throws SQLException {
        if (value == null || value.isBlank()) return null;
        try { return java.sql.Date.valueOf(value.trim()); }
        catch (IllegalArgumentException e) { throw new SQLException("Dates must use YYYY-MM-DD format."); }
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
    private String blankToNull(String s) { return isBlank(s) ? null : s.trim(); }
    private SQLException wrap(Exception e) { return e instanceof SQLException se ? se : new SQLException(e.getMessage(), e); }
}
