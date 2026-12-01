
package model;

import util.DBConnector;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Report1Model {

    public static class ReportRow {
        public final String storeNo;
        public final String storeName;
        public final String cityName;
        public final String storeStatus;
        public final int placementLineCount;
        public final int deliveryCount;
        public final int productCount;

        public ReportRow(
                String storeNo,
                String storeName,
                String cityName,
                String storeStatus,
                int placementLineCount,
                int deliveryCount,
                int productCount) {

            this.storeNo = storeNo;
            this.storeName = storeName;
            this.cityName = cityName;
            this.storeStatus = storeStatus;
            this.placementLineCount = placementLineCount;
            this.deliveryCount = deliveryCount;
            this.productCount = productCount;
        }
    }

    public List<ReportRow> generateReport(
            LocalDate startDate,
            LocalDate endDate,
            String storeNo,
            String cityName,
            String storeStatus,
            int minimumLines) throws SQLException {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Both placement dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        if (minimumLines < 0) {
            throw new IllegalArgumentException(
                    "Minimum placement lines cannot be negative.");
        }

        StringBuilder sql = new StringBuilder("""
            SELECT
                s.store_no,
                s.storname,
                c.cityname,
                s.storest,
                COUNT(p.place_no) AS placement_line_count,
                COUNT(DISTINCT d.delivref) AS delivery_count,
                COUNT(DISTINCT p.prodcode) AS product_count
            FROM stores s
            INNER JOIN cities c
                ON c.citycode = s.citycode
            LEFT JOIN deliveries d
                ON d.store_no = s.store_no
                AND d.delivdt >= ?
                AND d.delivdt < DATE_ADD(?, INTERVAL 1 DAY)
            LEFT JOIN placements p
                ON p.delivref = d.delivref
            WHERE s.regdate <= ?
            """);

        List<Object> params = new ArrayList<>();

        params.add(Date.valueOf(startDate));
        params.add(Date.valueOf(endDate));
        params.add(Date.valueOf(endDate));

        if (hasText(storeNo)) {
            sql.append(" AND s.store_no = ?");
            params.add(storeNo.trim());
        }

        if (hasText(cityName)) {
            sql.append(" AND c.cityname = ?");
            params.add(cityName.trim());
        }

        if (hasText(storeStatus)
                && !"All".equalsIgnoreCase(storeStatus.trim())) {
            sql.append(" AND s.storest = ?");
            params.add(storeStatus.trim());
        }

        sql.append("""
            GROUP BY
                s.store_no,
                s.storname,
                c.cityname,
                s.storest
            HAVING COUNT(p.place_no) >= ?
            ORDER BY
                placement_line_count DESC,
                s.store_no ASC
            """);

        params.add(minimumLines);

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
                            rs.getString("storest"),
                            rs.getInt("placement_line_count"),
                            rs.getInt("delivery_count"),
                            rs.getInt("product_count")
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
