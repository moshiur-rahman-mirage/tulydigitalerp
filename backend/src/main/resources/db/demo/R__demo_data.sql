-- =============================================================================
-- Demo data for testing: two complete demo businesses.
--
--   20001  Tuly Demo Traders Ltd.       4 active stores + 1 closed, 12 employees,
--                                       11 users, 8 suppliers, 14 customers, 30 products,
--                                       ~4 months of purchases, sales, returns,
--                                       payments, collections and adjustments.
--   20002  Jamuna Hardware & Electric   a small second business, for checking that one
--                                       business never sees another's data.
--
-- Every demo user's password is  Demo@123  (see section 4 for the logins).
--
-- Loaded only by the "demo" profile (spring.flyway.locations includes classpath:db/demo).
-- This is a repeatable migration: Flyway runs it again whenever this file changes.
-- Each run first deletes everything that belongs to businesses 20001 and 20002, so
-- records created in the app for those businesses are removed too.
-- Dates are relative to the day the script runs; the newest documents are dated today.
--
-- Confirmed documents also get the stock (inventory) and ledger (cash_flows) rows that
-- the *_confirm procedures would write. Unlike the procedures, those rows carry the
-- document's own date, so reports have history.
-- Open documents are left unconfirmed so the confirm flow can be tested.
-- =============================================================================


-- -----------------------------------------------------------------------------
-- 1. Remove the previous demo data (children first: cash_flows, adjustment and
--    paymentandcollection reference party; users, codes, ... reference business).
-- -----------------------------------------------------------------------------
DELETE FROM user_permits WHERE zemail LIKE '%@tulydemo.test' OR zemail LIKE '%@jamunademo.test';
DELETE FROM stockcheckview       WHERE zid IN (20001, 20002);
DELETE FROM inventory            WHERE zid IN (20001, 20002);
DELETE FROM cash_flows           WHERE zid IN (20001, 20002);
DELETE FROM adjustment           WHERE zid IN (20001, 20002);
DELETE FROM paymentandcollection WHERE zid IN (20001, 20002);
DELETE FROM salesdetail          WHERE zid IN (20001, 20002);
DELETE FROM salesheader          WHERE zid IN (20001, 20002);
DELETE FROM returndetail         WHERE zid IN (20001, 20002);
DELETE FROM returnheader         WHERE zid IN (20001, 20002);
DELETE FROM receivedetail        WHERE zid IN (20001, 20002);
DELETE FROM receiveheader        WHERE zid IN (20001, 20002);
DELETE FROM users                WHERE zid IN (20001, 20002);
DELETE FROM employee             WHERE zid IN (20001, 20002);
DELETE FROM product              WHERE zid IN (20001, 20002);
DELETE FROM party                WHERE zid IN (20001, 20002);
DELETE FROM codes                WHERE zid IN (20001, 20002);
DELETE FROM business             WHERE zid IN (20001, 20002);


-- -----------------------------------------------------------------------------
-- 2. Businesses
-- -----------------------------------------------------------------------------
INSERT INTO business (zid, xname, xmadd, xtin, xbin, xphone, xcontactphone, zauserid, ztime) VALUES
    (20001, 'Tuly Demo Traders Ltd.', 'House 12, Road 5, Dhanmondi, Dhaka 1205',
            'TIN 100020001', 'BIN 000020001-0101', '02-9660001', '01700020001', 'admin@tulydemo.test', LOCALTIMESTAMP),
    (20002, 'Jamuna Hardware & Electric', 'Station Road, Jamalpur 2000',
            'TIN 100020002', 'BIN 000020002-0101', '0981-62002', '01700020002', 'owner@jamunademo.test', LOCALTIMESTAMP);


-- -----------------------------------------------------------------------------
-- 3. Codes: stores (branches), statuses, product groups/categories/units,
--    departments and designations. Dropdowns show xcode, so xcode is the name.
-- -----------------------------------------------------------------------------

-- Stores. The closed Uttara Outlet is inactive, to test active-only lists.
INSERT INTO codes (ztime, zauserid, zid, xtype, xcode, xlong, xmadd, xphone, zactive)
SELECT LOCALTIMESTAMP, u, z, 'Store', c, l, a, p, act
FROM (VALUES
    (20001, 'admin@tulydemo.test',   'Dhaka Central Warehouse', 'Main warehouse and head office', 'Plot 22, Tejgaon I/A, Dhaka 1208',              '02-8870001',  '1'),
    (20001, 'admin@tulydemo.test',   'Gulshan Showroom',        'Retail showroom',                'Road 11, Gulshan 1, Dhaka 1212',                '02-9890002',  '1'),
    (20001, 'admin@tulydemo.test',   'Mirpur Branch',           'Retail and dealer branch',       'Section 10, Mirpur, Dhaka 1216',                '02-9000003',  '1'),
    (20001, 'admin@tulydemo.test',   'Chattogram Depot',        'Depot for Chattogram dealers',   'Sheikh Mujib Road, Agrabad, Chattogram 4100',   '031-7100004', '1'),
    (20001, 'admin@tulydemo.test',   'Uttara Outlet',           'Closed outlet, kept for history', 'Sector 3, Uttara, Dhaka 1230',                 '02-8950005',  '0'),
    (20002, 'owner@jamunademo.test', 'Jamalpur Main Store',     'Main shop and stock room',       'Station Road, Jamalpur 2000',                   '0981-62002',  '1'),
    (20002, 'owner@jamunademo.test', 'Sharishabari Branch',     'Branch shop',                    'Bazar Road, Sharishabari, Jamalpur 2050',       '0981-62003',  '1')
) AS t(z, u, c, l, a, p, act);

-- The purchase-return list looks store names up under the type 'Branch', so each store
-- is also a Branch.
INSERT INTO codes (ztime, zauserid, zid, xtype, xcode, xlong, xmadd, xphone, zactive)
SELECT ztime, zauserid, zid, 'Branch', xcode, xlong, xmadd, xphone, zactive
FROM codes WHERE zid IN (20001, 20002) AND xtype = 'Store';

INSERT INTO codes (ztime, zauserid, zid, xtype, xcode, xlong, zactive)
SELECT LOCALTIMESTAMP, CASE b.zid WHEN 20001 THEN 'admin@tulydemo.test' ELSE 'owner@jamunademo.test' END,
       b.zid, t.xtype, t.xcode, t.xlong, '1'
FROM (VALUES
    ('Status', 'Open',      'Saved, not yet confirmed'),
    ('Status', 'Confirmed', 'Confirmed and posted')
) AS t(xtype, xcode, xlong)
CROSS JOIN (VALUES (20001), (20002)) AS b(zid);

INSERT INTO codes (ztime, zauserid, zid, xtype, xcode, xlong, zactive)
SELECT LOCALTIMESTAMP, 'admin@tulydemo.test', 20001, xtype, xcode, xlong, '1'
FROM (VALUES
    ('Product Group',    'Electrical',            'Electrical items'),
    ('Product Group',    'Lighting',              'Lamps and fittings'),
    ('Product Group',    'Hardware & Tools',      'Hand and power tools'),
    ('Product Group',    'Plumbing',              'Pipes, fittings and sanitary'),
    ('Product Group',    'Paint',                 'Paint and wall preparation'),
    ('Product Group',    'Safety',                'Personal protective equipment'),
    ('Product Category', 'Cables & Wires',        NULL),
    ('Product Category', 'Switches & Sockets',    NULL),
    ('Product Category', 'Circuit Protection',    NULL),
    ('Product Category', 'Fans',                  NULL),
    ('Product Category', 'LED Lighting',          NULL),
    ('Product Category', 'Outdoor Lighting',      NULL),
    ('Product Category', 'Conventional Lighting', NULL),
    ('Product Category', 'Hand Tools',            NULL),
    ('Product Category', 'Power Tools',           NULL),
    ('Product Category', 'Pipes & Fittings',      NULL),
    ('Product Category', 'Valves',                NULL),
    ('Product Category', 'Sanitary',              NULL),
    ('Product Category', 'Interior Paint',        NULL),
    ('Product Category', 'Exterior Paint',        NULL),
    ('Product Category', 'Wall Preparation',      NULL),
    ('Product Category', 'Protective Gear',       NULL),
    ('Product Unit',     'Pcs',                   'Pieces'),
    ('Product Unit',     'Box',                   'Box'),
    ('Product Unit',     'Carton',                'Carton'),
    ('Product Unit',     'Coil',                  'Coil'),
    ('Product Unit',     'Roll',                  'Roll'),
    ('Product Unit',     'Set',                   'Set'),
    ('Product Unit',     'Dozen',                 '12 pieces'),
    ('Product Unit',     'Pair',                  'Pair'),
    ('Product Unit',     'Bag',                   'Bag'),
    ('Product Unit',     'Bucket',                'Bucket'),
    ('Product Unit',     'Ltr',                   'Litre'),
    ('Product Unit',     'Kg',                    'Kilogram'),
    ('Department',       'Management',            NULL),
    ('Department',       'Sales',                 NULL),
    ('Department',       'Accounts',              NULL),
    ('Department',       'Procurement',           NULL),
    ('Department',       'Warehouse',             NULL),
    ('Department',       'IT',                    NULL),
    ('Designation',      'Managing Director',     NULL),
    ('Designation',      'General Manager',       NULL),
    ('Designation',      'Branch Manager',        NULL),
    ('Designation',      'Sales Executive',       NULL),
    ('Designation',      'Accountant',            NULL),
    ('Designation',      'Purchase Officer',      NULL),
    ('Designation',      'Store Keeper',          NULL),
    ('Designation',      'IT Officer',            NULL)
) AS t(xtype, xcode, xlong);

