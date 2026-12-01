package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import util.DBConnector;

public class RemittanceModel {
    public static final String[] PAYMENT_MODES = {"Cash", "BankTransfer", "Check"};

    public static class ReceiptSummary {
        public String receiptNo;
        public LocalDate receiveDate;
        public String storeNo;
        public String storeName;
        public String paymentMode;
        public String paymentRef;
        public int allocationCount;
        public BigDecimal totalAmount;
    }

    public static class Allocation {
        public String receiptNo;
        public int allocationNo;
        public String moveNo;
        public LocalDate receiveDate;
        public BigDecimal amount;
        public String paymentMode;
        public String paymentRef;
        public String remarks;
        public String storeNo;
        public String storeName;
        public String productCode;
        public String productName;
        public BigDecimal salePrice;
        public int saleQty;
        public BigDecimal commissionRate;
    }

    public static class SaleOption {
        public String moveNo;
        public String storeNo;
        public String storeName;
        public String productCode;
        public String productName;
        public LocalDate eventDate;
        public int quantity;
        public BigDecimal salePrice;
        public BigDecimal commissionRate;
        public BigDecimal supplierDue;
        public BigDecimal allocated;
        public BigDecimal remainingDue;

        @Override
        public String toString() {
            return moveNo + " | " + storeName + " | " + productName + " | Remaining Due: " + remainingDue;
        }
    }

