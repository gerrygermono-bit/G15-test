
package model;

import util.DBConnector;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Report3Model {

    public static final String[] CATEGORIES = {
            "Stationery",
            "Homeware",
            "Accessories",
            "Giftware"
    };

    public static class ReportRow {
        public final String storeNo;
        public final String storeName;
        public final String productCode;
        public final String productName;
        public final String unit;
        public final int saleCount;
        public final int quantitySold;
        public final BigDecimal grossSales;

        public ReportRow(
                String storeNo,
                String storeName,
                String productCode,
                String productName,
                String unit,
                int saleCount,
                int quantitySold,
                BigDecimal grossSales) {

            this.storeNo = storeNo;
            this.storeName = storeName;
            this.productCode = productCode;
            this.productName = productName;
            this.unit = unit;
            this.saleCount = saleCount;
            this.quantitySold = quantitySold;
            this.grossSales = grossSales;
        }
    }

    public List<ReportRow> generateReport(
            LocalDate startDate,
            LocalDate endDate,
            String storeNo,
            String productCode,
            String category,
            BigDecimal minimumGrossSales) throws SQLException {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Both start and end dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        BigDecimal minimum = minimumGrossSales == null
                ? BigDecimal.ZERO : minimumGrossSales;

        if (minimum.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum gross sales cannot be negative.");
        }

        StringBuilder sql = new StringBuilder("""
            SELECT
                st.store_no,
                st.storname,
                p.prodcode,
                pr.prodname,
                pr.unit,
                COUNT(*) AS sale_count,
                SUM(m.qty) AS quantity_sold,
                SUM(m.qty * sa.saleprc) AS gross_sales
            FROM movements m
            INNER JOIN sales sa
                ON sa.move_no = m.move_no
            INNER JOIN placements p
                ON p.place_no = m.place_no
            INNER JOIN deliveries d
                ON d.delivref = p.delivref
            INNER JOIN stores st
                ON st.store_no = d.store_no
            INNER JOIN products pr
                ON pr.prodcode = p.prodcode
            WHERE m.movetype = 'Sale'
              AND m.eventdt >= ?
              AND m.eventdt < DATE_ADD(?, INTERVAL 1 DAY)
            """);

        List<Object> params = new ArrayList<>();

        params.add(Date.valueOf(startDate));
        params.add(Date.valueOf(endDate));

        if (hasText(storeNo)) {
            sql.append(" AND st.store_no = ?");
            params.add(storeNo.trim());
        }

        if (hasText(productCode)) {
            sql.append(" AND p.prodcode = ?");
            params.add(productCode.trim());
        }

        if (hasText(category)) {
            sql.append(" AND pr.category = ?");
            params.add(category.trim());
        }

        sql.append("""
            GROUP BY
                st.store_no,
                st.storname,
                p.prodcode,
                pr.prodname,
                pr.unit
            HAVING SUM(m.qty * sa.saleprc) >= ?
            ORDER BY
                gross_sales DESC,
                st.store_no ASC,
                p.prodcode ASC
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
                            rs.getString("prodcode"),
                            rs.getString("prodname"),
                            rs.getString("unit"),
                            rs.getInt("sale_count"),
                            rs.getInt("quantity_sold"),
                            rs.getBigDecimal("gross_sales")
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