INSERT INTO codes (ztime, zauserid, zid, xtype, xcode, xlong, zactive)
SELECT LOCALTIMESTAMP, 'owner@jamunademo.test', 20002, xtype, xcode, xlong, '1'
FROM (VALUES
    ('Product Group',    'Hardware',           NULL),
    ('Product Group',    'Building Materials', NULL),
    ('Product Group',    'Electrical',         NULL),
    ('Product Category', 'Wire & Nails',       NULL),
    ('Product Category', 'Cement',             NULL),
    ('Product Category', 'Roofing',            NULL),
    ('Product Category', 'Door Fittings',      NULL),
    ('Product Category', 'Locks',              NULL),
    ('Product Category', 'Lighting',           NULL),
    ('Product Category', 'Accessories',        NULL),
    ('Product Category', 'Cables & Wires',     NULL),
    ('Product Unit',     'Pcs',                'Pieces'),
    ('Product Unit',     'Kg',                 'Kilogram'),
    ('Product Unit',     'Bag',                'Bag'),
    ('Product Unit',     'Bundle',             'Bundle'),
    ('Product Unit',     'Dozen',              '12 pieces'),
    ('Product Unit',     'Carton',             'Carton'),
    ('Product Unit',     'Coil',               'Coil'),
    ('Department',       'Management',         NULL),
    ('Department',       'Sales',              NULL),
    ('Department',       'Warehouse',          NULL),
    ('Designation',      'Proprietor',         NULL),
    ('Designation',      'Salesman',           NULL),
    ('Designation',      'Cashier',            NULL),
    ('Designation',      'Store Keeper',       NULL)
) AS t(xtype, xcode, xlong);


-- -----------------------------------------------------------------------------
-- 4. Employees and users. Staff codes follow the app's format ("1" + 3 digits).
--    Login is by email alone, so the emails are unique across businesses.
--
--    20001  admin@tulydemo.test          ADMIN      Managing Director
--           manager@tulydemo.test        ADMIN      General Manager
--           dhaka.sales@tulydemo.test    USER       sells from Dhaka Central Warehouse
--           gulshan@tulydemo.test        USER       sells from Gulshan Showroom
--           mirpur@tulydemo.test         USER       sells from Mirpur Branch (view-only on products)
--           ctg@tulydemo.test            USER       sells from Chattogram Depot
--           accounts@tulydemo.test       USER       payments, collections, adjustments
--           purchase@tulydemo.test       INVENTORY  purchases and purchase returns
--           store@tulydemo.test          INVENTORY  warehouse (may not delete products)
--           ctg.store@tulydemo.test      INVENTORY  Chattogram store keeper
--           former.staff@tulydemo.test   inactive: login must be refused
--    20002  owner@jamunademo.test        ADMIN
--           cashier@jamunademo.test      USER       (view-only on products)
--           sharishabari@jamunademo.test USER
-- -----------------------------------------------------------------------------
INSERT INTO employee (ztime, zauserid, zid, xstaff, xname, xdeptname, xdesignation, xmobile,
                      xmadd, xpadd, xbirthdate, xnid, is_active)
SELECT LOCALTIMESTAMP, CASE z WHEN 20001 THEN 'admin@tulydemo.test' ELSE 'owner@jamunademo.test' END,
       z, s, n, d, g, m, a, pa, b::date, nid, act
FROM (VALUES
    (20001, '1001', 'Md. Rafiqul Islam',  'Management',  'Managing Director', '01710001001', 'Dhanmondi 9/A, Dhaka',     'Tangail',      '1974-03-12', '1974261000001', true),
    (20001, '1002', 'Nusrat Jahan',       'Management',  'General Manager',   '01710001002', 'Lalmatia, Dhaka',          'Cumilla',      '1982-07-25', '1982191000002', true),
    (20001, '1003', 'Tanvir Ahmed',       'Sales',       'Branch Manager',    '01710001003', 'Badda, Dhaka',             'Barishal',     '1986-11-02', '1986061000003', true),
    (20001, '1004', 'Sharmin Sultana',    'Sales',       'Sales Executive',   '01710001004', 'Tejgaon, Dhaka',           'Pabna',        '1993-01-18', '1993761000004', true),
    (20001, '1005', 'Arif Hossain',       'Sales',       'Sales Executive',   '01710001005', 'Mirpur 2, Dhaka',          'Bogura',       '1991-05-30', '1991101000005', true),
    (20001, '1006', 'Mahmudul Hasan',     'Sales',       'Branch Manager',    '01710001006', 'Halishahar, Chattogram',   'Feni',         '1984-09-14', '1984301000006', true),
    (20001, '1007', 'Shirin Akter',       'Accounts',    'Accountant',        '01710001007', 'Mohammadpur, Dhaka',       'Jamalpur',     '1989-02-08', '1989391000007', true),
    (20001, '1008', 'Kamrul Islam',       'Warehouse',   'Store Keeper',      '01710001008', 'Tejgaon, Dhaka',           'Kishoreganj',  '1990-12-21', '1990481000008', true),
    (20001, '1009', 'Sohel Rana',         'Procurement', 'Purchase Officer',  '01710001009', 'Rampura, Dhaka',           'Rajshahi',     '1988-04-03', '1988811000009', true),
    (20001, '1010', 'Jannatul Ferdous',   'IT',          'IT Officer',        '01710001010', 'Shyamoli, Dhaka',          'Khulna',       '1995-08-16', '1995471000010', true),
    (20001, '1011', 'Rakib Hasan',        'Warehouse',   'Store Keeper',      '01710001011', 'Agrabad, Chattogram',      'Chattogram',   '1992-10-09', '1992151000011', true),
    (20001, '1012', 'Abdul Mannan',       'Sales',       'Sales Executive',   '01710001012', 'Mirpur 11, Dhaka',         'Gaibandha',    '1985-06-27', '1985321000012', false),
    (20002, '1013', 'Md. Jahangir Alam',  'Management',  'Proprietor',        '01710001013', 'Station Road, Jamalpur',   'Jamalpur',     '1970-01-15', '1970391000013', true),
    (20002, '1014', 'Rina Begum',         'Sales',       'Cashier',           '01710001014', 'Jamalpur Sadar',           'Jamalpur',     '1990-03-22', '1990391000014', true),
    (20002, '1015', 'Faruk Mia',          'Warehouse',   'Store Keeper',      '01710001015', 'Jamalpur Sadar',           'Sherpur',      '1987-07-07', '1987891000015', true),
    (20002, '1016', 'Sumon Mia',          'Sales',       'Salesman',          '01710001016', 'Sharishabari, Jamalpur',   'Jamalpur',     '1996-12-01', '1996391000016', true)
) AS t(z, s, n, d, g, m, a, pa, b, nid, act);

