
package model;

import util.DBConnector;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductPlacementCoverageModel {

    public List<PlacementCoverage> getReport(
            LocalDate startDate,
            LocalDate endDate,
            String productCode,
            String category,
            String storeNo,
            int minPlacementLines
    ) throws SQLException {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start and end dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                "Start date cannot be later than end date."
            );
        }

        if (minPlacementLines < 0) {
            throw new IllegalArgumentException(
                "Minimum placement lines cannot be negative."
            );
        }

        String sql = """
            SELECT
                p.prodcode,
                p.prodname,
                p.category,
                p.unit,
                p.prodst,
                COUNT(pl.place_no) AS placement_line_count,
                COUNT(DISTINCT pl.store_no) AS receiving_store_count,
                COALESCE(SUM(pl.qty), 0) AS total_qty_placed
            FROM products p
            LEFT JOIN v_placements pl
                ON p.prodcode = pl.prodcode
                AND pl.placedt BETWEEN ? AND ?
                AND (? = '' OR pl.store_no = ?)
            WHERE p.regdate <= ?
                AND (? = '' OR p.prodcode = ?)
                AND (? = '' OR p.category = ?)
            GROUP BY
                p.prodcode,
                p.prodname,
                p.category,
                p.unit,
                p.prodst
            HAVING COUNT(pl.place_no) >= ?
            ORDER BY
                placement_line_count DESC,
                p.prodcode ASC
            """;

        List<PlacementCoverage> results = new ArrayList<>();

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            String selectedStore = storeNo == null ? "" : storeNo;
            pstmt.setString(3, selectedStore);
            pstmt.setString(4, selectedStore);

            pstmt.setDate(5, Date.valueOf(endDate));

            String selectedProduct = productCode == null ? "" : productCode;
            pstmt.setString(6, selectedProduct);
            pstmt.setString(7, selectedProduct);

            String selectedCategory = category == null ? "" : category;
            pstmt.setString(8, selectedCategory);
            pstmt.setString(9, selectedCategory);

            pstmt.setInt(10, minPlacementLines);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new PlacementCoverage(
                        rs.getString("prodcode"),
                        rs.getString("prodname"),
                        rs.getString("category"),
                        rs.getString("unit"),
                        rs.getString("prodst"),
                        rs.getInt("placement_line_count"),
                        rs.getInt("receiving_store_count"),
                        rs.getLong("total_qty_placed")
                    ));
                }
            }
        }

        return results;
    }

    public static class PlacementCoverage {
        public String productCode;
        public String productName;
        public String category;
        public String unit;
        public String productState;
        public int placementLineCount;
        public int receivingStoreCount;
        public long totalQuantityPlaced;

        public PlacementCoverage(
                String productCode,
                String productName,
                String category,
                String unit,
                String productState,
                int placementLineCount,
                int receivingStoreCount,
                long totalQuantityPlaced
        ) {
            this.productCode = productCode;
            this.productName = productName;
            this.category = category;
            this.unit = unit;
            this.productState = productState;
            this.placementLineCount = placementLineCount;
            this.receivingStoreCount = receivingStoreCount;
            this.totalQuantityPlaced = totalQuantityPlaced;
        }
    }
}

