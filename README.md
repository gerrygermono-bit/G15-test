# G15-Consignment-Management
Consignment Inventory and Sales Management System (Java + MySQL).

## Database setup (OG / existing `G15_consign`)
Keep existing data by adjusting the OG DB (do not drop/recreate it).
1. Back up `G15_consign` first (Workbench Data Export / mysqldump).
2. In MySQL Workbench run the `0. PRE-CHECKS` queries in `G15ConsignmentApp/G15_redesign.sql` (all must return 0 rows).
3. Run the rest of `G15ConsignmentApp/G15_redesign.sql` to migrate the existing DB in place.
4. Verify tables/views: `cities, deliveries, sales, returns, receipts, remittances, v_stores, v_placements, v_movements, v_remittances`.

Details: `G15ConsignmentApp/database/README_OG_ADJUSTMENT.txt`.

## App config
1. Copy `G15ConsignmentApp/db.properties.example` to `G15ConsignmentApp/db.properties`.
2. Set `db.url`, `db.user`, `db.password` (defaults to `jdbc:mysql://localhost:3306/G15_consign`, user `root`).
   Env vars also work: `MYSQL_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`.

## Run
From `G15ConsignmentApp`:

```powershell
# Maven (if installed)
mvn -DskipTests compile
mvn exec:java
```

```powershell
# No Maven (javac/java)
$jar = "$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar"
New-Item -ItemType Directory -Force target\classes | Out-Null
$files = Get-ChildItem -Recurse src\main\java -Filter *.java | ForEach-Object FullName
javac -d target\classes -cp $jar $files
java -cp "target\classes;$jar" Main
```
