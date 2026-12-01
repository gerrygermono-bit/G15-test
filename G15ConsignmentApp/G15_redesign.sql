USE G15_consign;

-- =====================================================================
-- 0. PRE-CHECKS: every query below must return 0 rows before you continue
-- =====================================================================
-- city code -> more than one city name
SELECT citycode FROM stores GROUP BY citycode HAVING COUNT(DISTINCT cityname) > 1;
-- one delivery ref -> more than one store or date
SELECT delivref FROM placements
 GROUP BY delivref HAVING COUNT(DISTINCT store_no) > 1 OR COUNT(DISTINCT placedt) > 1;
-- one receipt -> inconsistent date / method / payment reference
SELECT rcpt_no FROM remittances
 GROUP BY rcpt_no
 HAVING COUNT(DISTINCT recvdate) > 1 OR COUNT(DISTINCT paymode) > 1
     OR COUNT(DISTINCT IFNULL(payref, '')) > 1;
-- one receipt -> sales from more than one store
SELECT r.rcpt_no
  FROM remittances r
  JOIN movements m  ON m.move_no  = r.move_no
  JOIN placements p ON p.place_no = m.place_no
 GROUP BY r.rcpt_no HAVING COUNT(DISTINCT p.store_no) > 1;

-- =====================================================================
-- 1. CITIES: one name per city code
-- =====================================================================
CREATE TABLE cities (
  citycode VARCHAR(12)  NOT NULL,
  cityname VARCHAR(100) NOT NULL,
  PRIMARY KEY (citycode)
) ENGINE = InnoDB;

INSERT INTO cities (citycode, cityname)
SELECT DISTINCT citycode, cityname FROM stores;

ALTER TABLE stores
  ADD CONSTRAINT fk_store_city FOREIGN KEY (citycode) REFERENCES cities (citycode)
  ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE stores DROP COLUMN cityname;

-- =====================================================================
-- 2. CATEGORIES and UNITS: shared explanations
-- =====================================================================
CREATE TABLE categories (
  category    VARCHAR(20)  NOT NULL,
  description VARCHAR(200) NOT NULL,
  PRIMARY KEY (category)
) ENGINE = InnoDB;
INSERT INTO categories VALUES
 ('Stationery', 'Paper goods, writing and desk items'),
 ('Homeware',   'Household and kitchen items'),
 ('Accessories','Wearable and carry accessories'),
 ('Giftware',   'Gift items and gift sets');

CREATE TABLE units (
  unit        VARCHAR(10)  NOT NULL,
  description VARCHAR(200) NOT NULL,
  PRIMARY KEY (unit)
) ENGINE = InnoDB;
INSERT INTO units VALUES
 ('Piece', 'One loose item counted individually'),
 ('Pack',  'One intact registered pack; never auto-converted to pieces');

ALTER TABLE products
  MODIFY category VARCHAR(20) NOT NULL,
  MODIFY unit     VARCHAR(10) NOT NULL;
ALTER TABLE products
  ADD CONSTRAINT fk_product_category FOREIGN KEY (category) REFERENCES categories (category),
  ADD CONSTRAINT fk_product_unit     FOREIGN KEY (unit)     REFERENCES units (unit),
  ADD CONSTRAINT ck_product_price    CHECK (listprc > 0);

