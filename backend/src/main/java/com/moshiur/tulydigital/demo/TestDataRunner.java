package com.moshiur.tulydigital.demo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Profiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** Seeds a small, repeatable dataset for client demonstrations. */
@Component
@Profile("test")
public class TestDataRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(TestDataRunner.class);

    private static final int DEMO_ZID = 9001;
    private static final String ADMIN_EMAIL = "admin";
    private static final String USER_EMAIL = "user";
    private static final String[] DEMO_STORES = { "MAIN", "DEPOT", "RETAIL" };

    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final AtomicLong batchSequence = new AtomicLong();
    private final Random random = new Random();
    private final long intervalMs;
    private final String datasourceUrl;
    private ScheduledExecutorService scheduler;

    public TestDataRunner(JdbcTemplate jdbcTemplate,
                          @Value("${demo.seed.interval-ms:20000}") long intervalMs,
                          @Value("${spring.datasource.url}") String datasourceUrl) {
        this.jdbcTemplate = jdbcTemplate;
        this.intervalMs = intervalMs;
        this.datasourceUrl = datasourceUrl;
    }



    @Override
    public void run(String... args) {
        verifyTestDatabase();
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = today.withDayOfMonth(1);
        LocalDateTime now = LocalDateTime.now();

        seedBusiness(now);
        seedUsers(now);
        seedEmployees(now);
        seedStores(now);
        seedParties(now);
        seedProducts(now, today);
        seedReceiveEntries(now, firstOfMonth, today);
        seedScheduledTransactions(today, now);

        if (intervalMs > 0) {
            scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "test-demo-data-scheduler");
                thread.setDaemon(true);
                return thread;
            });
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    LocalDateTime scheduledAt = LocalDateTime.now();
                    seedScheduledTransactions(scheduledAt.toLocalDate(), scheduledAt);
                } catch (RuntimeException exception) {
                    log.warn("Unable to insert scheduled test data: {}", exception.toString());
                }
            }, intervalMs, intervalMs, TimeUnit.MILLISECONDS);
        }

        log.info("Test demo data ready for business {} on {}", DEMO_ZID, today);
        log.info("Demo users: admin/admin and user/user");
    }

    private void verifyTestDatabase() {
        Matcher databaseMatcher = Pattern.compile("jdbc:postgresql://[^/]+/([^?]+)").matcher(datasourceUrl);
        if (!databaseMatcher.find() || !"test".equalsIgnoreCase(databaseMatcher.group(1))) {
            throw new IllegalStateException(
                    "TestDataRunner is active, but spring.datasource.url is not the test database: " + datasourceUrl);
        }
    }

    private void seedBusiness(LocalDateTime now) {
        jdbcTemplate.update("""
                INSERT INTO business (zid, xname, xmadd, xphone, xcontactphone, zauserid, ztime)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (zid) DO UPDATE SET
                    xname = EXCLUDED.xname,
                    xmadd = EXCLUDED.xmadd,
                    xphone = EXCLUDED.xphone,
                    xcontactphone = EXCLUDED.xcontactphone
                """, DEMO_ZID, "Tuly Demo Trading", "Jamalpur, Bangladesh", "0981-000000",
                "01700000000", ADMIN_EMAIL, now);
    }

    private void seedUsers(LocalDateTime now) {
        jdbcTemplate.update("DELETE FROM users WHERE zemail IN (?, ?) AND zid <> ?",
                ADMIN_EMAIL, USER_EMAIL, DEMO_ZID);
        upsertUser(ADMIN_EMAIL, "admin", "ADMIN", "Administrator", "Admin user", now);
        upsertUser(USER_EMAIL, "user", "USER", "Demo User", "Purchasing officer", now);
    }

    private void upsertUser(String email, String password, String staff, String name,
                            String designation, LocalDateTime now) {
        jdbcTemplate.update("""
                INSERT INTO users (ztime, zauserid, zid, zemail, xpassword, zactive, xwh, xstaff, roleid)
                VALUES (?, ?, ?, ?, ?, '1', 'MAIN', ?, ?)
                ON CONFLICT (zid, zemail) DO UPDATE SET
                    xpassword = EXCLUDED.xpassword,
                    zactive = '1',
                    xwh = EXCLUDED.xwh,
                    xstaff = EXCLUDED.xstaff,
                    roleid = EXCLUDED.roleid
                """, now, ADMIN_EMAIL, DEMO_ZID, email, passwordEncoder.encode(password), staff,
                "ADMIN".equals(staff) ? 1L : 2L);

        jdbcTemplate.update("""
                INSERT INTO employee (ztime, zauserid, zid, xstaff, xname, xdeptname, xdesignation, xmobile, is_active)
                VALUES (?, ?, ?, ?, ?, 'Operations', ?, ?, true)
                ON CONFLICT (zid, xstaff) DO UPDATE SET
                    xname = EXCLUDED.xname,
                    xdeptname = EXCLUDED.xdeptname,
                    xdesignation = EXCLUDED.xdesignation,
                    xmobile = EXCLUDED.xmobile,
                    is_active = true
                """, now, ADMIN_EMAIL, DEMO_ZID, staff, name, designation,
                "ADMIN".equals(staff) ? "01700000001" : "01700000002");
    }

    private void seedEmployees(LocalDateTime now) {
        // Keep this method as the named seed phase for readability when extending demo users.
    }

    private void seedStores(LocalDateTime now) {
        upsertCode("Store", "MAIN", "Main warehouse", now);
        upsertCode("Store", "DEPOT", "Chattogram depot", now);
        upsertCode("Store", "RETAIL", "Dhaka retail branch", now);
        upsertCode("Status", "Open", "Open", now);
        upsertCode("Status", "Confirmed", "Confirmed", now);
    }

    private void upsertCode(String type, String code, String label, LocalDateTime now) {
        jdbcTemplate.update("""
                INSERT INTO codes (ztime, zauserid, zid, xtype, xcode, xlong, zactive)
                VALUES (?, ?, ?, ?, ?, ?, '1')
                ON CONFLICT (zid, xcode, xtype) DO UPDATE SET
                    xlong = EXCLUDED.xlong,
                    zactive = '1'
                """, now, ADMIN_EMAIL, DEMO_ZID, type, code, label);
    }

    private void seedParties(LocalDateTime now) {
        upsertParty("SUP-001", "Chattogram Steel Traders", "Raw materials", now);
        upsertParty("SUP-002", "Bengal Packaging Co.", "Consumables", now);
        upsertParty("CUS-001", "Demo Retail Customer", "Customer", now);
    }

    private void upsertParty(String code, String name, String group, LocalDateTime now) {
        String type = code.startsWith("SUP") ? "Supplier" : "Customer";
        jdbcTemplate.update("""
                INSERT INTO party (ztime, zauserid, zid, xcus, xorg, xgtype, xtype, xmadd, xphone)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (zid, xcus) DO UPDATE SET
                    xorg = EXCLUDED.xorg,
                    xgtype = EXCLUDED.xgtype,
                    xtype = EXCLUDED.xtype,
                    xmadd = EXCLUDED.xmadd,
                    xphone = EXCLUDED.xphone
                """, now, ADMIN_EMAIL, DEMO_ZID, code, name, group, type,
                "Demo business address", "01700000010");
    }

    private void seedProducts(LocalDateTime now, LocalDate today) {
        upsertProduct("ITEM-001", "Industrial fastener set", "PCS", new BigDecimal("125.00"), now, today);
        upsertProduct("ITEM-002", "Protective packaging roll", "ROLL", new BigDecimal("850.00"), now, today);
        upsertProduct("ITEM-003", "Workshop safety gloves", "PAIR", new BigDecimal("180.00"), now, today);
    }

    private void upsertProduct(String code, String description, String unit, BigDecimal rate,
                               LocalDateTime now, LocalDate today) {
        jdbcTemplate.update("""
                INSERT INTO product (ztime, zauserid, zid, xitem, xdesc, xunit, xunitpur, xrate, xcfpur, zactive, xdateeff)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1, '1', ?)
                ON CONFLICT (zid, xitem) DO UPDATE SET
                    xdesc = EXCLUDED.xdesc,
                    xunit = EXCLUDED.xunit,
                    xunitpur = EXCLUDED.xunitpur,
                    xrate = EXCLUDED.xrate,
                    xcfpur = EXCLUDED.xcfpur,
                    zactive = '1',
                    xdateeff = EXCLUDED.xdateeff
                """, now, ADMIN_EMAIL, DEMO_ZID, code, description, unit, unit, rate, today);
    }

    private void seedReceiveEntries(LocalDateTime now, LocalDate firstOfMonth, LocalDate today) {
        jdbcTemplate.update("DELETE FROM cash_flows WHERE zid = ? AND xvoucher LIKE 'DEMO-%'", DEMO_ZID);
        jdbcTemplate.update("DELETE FROM receivedetail WHERE zid = ? AND xgrnnum LIKE 'DEMO-%'", DEMO_ZID);
        jdbcTemplate.update("DELETE FROM receiveheader WHERE zid = ? AND xgrnnum LIKE 'DEMO-%'", DEMO_ZID);

        insertReceive("DEMO-" + today.getYear() + "-001", firstOfMonth.plusDays(2), "SUP-001",
                "Confirmed", "MAIN", "Steel quotation 001", now,
                new String[] { "ITEM-001", "ITEM-003" },
                new BigDecimal[] { new BigDecimal("120"), new BigDecimal("80") },
                new BigDecimal[] { new BigDecimal("125"), new BigDecimal("180") });
        insertReceive("DEMO-" + today.getYear() + "-002", firstOfMonth.plusDays(7), "SUP-002",
            "Confirmed", "DEPOT", "Packaging order 002", now,
                new String[] { "ITEM-002" },
                new BigDecimal[] { new BigDecimal("35") },
                new BigDecimal[] { new BigDecimal("850") });
        insertReceive("DEMO-" + today.getYear() + "-003", today.minusDays(1), "SUP-001",
            "Confirmed", "RETAIL", "Retail replenishment", now,
                new String[] { "ITEM-001", "ITEM-002" },
                new BigDecimal[] { new BigDecimal("40"), new BigDecimal("12") },
                new BigDecimal[] { new BigDecimal("125"), new BigDecimal("850") });
    }

    private void insertReceive(String number, LocalDate date, String supplier, String status,
                               String warehouse, String reference, LocalDateTime now, String[] items,
                               BigDecimal[] quantities, BigDecimal[] rates) {
        jdbcTemplate.update("""
                INSERT INTO receiveheader (ztime, zauserid, zid, xgrnnum, xdate, xstatusgrn, xstatusap, xref, xnote, xwh, xcus, xdiscamt)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Demo purchase entry', ?, ?, 0)
                """, now, ADMIN_EMAIL, DEMO_ZID, number, date, status,
                "Confirmed".equals(status) ? "Confirmed" : "Open", reference, warehouse, supplier);

        BigDecimal total = BigDecimal.ZERO;
        for (int index = 0; index < items.length; index++) {
            BigDecimal amount = quantities[index].multiply(rates[index]);
            total = total.add(amount);
            jdbcTemplate.update("""
                    INSERT INTO receivedetail (ztime, zauserid, zid, xgrnnum, xrow, xitem, xqtygrn, xrate, xrategrn, xlineamt)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, now, ADMIN_EMAIL, DEMO_ZID, number, index + 1, items[index],
                    quantities[index], rates[index], rates[index], amount);
        }

        if ("Confirmed".equals(status)) {
            insertCashFlow(number, supplier, date, total, "Payable from Purchase", -1,
                    "Supplier", "Purchase", warehouse, number, now);
        }
    }

    private void seedScheduledTransactions(LocalDate date, LocalDateTime timestamp) {
        String suffix = uniqueSuffix();
        String user = USER_EMAIL;

        insertSales("DEMO-S-" + suffix, date, timestamp, user, randomStore());
        insertPayment("DEMO-P-" + suffix, date, timestamp, user, "Payment", "SUP-001", randomStore());
        insertPayment("DEMO-C-" + suffix, date, timestamp, user, "Collection", "CUS-001", randomStore());
        insertReturn("DEMO-R-" + suffix, date, timestamp, user, randomStore());
        insertAdjustment("DEMO-A-" + suffix, date, timestamp, user, randomStore());
    }

    /**
     * Builds a suffix that is unique per call, per JVM run, and across restarts.
     * currentTimeMillis() guarantees uniqueness across restarts (unlike an in-memory
     * counter alone, which resets to 0 every time the app starts while old rows remain
     * in the database). The atomic sequence and a random tail guard against
     * same-millisecond collisions within a single run.
     */
    private String uniqueSuffix() {
        long sequence = batchSequence.incrementAndGet();
        int randomTail = 100000 + random.nextInt(900000); // 6-digit random tail
        return System.currentTimeMillis() + "-" + sequence + "-" + randomTail;
    }

    private String randomStore() {
        return DEMO_STORES[random.nextInt(DEMO_STORES.length)];
    }

    private void insertSales(String invoice, LocalDate date, LocalDateTime timestamp, String user,
                             String warehouse) {
        jdbcTemplate.update("""
                INSERT INTO salesheader (ztime, zauserid, zid, xinvoicenumber, xdate, xstatussales,
                    xstatusap, xref, xnote, xwh, xcus, xdiscamt, xtype)
                VALUES (?, ?, ?, ?, ?, 'Confirmed', 'Confirmed', 'Demo scheduled sale',
                    'Scheduled demo sales entry', ?, 'CUS-001', 0, 'Cash')
                """, timestamp, user, DEMO_ZID, invoice, date, warehouse);
        jdbcTemplate.update("""
                INSERT INTO salesdetail (ztime, zauserid, zid, xinvoicenumber, xrow, xitem, xqty, xrate, xlineamt)
                VALUES (?, ?, ?, ?, 1, 'ITEM-001', 6, 125, 750)
                """, timestamp, user, DEMO_ZID, invoice);
            insertCashFlow(invoice, "CUS-001", date, new BigDecimal("750"), "Receivable from Sales", 1,
                "Customer", "Sales", warehouse, invoice, timestamp);
    }

            private void insertReturn(String number, LocalDate date, LocalDateTime timestamp, String user,
                          String warehouse) {
        jdbcTemplate.update("""
                INSERT INTO returnheader (ztime, zauserid, zid, xtrnxnum, xdate, xstatus,
                    xstatusap, xref, xnote, xwh, xcus, xgrnnum)
                VALUES (?, ?, ?, ?, ?, 'Confirmed', 'Confirmed', 'Demo scheduled return',
                    'Scheduled demo return entry', ?, 'SUP-001', NULL)
                """, timestamp, user, DEMO_ZID, number, date, warehouse);
        jdbcTemplate.update("""
                INSERT INTO returndetail (ztime, zauserid, zid, xtrnxnum, xrow, xitem, xqty, xrate, xlineamt)
                VALUES (?, ?, ?, ?, 1, 'ITEM-003', 2, 180, 360)
                """, timestamp, user, DEMO_ZID, number);
            insertCashFlow(number, "SUP-001", date, new BigDecimal("360"), "Receivable from Purchase Return", 1,
                "Supplier", "Purchase Return", warehouse, number, timestamp);
    }

    private void insertPayment(String number, LocalDate date, LocalDateTime timestamp, String user,
                               String type, String party, String warehouse) {
        BigDecimal amount = "Payment".equals(type) ? new BigDecimal("1000") : new BigDecimal("750");
        jdbcTemplate.update("""
                INSERT INTO paymentandcollection (ztime, zauserid, zid, xtrnnumber, xdate, xstatus,
                    xstatusap, xref, xnote, xwh, xcus, xdiscamt, xtype, xlineamt)
                VALUES (?, ?, ?, ?, ?, 'Confirmed', 'Confirmed', ?, ?, ?, ?, 0, ?, ?)
                """, timestamp, user, DEMO_ZID, number, date, "Scheduled demo " + type.toLowerCase(),
                "Scheduled demo " + type.toLowerCase() + " entry", warehouse, party, type, amount);
        insertCashFlow(number, party, date, amount, type + " from demo", 1,
                "Payment".equals(type) ? "Supplier" : "Customer", type, warehouse, number, timestamp);
    }

            private void insertAdjustment(String number, LocalDate date, LocalDateTime timestamp, String user,
                          String warehouse) {
        jdbcTemplate.update("""
                INSERT INTO adjustment (ztime, zauserid, zid, xtrnnumber, xdate, xstatus,
                    xstatusap, xref, xnote, xwh, xcus, xdiscamt, xtype, xlineamt, xadjtype)
                VALUES (?, ?, ?, ?, ?, 'Confirmed', 'Confirmed', 'Demo scheduled adjustment',
                    'Scheduled demo adjustment', ?, 'SUP-002', 0, 'Supplier', 250, 'Debit')
                """, timestamp, user, DEMO_ZID, number, date, warehouse);
            insertCashFlow(number, "SUP-002", date, new BigDecimal("250"), "Supplier Debit Adjustment", 1,
                "Supplier", "Adjustment", warehouse, number, timestamp);
    }

            private void insertCashFlow(String voucher, String party, LocalDate date, BigDecimal amount,
                        String note, int sign, String partyType, String transactionType,
                        String warehouse, String transactionNumber, LocalDateTime timestamp) {
            jdbcTemplate.update("""
                INSERT INTO cash_flows (ztime, zauserid, zid, xvoucher, xcus, xdate, xprime, xnote,
                    xsign, xbalprime, xwh, xdatedue, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'BDT', 1, ?)
                """, timestamp, USER_EMAIL, DEMO_ZID, voucher, party, date, amount, note, sign, amount,
                warehouse, date, partyType, transactionType, transactionNumber, amount);
            }

    @PreDestroy
    public void stopScheduler() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}