    public List<ReceiptSummary> searchReceipts(String keyword, String storeNo, String moveNo,
                                               String payMode, LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT rc.rcpt_no, rc.recvdate, s.store_no, s.storname, rc.paymode, rc.payref,
                       COUNT(a.alloc_no) AS allocation_count, COALESCE(SUM(a.amount),0) AS total_amount
                FROM receipts rc
                JOIN stores s ON s.store_no = rc.store_no
                LEFT JOIN remittances a ON a.rcpt_no = rc.rcpt_no
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (hasText(keyword)) {
            sql.append(" AND (rc.rcpt_no LIKE ? OR COALESCE(rc.payref,'') LIKE ? OR s.storname LIKE ? OR s.store_no LIKE ? OR EXISTS (SELECT 1 FROM remittances x WHERE x.rcpt_no=rc.rcpt_no AND x.move_no LIKE ?))");
            String ptn = "%" + keyword.trim() + "%";
            for (int i = 0; i < 5; i++) params.add(ptn);
        }
        if (hasText(storeNo)) { sql.append(" AND s.store_no = ?"); params.add(storeNo.trim()); }
        if (hasText(moveNo)) { sql.append(" AND EXISTS (SELECT 1 FROM remittances x WHERE x.rcpt_no=rc.rcpt_no AND x.move_no=?)"); params.add(moveNo.trim()); }
        if (hasText(payMode)) { sql.append(" AND rc.paymode = ?"); params.add(payMode.trim()); }
        if (from != null) { sql.append(" AND rc.recvdate >= ?"); params.add(Date.valueOf(from)); }
        if (to != null) { sql.append(" AND rc.recvdate <= ?"); params.add(Date.valueOf(to)); }
        sql.append(" GROUP BY rc.rcpt_no, rc.recvdate, s.store_no, s.storname, rc.paymode, rc.payref ORDER BY rc.recvdate DESC, rc.rcpt_no DESC");
        List<ReceiptSummary> list = new ArrayList<>();
        try (Connection c = DBConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReceiptSummary s = new ReceiptSummary();
                    s.receiptNo = rs.getString("rcpt_no");
                    Date d = rs.getDate("recvdate"); s.receiveDate = d == null ? null : d.toLocalDate();
                    s.storeNo = rs.getString("store_no"); s.storeName = rs.getString("storname");
                    s.paymentMode = rs.getString("paymode"); s.paymentRef = rs.getString("payref");
                    s.allocationCount = rs.getInt("allocation_count"); s.totalAmount = rs.getBigDecimal("total_amount");
                    list.add(s);
                }
            }
        }
        return list;
    }

    public List<Allocation> getAllocations(String receiptNo) throws SQLException {
        String sql = """
                SELECT a.rcpt_no, a.alloc_no, a.move_no, rc.recvdate, a.amount, rc.paymode, rc.payref, a.remarks,
                       s.store_no, s.storname, pr.prodcode, pr.prodname, sa.saleprc, m.qty, p.commrate
                FROM remittances a
                JOIN receipts rc ON rc.rcpt_no = a.rcpt_no
                JOIN movements m ON m.move_no = a.move_no
                JOIN sales sa ON sa.move_no = m.move_no
                JOIN placements p ON p.place_no = m.place_no
                JOIN deliveries d ON d.delivref = p.delivref
                JOIN stores s ON s.store_no = d.store_no
                JOIN products pr ON pr.prodcode = p.prodcode
                WHERE a.rcpt_no = ?
                ORDER BY a.alloc_no ASC
                """;
        List<Allocation> list = new ArrayList<>();
        try (Connection c = DBConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, receiptNo == null ? "" : receiptNo.trim());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapAllocation(rs)); }
        }
        return list;
    }

    public Allocation getAllocation(String receiptNo, int allocNo) throws SQLException {
        String sql = """
                SELECT a.rcpt_no, a.alloc_no, a.move_no, rc.recvdate, a.amount, rc.paymode, rc.payref, a.remarks,
                       s.store_no, s.storname, pr.prodcode, pr.prodname, sa.saleprc, m.qty, p.commrate
                FROM remittances a
                JOIN receipts rc ON rc.rcpt_no = a.rcpt_no
                JOIN movements m ON m.move_no = a.move_no
                JOIN sales sa ON sa.move_no = m.move_no
                JOIN placements p ON p.place_no = m.place_no
                JOIN deliveries d ON d.delivref = p.delivref
                JOIN stores s ON s.store_no = d.store_no
                JOIN products pr ON pr.prodcode = p.prodcode
                WHERE a.rcpt_no = ? AND a.alloc_no = ?
                """;
        try (Connection c = DBConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, receiptNo == null ? "" : receiptNo.trim()); ps.setInt(2, allocNo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapAllocation(rs) : null; }
        }
    }

    public List<SaleOption> searchEligibleSales(String keyword, String storeNo) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT m.move_no, s.store_no, s.storname, pr.prodcode, pr.prodname, m.eventdt, m.qty, sa.saleprc, p.commrate,
                       COALESCE(SUM(a.amount),0) AS allocated
                FROM movements m
                JOIN sales sa ON sa.move_no = m.move_no
                JOIN placements p ON p.place_no = m.place_no
                JOIN deliveries d ON d.delivref = p.delivref
                JOIN stores s ON s.store_no = d.store_no
                JOIN products pr ON pr.prodcode = p.prodcode
                LEFT JOIN remittances a ON a.move_no = m.move_no
                WHERE m.movetype = 'Sale'
                """);
        List<Object> params = new ArrayList<>();
        if (hasText(storeNo)) { sql.append(" AND s.store_no = ?"); params.add(storeNo.trim()); }
        if (hasText(keyword)) {
            sql.append(" AND (m.move_no LIKE ? OR s.storname LIKE ? OR s.store_no LIKE ? OR pr.prodname LIKE ? OR pr.prodcode LIKE ? OR sa.saleref LIKE ?)");
            String ptn = "%" + keyword.trim() + "%";
            for (int i = 0; i < 6; i++) params.add(ptn);
        }
        sql.append(" GROUP BY m.move_no, s.store_no, s.storname, pr.prodcode, pr.prodname, m.eventdt, m.qty, sa.saleprc, p.commrate ORDER BY m.eventdt DESC, m.move_no DESC LIMIT 200");
        List<SaleOption> list = new ArrayList<>();
        try (Connection c = DBConnector.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SaleOption s = new SaleOption();
                    s.moveNo = rs.getString("move_no"); s.storeNo = rs.getString("store_no"); s.storeName = rs.getString("storname");
                    s.productCode = rs.getString("prodcode"); s.productName = rs.getString("prodname");
                    Date d = rs.getDate("eventdt"); s.eventDate = d == null ? null : d.toLocalDate();
                    s.quantity = rs.getInt("qty"); s.salePrice = rs.getBigDecimal("saleprc"); s.commissionRate = rs.getBigDecimal("commrate");
                    s.supplierDue = supplierDue(s.quantity, s.salePrice, s.commissionRate);
                    s.allocated = rs.getBigDecimal("allocated");
                    s.remainingDue = s.supplierDue.subtract(s.allocated);
                    if (s.remainingDue.compareTo(BigDecimal.ZERO) > 0) list.add(s);
                }
            }
        }
        return list;
    }

    public void addAllocation(Allocation a) throws SQLException {
        try (Connection c = DBConnector.getConnection()) {
            c.setAutoCommit(false);
            try {
                validateAllocation(a);
                SaleSnapshot sale = lockSale(c, a.moveNo);
                if (a.receiveDate.isBefore(sale.eventDate) || a.receiveDate.isBefore(sale.recordDate)) {
                    throw new SQLException("Receipt date cannot be earlier than the sale event/recording date.");
                }
                int allocNo = a.allocationNo <= 0 ? nextAllocNo(c, a.receiptNo) : a.allocationNo;
                a.allocationNo = allocNo;
                upsertReceipt(c, a, sale.storeNo);
                BigDecimal allocated = allocatedForSale(c, a.moveNo, null, 0);
                BigDecimal due = supplierDue(sale.qty, sale.salePrice, sale.commRate);
                if (allocated.add(a.amount).compareTo(due) > 0) throw new SQLException("Allocation exceeds remaining supplier due for sale.");
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO remittances (rcpt_no, alloc_no, move_no, amount, remarks) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, a.receiptNo.trim()); ps.setInt(2, allocNo); ps.setString(3, a.moveNo.trim());
                    ps.setBigDecimal(4, a.amount); ps.setString(5, blankToNull(a.remarks)); ps.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) { rollback(c); throw wrap(ex); }
        }
    }

    public void updateAllocation(String oldReceiptNo, int oldAllocNo, Allocation a) throws SQLException {
        try (Connection c = DBConnector.getConnection()) {
            c.setAutoCommit(false);
            try {
                Allocation existing = lockAllocation(c, oldReceiptNo, oldAllocNo);
                if (existing == null) throw new SQLException("Allocation not found.");
                validateAllocation(a);
                if (a.allocationNo <= 0) a.allocationNo = oldAllocNo;
                SaleSnapshot sale = lockSale(c, a.moveNo);
                if (a.receiveDate.isBefore(sale.eventDate) || a.receiveDate.isBefore(sale.recordDate)) {
                    throw new SQLException("Receipt date cannot be earlier than the sale event/recording date.");
                }
                upsertReceipt(c, a, sale.storeNo);
                BigDecimal allocated = allocatedForSale(c, a.moveNo, oldReceiptNo, oldAllocNo);
                BigDecimal due = supplierDue(sale.qty, sale.salePrice, sale.commRate);
                if (allocated.add(a.amount).compareTo(due) > 0) throw new SQLException("Allocation exceeds remaining supplier due for sale.");
                try (PreparedStatement ps = c.prepareStatement("UPDATE remittances SET rcpt_no=?, alloc_no=?, move_no=?, amount=?, remarks=? WHERE rcpt_no=? AND alloc_no=?")) {
                    ps.setString(1, a.receiptNo.trim()); ps.setInt(2, a.allocationNo); ps.setString(3, a.moveNo.trim());
                    ps.setBigDecimal(4, a.amount); ps.setString(5, blankToNull(a.remarks));
                    ps.setString(6, oldReceiptNo.trim()); ps.setInt(7, oldAllocNo);
                    if (ps.executeUpdate() == 0) throw new SQLException("Allocation not found.");
                }
                cleanupReceiptIfEmpty(c, oldReceiptNo);
                c.commit();
            } catch (Exception ex) { rollback(c); throw wrap(ex); }
        }
    }

    public void deleteAllocation(String receiptNo, int allocNo) throws SQLException {
        try (Connection c = DBConnector.getConnection()) {
            c.setAutoCommit(false);
            try {
                Allocation existing = lockAllocation(c, receiptNo, allocNo);
                if (existing == null) throw new SQLException("Allocation not found.");
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM remittances WHERE rcpt_no=? AND alloc_no=?")) {
                    ps.setString(1, receiptNo.trim()); ps.setInt(2, allocNo); ps.executeUpdate();
                }
                cleanupReceiptIfEmpty(c, receiptNo);
                c.commit();
            } catch (Exception ex) { rollback(c); throw wrap(ex); }
        }
    }

    private void upsertReceipt(Connection c, Allocation a, String saleStoreNo) throws SQLException {
        String sel = "SELECT store_no, recvdate, paymode, payref FROM receipts WHERE rcpt_no=? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sel)) {
            ps.setString(1, a.receiptNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storeNo = rs.getString("store_no"); LocalDate rd = rs.getDate("recvdate").toLocalDate();
                    String mode = rs.getString("paymode"); String ref = rs.getString("payref");
                    if (!same(storeNo, saleStoreNo) || !rd.equals(a.receiveDate) || !same(mode, a.paymentMode) || !same(ref, a.paymentRef)) {
                        throw new SQLException("Receipt metadata/store must be consistent across all allocations in the same receipt.");
                    }
                    return;
                }
            }
        }
        try (PreparedStatement ins = c.prepareStatement("INSERT INTO receipts (rcpt_no, store_no, recvdate, paymode, payref) VALUES (?,?,?,?,?)")) {
            ins.setString(1, a.receiptNo.trim()); ins.setString(2, saleStoreNo); ins.setDate(3, Date.valueOf(a.receiveDate));
            ins.setString(4, a.paymentMode); ins.setString(5, blankToNull(a.paymentRef)); ins.executeUpdate();
        }
    }

    private void cleanupReceiptIfEmpty(Connection c, String receiptNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM remittances WHERE rcpt_no=?")) {
            ps.setString(1, receiptNo.trim()); try (ResultSet rs = ps.executeQuery()) { rs.next(); if (rs.getInt(1) > 0) return; }
        }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM receipts WHERE rcpt_no=?")) { ps.setString(1, receiptNo.trim()); ps.executeUpdate(); }
    }

    private int nextAllocNo(Connection c, String receiptNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(alloc_no),0)+1 FROM remittances WHERE rcpt_no=?")) {
            ps.setString(1, receiptNo.trim()); try (ResultSet rs = ps.executeQuery()) { rs.next(); return Math.max(1, rs.getInt(1)); }
        }
    }

    private Allocation lockAllocation(Connection c, String receiptNo, int allocNo) throws SQLException {
        String sql = """
                SELECT a.rcpt_no, a.alloc_no, a.move_no, rc.recvdate, a.amount, rc.paymode, rc.payref, a.remarks,
                       s.store_no, s.storname, pr.prodcode, pr.prodname, sa.saleprc, m.qty, p.commrate
                FROM remittances a
                JOIN receipts rc ON rc.rcpt_no = a.rcpt_no
                JOIN movements m ON m.move_no = a.move_no
                JOIN sales sa ON sa.move_no = m.move_no
                JOIN placements p ON p.place_no = m.place_no
                JOIN deliveries d ON d.delivref = p.delivref
                JOIN stores s ON s.store_no = d.store_no
                JOIN products pr ON pr.prodcode = p.prodcode
                WHERE a.rcpt_no = ? AND a.alloc_no = ? FOR UPDATE
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, receiptNo.trim()); ps.setInt(2, allocNo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapAllocation(rs) : null; }
        }
    }

    private static class SaleSnapshot { String moveNo; String storeNo; LocalDate eventDate; LocalDate recordDate; int qty; BigDecimal salePrice; BigDecimal commRate; }
    private SaleSnapshot lockSale(Connection c, String moveNo) throws SQLException {
        String sql = """
                SELECT m.move_no, m.eventdt, m.recorddt, m.qty, sa.saleprc, p.commrate, s.store_no
                FROM movements m
                JOIN sales sa ON sa.move_no = m.move_no
                JOIN placements p ON p.place_no=m.place_no
                JOIN deliveries d ON d.delivref=p.delivref
                JOIN stores s ON s.store_no=d.store_no
                WHERE m.move_no=? AND m.movetype='Sale' FOR UPDATE
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, moveNo == null ? "" : moveNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Eligible sale movement not found.");
                SaleSnapshot s = new SaleSnapshot();
                s.moveNo = rs.getString("move_no");
                Date e = rs.getDate("eventdt"); Date r = rs.getDate("recorddt");
                s.eventDate = e == null ? null : e.toLocalDate(); s.recordDate = r == null ? null : r.toLocalDate();
                s.qty = rs.getInt("qty"); s.salePrice = rs.getBigDecimal("saleprc"); s.commRate = rs.getBigDecimal("commrate"); s.storeNo = rs.getString("store_no");
                return s;
            }
        }
    }

    private BigDecimal allocatedForSale(Connection c, String moveNo, String excludeRcpt, int excludeAlloc) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM remittances WHERE move_no=?" + (hasText(excludeRcpt) ? " AND NOT (rcpt_no=? AND alloc_no=?)" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, moveNo.trim());
            if (hasText(excludeRcpt)) { ps.setString(2, excludeRcpt.trim()); ps.setInt(3, excludeAlloc); }
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }

    public static BigDecimal supplierDue(int qty, BigDecimal salePrice, BigDecimal commRate) {
        if (salePrice == null || commRate == null) return BigDecimal.ZERO;
        return BigDecimal.valueOf(qty).multiply(salePrice)
                .multiply(new BigDecimal("100").subtract(commRate))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    private static void validateAllocation(Allocation a) {
        if (a == null) throw new IllegalArgumentException("Allocation required.");
        if (!hasText(a.receiptNo)) throw new IllegalArgumentException("Receipt number is required.");
        if (a.allocationNo < 0) throw new IllegalArgumentException("Allocation number cannot be negative.");
        if (!hasText(a.moveNo)) throw new IllegalArgumentException("Sale movement is required.");
        if (a.receiveDate == null) throw new IllegalArgumentException("Receive date is required.");
        if (a.amount == null || a.amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be positive.");
        if (!contains(PAYMENT_MODES, a.paymentMode)) throw new IllegalArgumentException("Invalid payment mode. Use Cash, BankTransfer, or Check.");
        if (("BankTransfer".equals(a.paymentMode) || "Check".equals(a.paymentMode)) && !hasText(a.paymentRef))
            throw new IllegalArgumentException("Payment reference required for BankTransfer/Check.");
    }

    private static Allocation mapAllocation(ResultSet rs) throws SQLException {
        Allocation a = new Allocation();
        a.receiptNo = rs.getString("rcpt_no"); a.allocationNo = rs.getInt("alloc_no"); a.moveNo = rs.getString("move_no");
        Date d = rs.getDate("recvdate"); a.receiveDate = d == null ? null : d.toLocalDate();
        a.amount = rs.getBigDecimal("amount"); a.paymentMode = rs.getString("paymode"); a.paymentRef = rs.getString("payref"); a.remarks = rs.getString("remarks");
        a.storeNo = rs.getString("store_no"); a.storeName = rs.getString("storname"); a.productCode = rs.getString("prodcode"); a.productName = rs.getString("prodname");
        a.salePrice = rs.getBigDecimal("saleprc"); a.saleQty = rs.getInt("qty"); a.commissionRate = rs.getBigDecimal("commrate");
        return a;
    }

    private static boolean hasText(String s) { return s != null && !s.trim().isEmpty(); }
    private static boolean contains(String[] arr, String v) { if (v==null) return false; for(String x:arr) if(x.equals(v.trim())) return true; return false; }
    private static boolean same(String a, String b) { return (a==null?"":a.trim()).equals(b==null?"":b.trim()); }
    private static String blankToNull(String s) { return hasText(s) ? s.trim() : null; }
    private static void bind(PreparedStatement ps, List<Object> params) throws SQLException { for(int i=0;i<params.size();i++) ps.setObject(i+1, params.get(i)); }
    private static void rollback(Connection c) { try { c.rollback(); } catch (SQLException ignored) {} }
    private static SQLException wrap(Exception ex) { return ex instanceof SQLException s ? s : new SQLException(ex.getMessage(), ex); }
}