-- =====================================================================
-- 3. DELIVERIES: store and date live once per delivery document
-- =====================================================================
CREATE TABLE deliveries (
  delivref VARCHAR(24) NOT NULL,
  store_no VARCHAR(16) NOT NULL,
  delivdt  DATE        NOT NULL,
  PRIMARY KEY (delivref),
  CONSTRAINT fk_delivery_store FOREIGN KEY (store_no) REFERENCES stores (store_no)
    ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

INSERT INTO deliveries (delivref, store_no, delivdt)
SELECT delivref, MIN(store_no), MIN(placedt) FROM placements GROUP BY delivref;

ALTER TABLE placements DROP FOREIGN KEY fk_store_placement;
ALTER TABLE placements DROP COLUMN store_no, DROP COLUMN placedt;
ALTER TABLE placements
  ADD CONSTRAINT fk_placement_delivery FOREIGN KEY (delivref) REFERENCES deliveries (delivref)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  ADD CONSTRAINT ck_place_qty   CHECK (qty > 0),
  ADD CONSTRAINT ck_place_price CHECK (refprice > 0),
  ADD CONSTRAINT ck_place_comm  CHECK (commrate >= 0 AND commrate <= 100),
  ADD CONSTRAINT ck_place_days  CHECK (due_days > 0);

-- =====================================================================
-- 4. MOVEMENTS: split sale-only and return-only facts into subtype tables
-- =====================================================================
ALTER TABLE movements MODIFY movetype VARCHAR(6) NOT NULL;
ALTER TABLE movements
  ADD CONSTRAINT ck_move_type  CHECK (movetype IN ('Sale', 'Return')),
  ADD CONSTRAINT ck_move_qty   CHECK (qty > 0),
  ADD CONSTRAINT ck_move_dates CHECK (recorddt >= eventdt),
  ADD UNIQUE KEY uq_move_type (move_no, movetype);

CREATE TABLE sales (
  move_no  VARCHAR(24)   NOT NULL,
  movetype VARCHAR(6)    NOT NULL DEFAULT 'Sale',
  saleprc  DECIMAL(10,2) NOT NULL,
  saleref  VARCHAR(60)   NOT NULL,
  PRIMARY KEY (move_no),
  CONSTRAINT ck_sales_type  CHECK (movetype = 'Sale'),
  CONSTRAINT ck_sales_price CHECK (saleprc > 0),
  CONSTRAINT fk_sales_move FOREIGN KEY (move_no, movetype)
    REFERENCES movements (move_no, movetype) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE returns (
  move_no  VARCHAR(24) NOT NULL,
  movetype VARCHAR(6)  NOT NULL DEFAULT 'Return',
  retwhy   ENUM('Unsold','Damaged','StoreClosure','Other')  NOT NULL,
  itemcond ENUM('Saleable','Damaged','ForReview')           NOT NULL,
  PRIMARY KEY (move_no),
  CONSTRAINT ck_returns_type CHECK (movetype = 'Return'),
  CONSTRAINT fk_returns_move FOREIGN KEY (move_no, movetype)
    REFERENCES movements (move_no, movetype) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

INSERT INTO sales (move_no, movetype, saleprc, saleref)
SELECT move_no, 'Sale', saleprc, saleref FROM movements WHERE movetype = 'Sale';

INSERT INTO returns (move_no, movetype, retwhy, itemcond)
SELECT move_no, 'Return', retwhy, itemcond FROM movements WHERE movetype = 'Return';

ALTER TABLE movements
  DROP COLUMN saleprc, DROP COLUMN saleref, DROP COLUMN retwhy, DROP COLUMN itemcond;

-- =====================================================================
-- 5. RECEIPTS: receipt-wide facts stored once; remittances = allocation rows
-- =====================================================================
CREATE TABLE receipts (
  rcpt_no  VARCHAR(24) NOT NULL,
  store_no VARCHAR(16) NOT NULL,
  recvdate DATE        NOT NULL,
  paymode  ENUM('Cash','BankTransfer','Check') NOT NULL,
  payref   VARCHAR(60) NULL,
  PRIMARY KEY (rcpt_no),
  CONSTRAINT ck_receipt_payref CHECK (paymode = 'Cash' OR payref IS NOT NULL),
  CONSTRAINT fk_receipt_store FOREIGN KEY (store_no) REFERENCES stores (store_no)
    ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

INSERT INTO receipts (rcpt_no, store_no, recvdate, paymode, payref)
SELECT r.rcpt_no, MIN(d.store_no), MIN(r.recvdate), MIN(r.paymode), MIN(r.payref)
  FROM remittances r
  JOIN movements  m ON m.move_no  = r.move_no
  JOIN placements p ON p.place_no = m.place_no
  JOIN deliveries d ON d.delivref = p.delivref
 GROUP BY r.rcpt_no;

ALTER TABLE remittances DROP FOREIGN KEY fk_sale_remittance;
ALTER TABLE remittances DROP COLUMN recvdate, DROP COLUMN paymode, DROP COLUMN payref;
ALTER TABLE remittances
  ADD CONSTRAINT fk_alloc_receipt FOREIGN KEY (rcpt_no) REFERENCES receipts (rcpt_no)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  ADD CONSTRAINT fk_alloc_sale FOREIGN KEY (move_no) REFERENCES sales (move_no)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  ADD CONSTRAINT ck_alloc_amount CHECK (amount > 0),
  ADD CONSTRAINT ck_alloc_seq    CHECK (alloc_no > 0);

-- =====================================================================
-- 6. COMPATIBILITY VIEWS: SELECTs keep working for the app/reports
-- =====================================================================
CREATE VIEW v_stores AS
SELECT s.store_no, s.storname, s.address, s.citycode, c.cityname,
       s.contact, s.phone, s.regdate, s.storest
  FROM stores s JOIN cities c ON c.citycode = s.citycode;

CREATE VIEW v_placements AS
SELECT p.place_no, p.delivref, d.store_no, p.prodcode, d.delivdt AS placedt,
       p.qty, p.refprice, p.commrate, p.due_days, p.remarks
  FROM placements p JOIN deliveries d ON d.delivref = p.delivref;

CREATE VIEW v_movements AS
SELECT m.move_no, m.place_no, m.movetype, m.eventdt, m.recorddt, m.qty, m.storeref,
       s.saleprc, s.saleref, r.retwhy, r.itemcond, m.remarks
  FROM movements m
  LEFT JOIN sales   s ON s.move_no = m.move_no
  LEFT JOIN returns r ON r.move_no = m.move_no;

CREATE VIEW v_remittances AS
SELECT a.rcpt_no, a.alloc_no, a.move_no, rc.recvdate, a.amount,
       rc.paymode, rc.payref, a.remarks
  FROM remittances a JOIN receipts rc ON rc.rcpt_no = a.rcpt_no;
