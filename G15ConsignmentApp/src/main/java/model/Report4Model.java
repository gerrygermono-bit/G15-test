
package model;

import util.DBConnector;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Report4Model {

    public static class ReportRow {
        public final String storeNo;
        public final String storeName;
        public final String cityName;
        public final String paymentMethod;
        public final int allocationCount;
        public final int receiptCount;
        public final int distinctSales;
        public final BigDecimal totalAllocated;

        public ReportRow(
                String storeNo,
                String storeName,
                String cityName,
                String paymentMethod,
                int allocationCount,
                int receiptCount,
                int distinctSales,
                BigDecimal totalAllocated) {

            this.storeNo = storeNo;
            this.storeName = storeName;
            this.cityName = cityName;
            this.paymentMethod = paymentMethod;
            this.allocationCount = allocationCount;
            this.receiptCount = receiptCount;
            this.distinctSales = distinctSales;
            this.totalAllocated = totalAllocated;
        }
    }

    public List<ReportRow> generateReport(
            LocalDate startDate,
            LocalDate endDate,
            String storeNo,
            String cityName,
            String paymentMethod,
            BigDecimal minimumAmount) throws SQLException {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Both receipt dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        BigDecimal minimum = minimumAmount == null
                ? BigDecimal.ZERO : minimumAmount;

        if (minimum.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum amount cannot be negative.");
        }

        StringBuilder sql = new StringBuilder("""
            SELECT
                s.store_no,
                s.storname,
                c.cityname,
                r.paymode,
                COUNT(a.alloc_no) AS allocation_count,
                COUNT(DISTINCT r.rcpt_no) AS receipt_count,
                COUNT(DISTINCT a.move_no) AS distinct_sales,
                SUM(a.amount) AS total_allocated
            FROM receipts r
            INNER JOIN remittances a
                ON a.rcpt_no = r.rcpt_no
            INNER JOIN stores s
                ON s.store_no = r.store_no
            INNER JOIN cities c
                ON c.citycode = s.citycode
            WHERE r.recvdate >= ?
              AND r.recvdate < DATE_ADD(?, INTERVAL 1 DAY)
            """);

        List<Object> params = new ArrayList<>();

        params.add(Date.valueOf(startDate));
        params.add(Date.valueOf(endDate));

        if (hasText(storeNo)) {
            sql.append(" AND s.store_no = ?");
            params.add(storeNo.trim());
        }

        if (hasText(cityName)) {
            sql.append(" AND c.cityname = ?");
            params.add(cityName.trim());
        }

        if (hasText(paymentMethod)
                && !"All".equalsIgnoreCase(paymentMethod.trim())) {
            sql.append(" AND r.paymode = ?");
            params.add(paymentMethod.trim());
        }

        sql.append("""
            GROUP BY
                s.store_no,
                s.storname,
                c.cityname,
                r.paymode
            HAVING SUM(a.amount) >= ?
            ORDER BY
                total_allocated DESC,
                s.store_no ASC,
                r.paymode ASC
            """);

        params.add(minimum);

        List<ReportRow> rows = new ArrayList<>();

        try (Connection con = DBConnector.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    rows.add(new ReportRow(
                            rs.getString("store_no"),
                            rs.getString("storname"),
                            rs.getString("cityname"),
                            rs.getString("paymode"),
                            rs.getInt("allocation_count"),
                            rs.getInt("receipt_count"),
                            rs.getInt("distinct_sales"),
                            rs.getBigDecimal("total_allocated")
                    ));
                }
            }
        }

        return rows;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