-- Password for every demo user: Demo@123 (BCrypt, as Spring Security's BCryptPasswordEncoder writes it).
INSERT INTO users (ztime, zauserid, zid, zemail, xpassword, xrole, zactive, xwh, xstaff, roleid)
SELECT LOCALTIMESTAMP, CASE z WHEN 20001 THEN 'admin@tulydemo.test' ELSE 'owner@jamunademo.test' END,
       z, e, '$2a$10$rC6jwGzyqr6g.GOfUTnrGOMPRSsUODZ26vucgrPuoTmvMNZoQB5oG', r, act, wh, s, rid
FROM (VALUES
    (20001, 'admin@tulydemo.test',          '1001', 1, 'ADMIN',     'Dhaka Central Warehouse', '1'),
    (20001, 'manager@tulydemo.test',        '1002', 1, 'ADMIN',     'Dhaka Central Warehouse', '1'),
    (20001, 'dhaka.sales@tulydemo.test',    '1004', 2, 'USER',      'Dhaka Central Warehouse', '1'),
    (20001, 'gulshan@tulydemo.test',        '1003', 2, 'USER',      'Gulshan Showroom',        '1'),
    (20001, 'mirpur@tulydemo.test',         '1005', 2, 'USER',      'Mirpur Branch',           '1'),
    (20001, 'ctg@tulydemo.test',            '1006', 2, 'USER',      'Chattogram Depot',        '1'),
    (20001, 'accounts@tulydemo.test',       '1007', 2, 'USER',      'Dhaka Central Warehouse', '1'),
    (20001, 'purchase@tulydemo.test',       '1009', 3, 'INVENTORY', 'Dhaka Central Warehouse', '1'),
    (20001, 'store@tulydemo.test',          '1008', 3, 'INVENTORY', 'Dhaka Central Warehouse', '1'),
    (20001, 'ctg.store@tulydemo.test',      '1011', 3, 'INVENTORY', 'Chattogram Depot',        '1'),
    (20001, 'former.staff@tulydemo.test',   '1012', 2, 'USER',      'Mirpur Branch',           '0'),
    (20002, 'owner@jamunademo.test',        '1013', 1, 'ADMIN',     'Jamalpur Main Store',     '1'),
    (20002, 'cashier@jamunademo.test',      '1014', 2, 'USER',      'Jamalpur Main Store',     '1'),
    (20002, 'sharishabari@jamunademo.test', '1016', 2, 'USER',      'Sharishabari Branch',     '1')
) AS t(z, e, s, rid, r, wh, act);

-- Per-user overrides of the role permissions (checked before the role's own).
INSERT INTO user_permits (resource_name, zemail, can_add, can_update, can_delete, can_view, can_view_report) VALUES
    ('PRODUCTS', 'store@tulydemo.test',     true,  true,  false, true, true),
    ('PRODUCTS', 'mirpur@tulydemo.test',    false, false, false, true, false),
    ('PRODUCTS', 'cashier@jamunademo.test', false, false, false, true, false);


-- -----------------------------------------------------------------------------
-- 5. Suppliers and customers. Codes follow the app's format (SUP-/CUS- + 6 digits)
--    and, like the app, are numbered across businesses.
--    SUP-000008 and CUS-000014 have no transactions (newly added parties).
-- -----------------------------------------------------------------------------
INSERT INTO party (ztime, zauserid, zid, xcus, xorg, xtype, xgtype, xmadd, xemail, xphone, xcontact, xcontactmobile)
SELECT LOCALTIMESTAMP, CASE z WHEN 20001 THEN 'admin@tulydemo.test' ELSE 'owner@jamunademo.test' END,
       z, c, o, t, g, a, e, p, cn, cm
FROM (VALUES
    (20001, 'SUP-000001', 'Padma Cables & Wires Ltd.',          'Supplier', 'Local',     'BSCIC I/A, Kushtia 7000',             'sales@padmacables.test',     '071-610001',       'Habibur Rahman', '01711000101'),
    (20001, 'SUP-000002', 'Meghna Electricals',                 'Supplier', 'Local',     'Nawabpur Road, Dhaka 1100',           'order@meghnaelec.test',      '02-9550102',       'Selim Reza',     '01711000102'),
    (20001, 'SUP-000003', 'Karnaphuli Lighting Co.',            'Supplier', 'Local',     'Agrabad C/A, Chattogram 4100',        'info@karnaphulilight.test',  '031-710103',       'Tahmina Khatun', '01711000103'),
    (20001, 'SUP-000004', 'Ningbo ToolPro Trading Co.',         'Supplier', 'Import',    'Yinzhou District, Ningbo, China',     'export@toolpro-ningbo.test', '+86-574-0000104',  'Li Wei',         '+86-13800000104'),
    (20001, 'SUP-000005', 'Surma Pipes & Fittings',             'Supplier', 'Local',     'BSCIC I/A, Sylhet 3100',              'sales@surmapipes.test',      '0821-710105',      'Abdul Hai',      '01711000105'),
    (20001, 'SUP-000006', 'Teesta Paints Ltd.',                 'Supplier', 'Local',     'Tongi I/A, Gazipur 1710',             'dealer@teestapaints.test',   '02-9810106',       'Rezaul Karim',   '01711000106'),
    (20001, 'SUP-000007', 'SafeGuard Equipment BD',             'Supplier', 'Local',     'Banglamotor, Dhaka 1000',             'sales@safeguardbd.test',     '02-9670107',       'Nazmul Huda',    '01711000107'),
    (20001, 'SUP-000008', 'Dhaka Logistics & Carrying',         'Supplier', 'Local',     'Tejgaon, Dhaka 1208',                 'ops@dhakalogistics.test',    '02-8870108',       'Shafiqul Islam', '01711000108'),
    (20001, 'CUS-000001', 'Walk-in Customer',                   'Customer', 'Walk-in',   'Counter sale',                        NULL,                         NULL,               NULL,             NULL),
    (20001, 'CUS-000002', 'Skyline Builders Ltd.',              'Customer', 'Corporate', 'Gulshan Avenue, Dhaka 1212',          'procurement@skyline.test',   '02-9880202',       'Imran Kabir',    '01712000202'),
    (20001, 'CUS-000003', 'Green Valley Developers',            'Customer', 'Corporate', 'Bashundhara R/A, Dhaka 1229',         'store@greenvalley.test',     '02-8410203',       'Mizanur Rahman', '01712000203'),
    (20001, 'CUS-000004', 'Rahman Electric Store',              'Customer', 'Dealer',    'Mirpur 10, Dhaka 1216',               NULL,                         '02-9000204',       'Lutfor Rahman',  '01712000204'),
    (20001, 'CUS-000005', 'Al-Amin Hardware',                   'Customer', 'Dealer',    'Reazuddin Bazar, Chattogram 4000',    NULL,                         '031-610205',       'Al-Amin',        '01712000205'),
    (20001, 'CUS-000006', 'Bismillah Sanitary House',           'Customer', 'Dealer',    'Mirpur 1, Dhaka 1216',                NULL,                         '02-9000206',       'Jalal Uddin',    '01712000206'),
    (20001, 'CUS-000007', 'Brightline Interiors',               'Customer', 'Corporate', 'Road 27, Banani, Dhaka 1213',         'accounts@brightline.test',   '02-9820207',       'Sadia Islam',    '01712000207'),
    (20001, 'CUS-000008', 'City Care Hospital (Facilities)',    'Customer', 'Corporate', 'Panthapath, Dhaka 1215',              'facilities@citycare.test',   '02-9120208',       'Dr. Anwar Hossain', '01712000208'),
    (20001, 'CUS-000009', 'Port City Traders',                  'Customer', 'Dealer',    'Khatunganj, Chattogram 4000',         NULL,                         '031-610209',       'Nurul Alam',     '01712000209'),
    (20001, 'CUS-000010', 'Kamal Hossain',                      'Customer', 'Retail',    'Sector 7, Uttara, Dhaka 1230',        'kamal.h@example.test',       NULL,               NULL,             '01712000210'),
    (20001, 'CUS-000011', 'Farzana Akter',                      'Customer', 'Retail',    'Dhanmondi 27, Dhaka 1209',            NULL,                         NULL,               NULL,             '01712000211'),
    (20001, 'CUS-000012', 'Delta Knitwear Ltd. (Maintenance)',  'Customer', 'Corporate', 'Ashulia, Savar, Dhaka 1341',          'maintenance@deltaknit.test', '02-7790212',       'Engr. Mostafa',  '01712000212'),
    (20001, 'CUS-000013', 'Sunrise School & College',           'Customer', 'Corporate', 'Mohammadpur, Dhaka 1207',             'admin@sunriseschool.test',   '02-9110213',       'Principal',      '01712000213'),
    (20001, 'CUS-000014', 'Faisal Electric & Lighting',         'Customer', 'Dealer',    'Chashara, Narayanganj 1400',          NULL,                         '02-7630214',       'Faisal Ahmed',   '01712000214'),
    (20002, 'SUP-000009', 'Mymensingh Steel & Hardware',        'Supplier', 'Local',     'Station Road, Mymensingh 2200',       'sales@mymensinghsteel.test', '091-660309',       'Harun Rashid',   '01711000309'),
    (20002, 'SUP-000010', 'Brahmaputra Cement Agency',          'Supplier', 'Local',     'Kachijhuli, Mymensingh 2200',         NULL,                         '091-660310',       'Delwar Hossain', '01711000310'),
    (20002, 'SUP-000011', 'Jamalpur Electric Wholesale',        'Supplier', 'Local',     'Boshonto Bazar, Jamalpur 2000',       NULL,                         '0981-62311',       'Mokhlesur Rahman', '01711000311'),
    (20002, 'CUS-000015', 'Walk-in Customer',                   'Customer', 'Walk-in',   'Counter sale',                        NULL,                         NULL,               NULL,             NULL),
    (20002, 'CUS-000016', 'Hasan Construction',                 'Customer', 'Corporate', 'Court Road, Jamalpur 2000',           NULL,                         '0981-62416',       'Mehedi Hasan',   '01712000416'),
    (20002, 'CUS-000017', 'Upazila Health Complex, Melandah',   'Customer', 'Corporate', 'Melandah, Jamalpur 2010',             NULL,                         '0981-62417',       'Store Officer',  '01712000417'),
    (20002, 'CUS-000018', 'Abdul Karim',                        'Customer', 'Retail',    'Pathalia, Jamalpur 2000',             NULL,                         NULL,               NULL,             '01712000418'),
    (20002, 'CUS-000019', 'Nandina Hardware',                   'Customer', 'Dealer',    'Nandina Bazar, Jamalpur 2020',        NULL,                         NULL,               'Babul Mia',      '01712000419'),
    (20002, 'CUS-000020', 'Melandah Electric',                  'Customer', 'Dealer',    'Melandah Bazar, Jamalpur 2010',       NULL,                         NULL,               'Kawsar Ahmed',   '01712000420')
) AS v(z, c, o, t, g, a, e, p, cn, cm);


-- -----------------------------------------------------------------------------
-- 6. Products. Item codes follow the app's format ("1" + 4 digits).
--    Documents count in the purchase unit (xunitpur); stock is kept in the base unit
--    (xunit), quantity x xcfpur, as the *_confirm procedures do. xcost is the purchase
--    price and xrate the sales price, both per purchase unit. xcus is the usual supplier;
--    the demo purchases are generated from it. Min/max quantities are in the base unit.
--    10030 is inactive (discontinued) and has no transactions.
-- -----------------------------------------------------------------------------
INSERT INTO product (ztime, zauserid, zid, xitem, xdesc, xlong, xgitem, xcatitem, xunit, xunitpur, xcfpur,
                     xunitsel, xcfsel, xcost, xrate, xmrp, xminqty, xmaxqty, xreordqty, xbrand, xcus,
                     zactive, xdateeff)
SELECT LOCALTIMESTAMP, CASE z WHEN 20001 THEN 'admin@tulydemo.test' ELSE 'owner@jamunademo.test' END,
       z, i, d, l, g, c, u, up, cf, up, cf, cost, rate, mrp, mn, mx, mn * 2, b, s, act, CURRENT_DATE - 180
FROM (VALUES
    (20001, '10001', 'Copper Cable 1.5 rm (90 m Coil)',       'PVC insulated single-core copper house wiring cable', 'Electrical',       'Cables & Wires',        'Coil',   'Coil',   1,  3150, 3600, 3750, 10,  150,  'Padma',     'SUP-000001', '1'),
    (20001, '10002', 'Copper Cable 2.5 rm (90 m Coil)',       'PVC insulated single-core copper house wiring cable', 'Electrical',       'Cables & Wires',        'Coil',   'Coil',   1,  4950, 5600, 5850, 10,  150,  'Padma',     'SUP-000001', '1'),
    (20001, '10003', 'Copper Cable 4.0 rm (90 m Coil)',       'PVC insulated single-core copper cable for AC lines', 'Electrical',       'Cables & Wires',        'Coil',   'Coil',   1,  7800, 8800, 9200, 5,   80,   'Padma',     'SUP-000001', '1'),
    (20001, '10004', 'Twin Flexible Wire 23/76 (100 m Roll)', 'Twin-core flexible wire for appliances',              'Electrical',       'Cables & Wires',        'Roll',   'Roll',   1,  2250, 2600, 2750, 10,  120,  'Padma',     'SUP-000001', '1'),
    (20001, '10005', '1-Gang 1-Way Switch',                   'Piano-type switch, 10 A, white. Bought in boxes of 10', 'Electrical',     'Switches & Sockets',    'Pcs',    'Box',    10, 850,  1100, 1200, 50,  800,  'Meghna',    'SUP-000002', '1'),
    (20001, '10006', '2-Pin Socket 10 A',                     'Flush-mount socket. Bought in boxes of 10',           'Electrical',       'Switches & Sockets',    'Pcs',    'Box',    10, 900,  1150, 1250, 50,  800,  'Meghna',    'SUP-000002', '1'),
    (20001, '10007', '3-Pin Universal Socket 13 A',           'Universal socket with shutter. Bought in boxes of 10', 'Electrical',      'Switches & Sockets',    'Pcs',    'Box',    10, 1350, 1700, 1850, 50,  600,  'Meghna',    'SUP-000002', '1'),
    (20001, '10008', 'MCB Single Pole 32 A',                  'Miniature circuit breaker, C curve',                  'Electrical',       'Circuit Protection',    'Pcs',    'Pcs',    1,  320,  420,  450,  20,  300,  'Meghna',    'SUP-000002', '1'),
    (20001, '10009', 'MCB Double Pole 63 A',                  'Miniature circuit breaker, C curve',                  'Electrical',       'Circuit Protection',    'Pcs',    'Pcs',    1,  980,  1250, 1350, 10,  150,  'Meghna',    'SUP-000002', '1'),
    (20001, '10010', 'LED Bulb 12 W B22',                     'Cool daylight LED bulb. Bought in cartons of 20',     'Lighting',         'LED Lighting',          'Pcs',    'Carton', 20, 2600, 3400, 3600, 100, 2000, 'LumiBright','SUP-000003', '1'),
    (20001, '10011', 'LED Tube Light 20 W (4 ft)',            'T8 LED tube with fitting',                            'Lighting',         'LED Lighting',          'Pcs',    'Pcs',    1,  310,  420,  450,  30,  400,  'LumiBright','SUP-000003', '1'),
    (20001, '10012', 'LED Flood Light 50 W',                  'IP65 outdoor flood light',                            'Lighting',         'Outdoor Lighting',      'Pcs',    'Pcs',    1,  1450, 1900, 2050, 10,  120,  'LumiBright','SUP-000003', '1'),
    (20001, '10013', 'LED Panel Light 18 W (Square)',         'Recessed ceiling panel',                              'Lighting',         'LED Lighting',          'Pcs',    'Pcs',    1,  780,  1050, 1150, 20,  250,  'LumiBright','SUP-000003', '1'),
    (20001, '10014', 'Ceiling Fan 56" (Brown)',               '3-blade ceiling fan with regulator',                  'Electrical',       'Fans',                  'Pcs',    'Pcs',    1,  3400, 4200, 4500, 5,   80,   'Meghna',    'SUP-000002', '1'),
    (20001, '10015', 'Combination Plier 8"',                  'Insulated handle. Bought by the dozen',               'Hardware & Tools', 'Hand Tools',            'Pcs',    'Dozen',  12, 2400, 3120, 3360, 24,  300,  'ToolPro',   'SUP-000004', '1'),
    (20001, '10016', 'Screwdriver Set (6 pcs)',               'Flat and Phillips, magnetic tips',                    'Hardware & Tools', 'Hand Tools',            'Set',    'Set',    1,  420,  590,  650,  10,  150,  'ToolPro',   'SUP-000004', '1'),
    (20001, '10017', 'Impact Drill 13 mm 650 W',              'Variable speed, with chuck key',                      'Hardware & Tools', 'Power Tools',           'Pcs',    'Pcs',    1,  3900, 4950, 5300, 5,   60,   'ToolPro',   'SUP-000004', '1'),
    (20001, '10018', 'Angle Grinder 4" 850 W',                'With side handle and guard',                          'Hardware & Tools', 'Power Tools',           'Pcs',    'Pcs',    1,  3300, 4200, 4500, 5,   60,   'ToolPro',   'SUP-000004', '1'),
    (20001, '10019', 'Measuring Tape 5 m',                    'Steel tape with lock. Bought by the dozen',           'Hardware & Tools', 'Hand Tools',            'Pcs',    'Dozen',  12, 1300, 1800, 1950, 24,  300,  'ToolPro',   'SUP-000004', '1'),
    (20001, '10020', 'uPVC Pipe 1/2" (20 ft)',                'Pressure pipe, class B',                              'Plumbing',         'Pipes & Fittings',      'Pcs',    'Pcs',    1,  210,  280,  300,  50,  600,  'AquaFlow',  'SUP-000005', '1'),
    (20001, '10021', 'uPVC Pipe 1" (20 ft)',                  'Pressure pipe, class B',                              'Plumbing',         'Pipes & Fittings',      'Pcs',    'Pcs',    1,  430,  560,  600,  30,  400,  'AquaFlow',  'SUP-000005', '1'),
    (20001, '10022', 'PPR Elbow 1/2"',                        '90 degree elbow. Bought in bags of 50',               'Plumbing',         'Pipes & Fittings',      'Pcs',    'Bag',    50, 900,  1250, 1350, 200, 3000, 'AquaFlow',  'SUP-000005', '1'),
    (20001, '10023', 'Ball Valve 3/4" (Brass)',               'Full-bore brass ball valve',                          'Plumbing',         'Valves',                'Pcs',    'Pcs',    1,  260,  350,  380,  20,  300,  'AquaFlow',  'SUP-000005', '1'),
    (20001, '10024', 'Wash Basin Mixer Tap',                  'Chrome-plated single-lever mixer',                    'Plumbing',         'Sanitary',              'Pcs',    'Pcs',    1,  1650, 2200, 2400, 5,   60,   'AquaFlow',  'SUP-000005', '1'),
    (20001, '10025', 'Interior Emulsion, White (18 L)',       'Washable interior emulsion. Sold by the 18 L bucket', 'Paint',            'Interior Paint',        'Ltr',    'Bucket', 18, 5400, 6500, 6900, 90,  1800, 'ColorMax',  'SUP-000006', '1'),
    (20001, '10026', 'Weather Coat Exterior Paint (18 L)',    'Exterior emulsion. Sold by the 18 L bucket',          'Paint',            'Exterior Paint',        'Ltr',    'Bucket', 18, 7200, 8600, 9100, 90,  1800, 'ColorMax',  'SUP-000006', '1'),
    (20001, '10027', 'Wall Putty (20 kg Bag)',                'Cement-based wall putty',                             'Paint',            'Wall Preparation',      'Kg',     'Bag',    20, 780,  980,  1050, 200, 4000, 'ColorMax',  'SUP-000006', '1'),
    (20001, '10028', 'Safety Helmet (Yellow)',                'HDPE shell, adjustable ratchet',                      'Safety',           'Protective Gear',       'Pcs',    'Pcs',    1,  240,  350,  380,  20,  300,  'SafeGuard', 'SUP-000007', '1'),
    (20001, '10029', 'Cotton Hand Gloves',                    'Knitted cotton work gloves. Bought by the dozen',     'Safety',           'Protective Gear',       'Pair',   'Dozen',  12, 420,  600,  650,  60,  1200, 'SafeGuard', 'SUP-000007', '1'),
    (20001, '10030', 'Fluorescent Tube Light 40 W',           'Discontinued: replaced by LED tube 10011',            'Lighting',         'Conventional Lighting', 'Pcs',    'Pcs',    1,  150,  220,  240,  0,   0,    'LumiBright','SUP-000003', '0'),
    (20002, '10031', 'GI Binding Wire 18 SWG',                'Galvanised binding wire',                             'Hardware',           'Wire & Nails',        'Kg',     'Kg',     1,  140,  175,  185,  50,  800,  NULL,        'SUP-000009', '1'),
    (20002, '10032', 'Wire Nails 3"',                         'Common wire nails',                                   'Hardware',           'Wire & Nails',        'Kg',     'Kg',     1,  120,  150,  160,  50,  800,  NULL,        'SUP-000009', '1'),
    (20002, '10033', 'Portland Composite Cement (50 kg)',     'PCC cement bag',                                      'Building Materials', 'Cement',              'Bag',    'Bag',    1,  520,  580,  600,  50,  1000, 'Brahmaputra','SUP-000010','1'),
    (20002, '10034', 'Corrugated Iron Sheet 0.32 mm',         'CI roofing sheet. Bought in bundles of 12',           'Building Materials', 'Roofing',             'Pcs',    'Bundle', 12, 11500, 12800, 13200, 24, 480, NULL,       'SUP-000009', '1'),
    (20002, '10035', 'Door Hinge 4"',                         'Steel butt hinge. Bought by the dozen',               'Hardware',           'Door Fittings',       'Pcs',    'Dozen',  12, 540,  720,  780,  24,  360,  NULL,        'SUP-000009', '1'),
    (20002, '10036', 'Padlock 50 mm',                         'Brass padlock with 3 keys',                           'Hardware',           'Locks',               'Pcs',    'Pcs',    1,  260,  350,  380,  10,  150,  NULL,        'SUP-000009', '1'),
    (20002, '10037', 'LED Bulb 15 W E27',                     'Screw-type LED bulb. Bought in cartons of 20',        'Electrical',         'Lighting',            'Pcs',    'Carton', 20, 2800, 3600, 3800, 40,  800,  NULL,        'SUP-000011', '1'),
    (20002, '10038', 'Extension Board 4-Socket',              'With switch and 3 m cord',                            'Electrical',         'Accessories',         'Pcs',    'Pcs',    1,  380,  520,  560,  10,  150,  NULL,        'SUP-000011', '1'),
    (20002, '10039', 'House Wire 1.5 rm (90 m Coil)',         'PVC insulated copper wire',                           'Electrical',         'Cables & Wires',      'Coil',   'Coil',   1,  3000, 3450, 3600, 5,   80,   NULL,        'SUP-000011', '1'),
    (20002, '10040', 'Rechargeable Torch Light',              'LED torch with USB charging',                         'Electrical',         'Accessories',         'Pcs',    'Pcs',    1,  450,  620,  680,  10,  150,  NULL,        'SUP-000011', '1')
) AS v(z, i, d, l, g, c, u, up, cf, cost, rate, mrp, mn, mx, b, s, act);


-- -----------------------------------------------------------------------------
-- 7. Helpers for the transactions (temporary: dropped at the end of this script)
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS pg_temp.demo_counter;
CREATE TEMP TABLE demo_counter (tbl text, prefix text, last_no bigint NOT NULL, PRIMARY KEY (tbl, prefix));

-- Next document number: prefix + zero-padded counter, as the app generates them. Like the
-- app, numbering is shared by all businesses, so it continues after the highest number
-- already in the table.
CREATE OR REPLACE FUNCTION pg_temp.demo_next_no(p_table text, p_column text, p_prefix text, p_width int)
RETURNS text LANGUAGE plpgsql AS $fn$
DECLARE
    v_no bigint;
BEGIN
    UPDATE demo_counter SET last_no = last_no + 1
     WHERE tbl = p_table AND prefix = p_prefix
    RETURNING last_no INTO v_no;
    IF v_no IS NULL THEN
        EXECUTE format('SELECT COALESCE(MAX(CASE WHEN substr(%1$I, $2) ~ ''^[0-9]+$'' THEN substr(%1$I, $2)::bigint END), 0)'
                       ' FROM %2$I WHERE %1$I LIKE $1', p_column, p_table)
           INTO v_no USING p_prefix || '%', length(p_prefix) + 1;
        v_no := v_no + 1;
        INSERT INTO demo_counter VALUES (p_table, p_prefix, v_no);
    END IF;
    RETURN p_prefix || lpad(v_no::text, p_width, '0');
END
$fn$;

-- A working-hours timestamp on the document's date.
CREATE OR REPLACE FUNCTION pg_temp.demo_time(p_date date, p_doc text)
RETURNS timestamp LANGUAGE sql AS $fn$
    SELECT p_date + time '09:00' + ((right(p_doc, 4))::int * 37 % 540) * interval '1 minute';
$fn$;

-- The active user of a department, preferring one posted at the given store.
CREATE OR REPLACE FUNCTION pg_temp.demo_user(p_zid int, p_dept text, p_wh text, p_fallback text)
RETURNS text LANGUAGE sql AS $fn$
    SELECT COALESCE((SELECT u.zemail
                       FROM users u JOIN employee e ON e.zid = u.zid AND e.xstaff = u.xstaff
                      WHERE u.zid = p_zid AND u.zactive = '1' AND e.xdeptname = p_dept
                        AND (p_wh IS NULL OR u.xwh = p_wh)
                      ORDER BY u.zemail LIMIT 1), p_fallback);
$fn$;

-- One stock movement, as the *_confirm procedures write it: quantity in the base unit
-- (document quantity x xcfpur), value = line amount.
CREATE OR REPLACE FUNCTION pg_temp.demo_stock(p_zid int, p_user text, p_ts timestamp, p_doc text, p_row int,
                                              p_item text, p_wh text, p_date date, p_qty numeric,
                                              p_amount numeric, p_sign int, p_prefix text, p_width int)
RETURNS void LANGUAGE plpgsql AS $fn$
BEGIN
    INSERT INTO inventory (ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate, xqty, xval, xvalpost,
                           xdocnum, xdocrow, xnote, xsign, xunit, xrate)
    SELECT p_ts, p_user, p_zid, pg_temp.demo_next_no('inventory', 'ximtrnnum', p_prefix, p_width),
           p.xitem, p_wh, p_date, (p_qty * p.xcfpur)::int, p_amount, 0, p_doc, p_row, '', p_sign, p.xunit,
           round(p_amount / (p_qty * p.xcfpur), 3)
      FROM product p
     WHERE p.zid = p_zid AND p.xitem = p_item;
END
$fn$;

-- One ledger (cash_flows) row, in BDT.
CREATE OR REPLACE FUNCTION pg_temp.demo_ledger(p_zid int, p_user text, p_ts timestamp, p_voucher text,
                                               p_party text, p_date date, p_amount numeric, p_note text,
                                               p_sign int, p_wh text, p_due date, p_type text,
                                               p_typetrn text, p_doc text)
RETURNS void LANGUAGE plpgsql AS $fn$
BEGIN
    INSERT INTO cash_flows (ztime, zid, zauserid, xvoucher, xcus, xdate, xprime, xnote, xsign, xbalprime,
                            xwh, xdatedue, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase)
    VALUES (p_ts, p_zid, p_user, p_voucher, p_party, p_date, p_amount, p_note, p_sign, p_amount,
            p_wh, p_due, p_type, p_typetrn, p_doc, 'BDT', 1, p_amount);
END
$fn$;

-- A purchase receive (GRN) of every active product the supplier sells. When confirmed,
-- stock comes in (GR-) and the supplier is owed the total (voucher = supplier's bill no.).
CREATE OR REPLACE FUNCTION pg_temp.demo_grn(p_zid int, p_user text, p_date date, p_wh text, p_supplier text,
                                            p_note text, p_qty int, p_status text)
RETURNS text LANGUAGE plpgsql AS $fn$
DECLARE
    v_grn   text := pg_temp.demo_next_no('receiveheader', 'xgrnnum', 'GRN-', 6);
    v_bill  text := 'BILL-' || substr(v_grn, 5);
    v_ts    timestamp := pg_temp.demo_time(p_date, v_grn);
    v_total numeric := 0;
    v_row   int := 0;
    v_qty   int;
    p       record;
BEGIN
    INSERT INTO receiveheader (ztime, zauserid, zid, xgrnnum, xdate, xstatusgrn, xstatusap, xref, xnote,
                               xwh, xcus, xdiscamt)
    VALUES (v_ts, p_user, p_zid, v_grn, p_date, p_status, p_status, v_bill, p_note, p_wh, p_supplier, 0);

    FOR p IN SELECT xitem, xcost FROM product
              WHERE zid = p_zid AND xcus = p_supplier AND zactive = '1' ORDER BY xitem LOOP
        v_row := v_row + 1;
        v_qty := p_qty + (v_row * 7 + length(p_wh)) % 9;
        INSERT INTO receivedetail (ztime, zauserid, zid, xgrnnum, xrow, xitem, xqtygrn, xrate, xrategrn, xlineamt)
        VALUES (v_ts, p_user, p_zid, v_grn, v_row, p.xitem, v_qty, p.xcost, p.xcost, v_qty * p.xcost);
        IF p_status = 'Confirmed' THEN
            PERFORM pg_temp.demo_stock(p_zid, p_user, v_ts, v_grn, v_row, p.xitem, p_wh, p_date,
                                       v_qty, v_qty * p.xcost, 1, 'GR-', 6);
        END IF;
        v_total := v_total + v_qty * p.xcost;
    END LOOP;

    IF p_status = 'Confirmed' THEN
        PERFORM pg_temp.demo_ledger(p_zid, p_user, v_ts, v_bill, p_supplier, p_date, v_total,
                                    'Payable from Purchase', -1, p_wh, p_date, 'Supplier', 'Purchase', v_grn);
    END IF;
    RETURN v_grn;
END
$fn$;

-- A sales invoice (INV-) or sales return (SLR-) at the product's sales price. When
-- confirmed, stock goes out (SO--) or comes back (SLR-) and the customer's receivable
-- rises or falls; payment is due in 30 days.
CREATE OR REPLACE FUNCTION pg_temp.demo_sale(p_zid int, p_user text, p_date date, p_wh text, p_customer text,
                                             p_type text, p_items text[], p_qtys int[], p_ref text,
                                             p_note text, p_status text)
RETURNS text LANGUAGE plpgsql AS $fn$
DECLARE
    v_sales boolean := p_type = 'Sales';
    v_inv   text := pg_temp.demo_next_no('salesheader', 'xinvoicenumber', CASE WHEN p_type = 'Sales' THEN 'INV-' ELSE 'SLR-' END, 6);
    v_ts    timestamp := pg_temp.demo_time(p_date, v_inv);
    v_total numeric := 0;
    v_rate  numeric;
    j       int;
BEGIN
    INSERT INTO salesheader (ztime, zauserid, zid, xinvoicenumber, xdate, xstatussales, xstatusap, xref, xnote,
                             xwh, xcus, xdiscamt, xtype)
    VALUES (v_ts, p_user, p_zid, v_inv, p_date, p_status, p_status, p_ref, p_note, p_wh, p_customer, 0, p_type);

    FOR j IN 1 .. array_length(p_items, 1) LOOP
        SELECT xrate INTO v_rate FROM product WHERE zid = p_zid AND xitem = p_items[j];
        INSERT INTO salesdetail (ztime, zauserid, zid, xinvoicenumber, xrow, xitem, xqty, xrate, xlineamt)
        VALUES (v_ts, p_user, p_zid, v_inv, j, p_items[j], p_qtys[j], v_rate, p_qtys[j] * v_rate);
        IF p_status = 'Confirmed' THEN
            PERFORM pg_temp.demo_stock(p_zid, p_user, v_ts, v_inv, j, p_items[j], p_wh, p_date,
                                       p_qtys[j], p_qtys[j] * v_rate,
                                       CASE WHEN v_sales THEN -1 ELSE 1 END,
                                       CASE WHEN v_sales THEN 'SO--' ELSE 'SLR-' END, 8);
        END IF;
        v_total := v_total + p_qtys[j] * v_rate;
    END LOOP;

    IF p_status = 'Confirmed' THEN
        PERFORM pg_temp.demo_ledger(p_zid, p_user, v_ts, v_inv, p_customer, p_date, v_total,
                                    CASE WHEN v_sales THEN 'Receivable from Sales' ELSE 'Sales Return' END,
                                    CASE WHEN v_sales THEN 1 ELSE -1 END, p_wh, p_date + 30,
                                    'Customer', p_type, v_inv);
    END IF;
    RETURN v_inv;
END
$fn$;

-- A purchase return (RTN-) of the first line of a GRN, five days after it. When
-- confirmed, stock goes out (RTN-) and the supplier owes the amount back.
CREATE OR REPLACE FUNCTION pg_temp.demo_purchase_return(p_zid int, p_user text, p_grn text, p_qty int,
                                                        p_note text, p_status text)
RETURNS text LANGUAGE plpgsql AS $fn$
DECLARE
    g      record;
    v_rtn  text := pg_temp.demo_next_no('returnheader', 'xtrnxnum', 'RTN-', 6);
    v_date date;
    v_ts   timestamp;
BEGIN
    SELECT h.xdate, h.xwh, h.xcus, d.xitem, d.xrategrn INTO g
      FROM receiveheader h
      JOIN receivedetail d ON d.zid = h.zid AND d.xgrnnum = h.xgrnnum AND d.xrow = 1
     WHERE h.zid = p_zid AND h.xgrnnum = p_grn;
    v_date := LEAST(g.xdate + 5, CURRENT_DATE);
    v_ts := pg_temp.demo_time(v_date, v_rtn);

    INSERT INTO returnheader (ztime, zauserid, zid, xtrnxnum, xdate, xstatus, xstatusap, xnote, xwh, xcus, xgrnnum)
    VALUES (v_ts, p_user, p_zid, v_rtn, v_date, p_status, p_status, p_note, g.xwh, g.xcus, p_grn);
    INSERT INTO returndetail (ztime, zauserid, zid, xtrnxnum, xrow, xitem, xqty, xrate, xlineamt)
    VALUES (v_ts, p_user, p_zid, v_rtn, 1, g.xitem, p_qty, g.xrategrn, p_qty * g.xrategrn);

    IF p_status = 'Confirmed' THEN
        PERFORM pg_temp.demo_stock(p_zid, p_user, v_ts, v_rtn, 1, g.xitem, g.xwh, v_date,
                                   p_qty, p_qty * g.xrategrn, -1, 'RTN-', 6);
        PERFORM pg_temp.demo_ledger(p_zid, p_user, v_ts, v_rtn, g.xcus, v_date, p_qty * g.xrategrn,
                                    'Receivable from Purchase Return', 1, g.xwh, v_date,
                                    'Supplier', 'Purchase Return', v_rtn);
    END IF;
    RETURN v_rtn;
END
$fn$;

-- A supplier payment (PM--yy) or customer collection (COL-yy). p_ref_prefix makes the
-- reference (cheque, bank transfer, bKash, money receipt); without one the voucher is the
-- document number, as in payment_collection_confirm.
CREATE OR REPLACE FUNCTION pg_temp.demo_payment(p_zid int, p_user text, p_date date, p_type text, p_party text,
                                                p_wh text, p_amount numeric, p_ref_prefix text, p_note text,
                                                p_status text)
RETURNS text LANGUAGE plpgsql AS $fn$
DECLARE
    v_payment boolean := p_type = 'Payment';
    v_trn     text := pg_temp.demo_next_no('paymentandcollection', 'xtrnnumber',
                                           CASE WHEN p_type = 'Payment' THEN 'PM--' ELSE 'COL-' END || to_char(p_date, 'YY'), 6);
    v_ref     text := CASE WHEN p_ref_prefix IS NOT NULL THEN p_ref_prefix || substr(v_trn, 5) END;
    v_ts      timestamp := pg_temp.demo_time(p_date, v_trn);
BEGIN
    INSERT INTO paymentandcollection (ztime, zauserid, zid, xtrnnumber, xdate, xstatus, xstatusap, xref, xnote,
                                      xwh, xcus, xdiscamt, xtype, xlineamt)
    VALUES (v_ts, p_user, p_zid, v_trn, p_date, p_status, p_status, v_ref, p_note, p_wh, p_party, 0, p_type, p_amount);

    IF p_status = 'Confirmed' THEN
        PERFORM pg_temp.demo_ledger(p_zid, p_user, v_ts, COALESCE(v_ref, v_trn), p_party, p_date, p_amount,
                                    CASE WHEN v_payment THEN 'Payment for Purchase' ELSE 'Collection From Sales' END,
                                    CASE WHEN v_payment THEN 1 ELSE -1 END, p_wh, p_date,
                                    CASE WHEN v_payment THEN 'Supplier' ELSE 'Customer' END, p_type, v_trn);
    END IF;
    RETURN v_trn;
END
$fn$;

-- A supplier (SADJyy) or customer (CADJyy) debit/credit adjustment, signed as in
-- adjustment_confirm: Debit +1, Credit -1.
CREATE OR REPLACE FUNCTION pg_temp.demo_adjustment(p_zid int, p_user text, p_date date, p_party_type text,
                                                   p_adj_type text, p_party text, p_wh text, p_amount numeric,
                                                   p_note text, p_status text)
RETURNS text LANGUAGE plpgsql AS $fn$
DECLARE
    v_trn text := pg_temp.demo_next_no('adjustment', 'xtrnnumber',
                                       CASE WHEN p_party_type = 'Supplier' THEN 'SADJ' ELSE 'CADJ' END || to_char(p_date, 'YY'), 6);
    v_ts  timestamp := pg_temp.demo_time(p_date, v_trn);
BEGIN
    INSERT INTO adjustment (ztime, zauserid, zid, xtrnnumber, xdate, xstatus, xstatusap, xnote, xwh, xcus,
                            xdiscamt, xtype, xlineamt, xadjtype)
    VALUES (v_ts, p_user, p_zid, v_trn, p_date, p_status, p_status, p_note, p_wh, p_party,
            0, p_party_type, p_amount, p_adj_type);

    IF p_status = 'Confirmed' THEN
        PERFORM pg_temp.demo_ledger(p_zid, p_user, v_ts, v_trn, p_party, p_date, p_amount,
                                    p_party_type || ' ' || p_adj_type || ' Adjustment',
                                    CASE WHEN p_adj_type = 'Debit' THEN 1 ELSE -1 END, p_wh, p_date,
                                    p_party_type, 'Adjustment', v_trn);
    END IF;
    RETURN v_trn;
END
$fn$;


-- -----------------------------------------------------------------------------
-- 8. Transactions, oldest first, for each demo business:
--    a. opening stock: one confirmed GRN per store per supplier
--    b. restocking GRNs across the period; the newest ones are left Open
--    c. sales invoices up to today; the newest ones are left Open
--    d. sales returns and purchase returns; the last of each is left Open
--    e. one payment per supplier and store, one collection per customer and store
--       (partial, except walk-in customers who pay in full); the newest left Open
--    f. debit and credit adjustments for suppliers and customers; the newest left Open
-- -----------------------------------------------------------------------------
DO $demo$
DECLARE
    plan        record;
    r           record;
    v_today     date := CURRENT_DATE;
    v_main      text;
    v_stores    text[];
    v_suppliers text[];
    v_customers text[];
    v_products  text[];
    v_invoices  text[];
    v_restocks  text[];
    v_items     text[];
    v_qtys      int[];
    v_buyer     text;
    v_accounts  text;
    v_doc       text;
    v_date      date;
    v_wh        text;
    v_party     text;
    v_item      text;
    v_status    text;
    v_amount    numeric;
    v_span      int;
    v_c         int;
    i           int;
    j           int;
BEGIN
    FOR plan IN
        SELECT * FROM (VALUES
            -- zid    admin user               days of history, restock GRNs (open), invoices (open),
            --                                 sales returns, purchase returns, open payments, open collections
            (20001, 'admin@tulydemo.test',   120, 10, 2, 140, 4, 6, 4, 1, 2, ARRAY['CUS-000014']),
            (20002, 'owner@jamunademo.test',  90,  4, 1,  30, 2, 2, 1, 1, 1, ARRAY[]::text[])
        ) AS t(zid, admin_user, history_days, restock_grns, open_grns, invoices, open_invoices,
               sales_returns, purchase_returns, open_payments, open_collections, idle_customers)
    LOOP
        SELECT xwh INTO v_main FROM users WHERE zid = plan.zid AND zemail = plan.admin_user;
        SELECT array_agg(xcode ORDER BY xcode) INTO v_stores
          FROM codes WHERE zid = plan.zid AND xtype = 'Store' AND zactive = '1';
        SELECT array_agg(DISTINCT xcus ORDER BY xcus) INTO v_suppliers
          FROM product WHERE zid = plan.zid AND zactive = '1';
        SELECT array_agg(xcus ORDER BY xcus) INTO v_customers
          FROM party WHERE zid = plan.zid AND xtype = 'Customer' AND xcus <> ALL (plan.idle_customers);
        SELECT array_agg(xitem ORDER BY xitem) INTO v_products
          FROM product WHERE zid = plan.zid AND zactive = '1';
        v_buyer    := pg_temp.demo_user(plan.zid, 'Procurement', NULL, plan.admin_user);
        v_accounts := pg_temp.demo_user(plan.zid, 'Accounts', NULL, plan.admin_user);

        -- a. Opening stock
        FOR i IN 1 .. array_length(v_stores, 1) LOOP
            FOR j IN 1 .. array_length(v_suppliers, 1) LOOP
                PERFORM pg_temp.demo_grn(plan.zid, v_buyer, v_today - plan.history_days + i - 1, v_stores[i],
                                         v_suppliers[j], 'Opening stock', 24 + (i * 5 + j * 3) % 12, 'Confirmed');
            END LOOP;
        END LOOP;

        -- b. Restocking, mostly into the main store
        v_restocks := ARRAY[]::text[];
        v_span := plan.history_days - 20;
        FOR i IN 1 .. plan.restock_grns LOOP
            v_status := CASE WHEN i > plan.restock_grns - plan.open_grns THEN 'Open' ELSE 'Confirmed' END;
            v_date := CASE WHEN v_status = 'Open' THEN v_today - (plan.restock_grns - i)
                           ELSE v_today - plan.history_days + 15 + (i - 1) * v_span / plan.restock_grns END;
            v_wh := CASE WHEN i % 3 = 0 THEN v_stores[1 + i % array_length(v_stores, 1)] ELSE v_main END;
            v_doc := pg_temp.demo_grn(plan.zid, v_buyer, v_date, v_wh,
                                      v_suppliers[1 + (i * 2) % array_length(v_suppliers, 1)],
                                      'Restocking order', 6 + i % 5, v_status);
            IF v_status = 'Confirmed' THEN
                v_restocks := v_restocks || v_doc;
            END IF;
        END LOOP;

        -- c. Sales: each customer buys from two stores
        v_invoices := ARRAY[]::text[];
        v_span := plan.history_days - 10;
        FOR i IN 1 .. plan.invoices LOOP
            v_c := (i * 7) % array_length(v_customers, 1);
            v_party := v_customers[v_c + 1];
            v_wh := v_stores[1 + (v_c + (i / array_length(v_customers, 1)) % 2) % array_length(v_stores, 1)];
            v_date := v_today - v_span + i * v_span / plan.invoices;
            v_items := ARRAY[]::text[];
            v_qtys := ARRAY[]::int[];
            FOR j IN 1 .. LEAST(1 + i % 4, array_length(v_products, 1)) LOOP
                v_items := v_items || v_products[1 + (i * 5 + j) % array_length(v_products, 1)];
                v_qtys := v_qtys || (1 + (i + j * 2) % 4);
            END LOOP;
            v_status := CASE WHEN i > plan.invoices - plan.open_invoices THEN 'Open' ELSE 'Confirmed' END;
            v_doc := pg_temp.demo_sale(plan.zid, pg_temp.demo_user(plan.zid, 'Sales', v_wh, plan.admin_user),
                                       v_date, v_wh, v_party, 'Sales', v_items, v_qtys,
                                       CASE WHEN i % 3 = 0 THEN 'PO-' || to_char(v_date, 'YYMMDD') || '-' || i END,
                                       (ARRAY['Counter sale', 'Delivered to site', 'Customer pick-up',
                                              'Delivered by van'])[1 + i % 4],
                                       v_status);
            IF v_status = 'Confirmed' THEN
                v_invoices := v_invoices || v_doc;
            END IF;
        END LOOP;

        -- d. Sales returns: one unit of an invoice's first line, three days later
        FOR i IN 1 .. plan.sales_returns LOOP
            v_doc := v_invoices[1 + i * (array_length(v_invoices, 1) - 1) / (plan.sales_returns + 1)];
            SELECT h.xdate, h.xwh, h.xcus, d.xitem INTO v_date, v_wh, v_party, v_item
              FROM salesheader h
              JOIN salesdetail d ON d.zid = h.zid AND d.xinvoicenumber = h.xinvoicenumber AND d.xrow = 1
             WHERE h.zid = plan.zid AND h.xinvoicenumber = v_doc;
            PERFORM pg_temp.demo_sale(plan.zid, pg_temp.demo_user(plan.zid, 'Sales', v_wh, plan.admin_user),
                                      LEAST(v_date + 3, v_today), v_wh, v_party, 'Sales Return',
                                      ARRAY[v_item], ARRAY[1], v_doc,
                                      (ARRAY['Returned: defective item', 'Returned: wrong size',
                                             'Returned: surplus after project'])[1 + i % 3],
                                      CASE WHEN i = plan.sales_returns THEN 'Open' ELSE 'Confirmed' END);
        END LOOP;

        --    Purchase returns, against restocking GRNs
        FOR i IN 1 .. plan.purchase_returns LOOP
            PERFORM pg_temp.demo_purchase_return(
                plan.zid, v_buyer,
                v_restocks[1 + i * (array_length(v_restocks, 1) - 1) / (plan.purchase_returns + 1)],
                1 + i % 2,
                (ARRAY['Damaged in transit', 'Short expiry / wrong model'])[1 + i % 2],
                CASE WHEN i = plan.purchase_returns THEN 'Open' ELSE 'Confirmed' END);
        END LOOP;

        -- e. Payments: 40-84 % of what is owed per supplier and store
        FOR r IN
            SELECT y.*, row_number() OVER (ORDER BY y.pay_date, y.xcus, y.xwh) AS seq, count(*) OVER () AS total
              FROM (SELECT cf.xcus, cf.xwh, -SUM(cf.xprime * cf.xsign) AS owed, MAX(p.xgtype) AS grp,
                           row_number() OVER (ORDER BY cf.xcus, cf.xwh) AS k,
                           LEAST(MAX(cf.xdate) + 7 + (row_number() OVER (ORDER BY cf.xcus, cf.xwh))::int % 10,
                                 v_today) AS pay_date
                      FROM cash_flows cf JOIN party p ON p.zid = cf.zid AND p.xcus = cf.xcus
                     WHERE cf.zid = plan.zid AND cf.xtype = 'Supplier'
                     GROUP BY cf.xcus, cf.xwh) y
             WHERE y.owed > 0
             ORDER BY seq
        LOOP
            v_amount := LEAST(round(r.owed * (40 + (r.k * 17) % 45) / 100.0, -2), r.owed);
            PERFORM pg_temp.demo_payment(plan.zid, v_accounts, r.pay_date, 'Payment', r.xcus, r.xwh, v_amount,
                                         CASE WHEN r.grp = 'Import' THEN 'TT-' ELSE 'CHQ-' END,
                                         'Part payment against bills',
                                         CASE WHEN r.seq > r.total - plan.open_payments THEN 'Open' ELSE 'Confirmed' END);
        END LOOP;

        --    Collections: 50-100 % of what is due per customer and store; walk-in pays in full
        FOR r IN
            SELECT y.*, row_number() OVER (ORDER BY y.col_date, y.xcus, y.xwh) AS seq, count(*) OVER () AS total
              FROM (SELECT cf.xcus, cf.xwh, SUM(cf.xprime * cf.xsign) AS due, MAX(p.xgtype) AS grp,
                           row_number() OVER (ORDER BY cf.xcus, cf.xwh) AS k,
                           LEAST(MAX(cf.xdate) + 3 + (row_number() OVER (ORDER BY cf.xcus, cf.xwh))::int % 8,
                                 v_today) AS col_date
                      FROM cash_flows cf JOIN party p ON p.zid = cf.zid AND p.xcus = cf.xcus
                     WHERE cf.zid = plan.zid AND cf.xtype = 'Customer'
                     GROUP BY cf.xcus, cf.xwh) y
             WHERE y.due > 0
             ORDER BY seq
        LOOP
            v_amount := CASE WHEN r.grp = 'Walk-in' THEN r.due
                             ELSE LEAST(round(r.due * (50 + (r.k * 13) % 51) / 100.0, -2), r.due) END;
            PERFORM pg_temp.demo_payment(plan.zid, v_accounts, r.col_date, 'Collection', r.xcus, r.xwh, v_amount,
                                         CASE WHEN r.grp = 'Walk-in' THEN NULL
                                              WHEN r.k % 2 = 0 THEN 'BKASH-' ELSE 'MR-' END,
                                         CASE WHEN r.grp = 'Walk-in' THEN 'Cash received at counter'
                                              ELSE 'Received against invoices' END,
                                         CASE WHEN r.seq > r.total - plan.open_collections THEN 'Open' ELSE 'Confirmed' END);
        END LOOP;

        -- f. Adjustments, on the n-th supplier/customer and store that has business
        FOR r IN
            SELECT * FROM (VALUES
                (1, 'Supplier', 'Credit', 1500, 40, 'Confirmed', 'Rate difference allowed by supplier'),
                (2, 'Supplier', 'Debit',   800, 25, 'Confirmed', 'Transport cost charged by supplier'),
                (3, 'Customer', 'Credit', 2000, 20, 'Confirmed', 'Special discount on bulk order'),
                (4, 'Customer', 'Debit',   650, 12, 'Confirmed', 'Delivery charge billed to customer'),
                (5, 'Customer', 'Credit',  500,  1, 'Open',      'Price correction awaiting approval')
            ) AS a(n, party_type, adj_type, amount, days_ago, status, note)
            ORDER BY days_ago DESC
        LOOP
            SELECT xcus, xwh INTO v_party, v_wh
              FROM (SELECT xcus, xwh, row_number() OVER (ORDER BY xcus, xwh) AS rn, count(*) OVER () AS cnt
                      FROM (SELECT DISTINCT xcus, xwh FROM cash_flows
                             WHERE zid = plan.zid AND xtype = r.party_type
                               AND xtypetrn IN ('Purchase', 'Sales')) pairs) x
             WHERE rn = 1 + (r.n * 3) % cnt;
            PERFORM pg_temp.demo_adjustment(plan.zid, v_accounts, v_today - r.days_ago, r.party_type, r.adj_type,
                                            v_party, v_wh, r.amount, r.note, r.status);
        END LOOP;
    END LOOP;
END
$demo$;


-- -----------------------------------------------------------------------------
-- 9. Stock check. stockcheckview is a table (not a view), so it holds a snapshot of
--    the stock per store, taken from the demo stock movements above.
-- -----------------------------------------------------------------------------
INSERT INTO stockcheckview (zid, xitem, xwh, xinhand, xavail, xdesc, xgitem, xlong, xunit, xminqty, xmaxqty, zorg)
SELECT i.zid, i.xitem, i.xwh, SUM(i.xqty * i.xsign), SUM(i.xqty * i.xsign), p.xdesc, p.xgitem, p.xlong, p.xunit,
       p.xminqty::text, p.xmaxqty::text, b.xname
  FROM inventory i
  JOIN product p ON p.zid = i.zid AND p.xitem = i.xitem
  JOIN business b ON b.zid = i.zid
 WHERE i.zid IN (20001, 20002)
 GROUP BY i.zid, i.xitem, i.xwh, p.xdesc, p.xgitem, p.xlong, p.xunit, p.xminqty, p.xmaxqty, b.xname;


-- -----------------------------------------------------------------------------
-- 10. Checks: fail the migration rather than leave inconsistent demo data.
-- -----------------------------------------------------------------------------
DO $check$
DECLARE
    v_bad text;
BEGIN
    SELECT string_agg(zid || '/' || xwh || '/' || xitem, ', ') INTO v_bad
      FROM stockcheckview WHERE zid IN (20001, 20002) AND xinhand < 0;
    IF v_bad IS NOT NULL THEN
        RAISE EXCEPTION 'Demo data would leave negative stock: %', v_bad;
    END IF;

    SELECT string_agg(zid || '/' || xinvoicenumber, ', ') INTO v_bad
      FROM salesheader h
     WHERE zid IN (20001, 20002) AND xstatussales = 'Confirmed'
       AND NOT EXISTS (SELECT 1 FROM cash_flows c WHERE c.zid = h.zid AND c.xgrnnum = h.xinvoicenumber);
    IF v_bad IS NOT NULL THEN
        RAISE EXCEPTION 'Confirmed demo invoices without a ledger entry: %', v_bad;
    END IF;
END
$check$;


-- -----------------------------------------------------------------------------
-- 11. Drop the helpers
-- -----------------------------------------------------------------------------
DROP FUNCTION pg_temp.demo_adjustment(int, text, date, text, text, text, text, numeric, text, text);
DROP FUNCTION pg_temp.demo_payment(int, text, date, text, text, text, numeric, text, text, text);
DROP FUNCTION pg_temp.demo_purchase_return(int, text, text, int, text, text);
DROP FUNCTION pg_temp.demo_sale(int, text, date, text, text, text, text[], int[], text, text, text);
DROP FUNCTION pg_temp.demo_grn(int, text, date, text, text, text, int, text);
DROP FUNCTION pg_temp.demo_ledger(int, text, timestamp, text, text, date, numeric, text, int, text, date, text, text, text);
DROP FUNCTION pg_temp.demo_stock(int, text, timestamp, text, int, text, text, date, numeric, numeric, int, text, int);
DROP FUNCTION pg_temp.demo_user(int, text, text, text);
DROP FUNCTION pg_temp.demo_time(date, text);
DROP FUNCTION pg_temp.demo_next_no(text, text, text, int);
DROP TABLE pg_temp.demo_counter;
