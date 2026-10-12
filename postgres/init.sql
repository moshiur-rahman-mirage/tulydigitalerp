--
-- PostgreSQL database dump
--

-- Dumped from database version 17.4
-- Dumped by pg_dump version 17.2

-- Started on 2025-08-31 14:31:31

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: adjustment_confirm(integer, character varying, character varying); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.adjustment_confirm(IN v_zid integer, IN v_user character varying, IN v_adjnum character varying)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_dategl DATE := CURRENT_DATE;
    V_invnum VARCHAR(50);
    V_wh VARCHAR(50);
    V_sup VARCHAR(50);
    V_totamt DECIMAL(20, 2) := 0;
    V_discamt DECIMAL(20, 2) := 0;
    v_xtype VARCHAR(50); -- Supplier/Customer
    v_adjtype VARCHAR(50); -- Debit/Credit
BEGIN
    RAISE NOTICE 'Starting procedure for adjustment: %', v_adjnum;

    -- Fetch transaction type (Supplier/Customer) and adjustment type (Debit/Credit)
    SELECT xtype, xadjtype INTO v_xtype, v_adjtype
    FROM adjustment 
    WHERE zid = v_zid AND xtrnnumber = v_adjnum;

    RAISE NOTICE 'Fetched adjustment type: %, adjustment subtype: %', v_xtype, v_adjtype;

    -- Check if the adjustment is already confirmed
    IF EXISTS (
        SELECT 1 FROM adjustment 
        WHERE zid = v_zid AND xtrnnumber = v_adjnum AND xstatusap = 'Confirmed'
    ) THEN
        RAISE NOTICE 'Adjustment % is already confirmed. Exiting procedure.', v_adjnum;
        RETURN; -- Exit if already confirmed
    END IF;

    -- Fetch required data from adjustment
    SELECT COALESCE(xref, ''), xcus, COALESCE(xwh, ''), 
           COALESCE(xdiscamt, 0), xlineamt
    INTO V_invnum, V_sup, V_wh, V_discamt, V_totamt
    FROM adjustment
    WHERE zid = v_zid AND xtrnnumber = v_adjnum;

    RAISE NOTICE 'Fetched data: Invoice Num = %, Supplier/Customer = %, Warehouse = %, Discount Amt = %, Total Amt = %', 
                 V_invnum, V_sup, V_wh, V_discamt, V_totamt;

    -- Generate invoice number if necessary
    IF V_invnum = '' OR EXISTS (
        SELECT 1 FROM cash_flows WHERE zid = v_zid AND xvoucher = V_invnum
    ) THEN
        V_invnum := (CASE WHEN COALESCE(V_invnum, '') = '' THEN '' ELSE V_invnum || '-' END) || v_adjnum;
        RAISE NOTICE 'Generated new invoice number: %', V_invnum;
    END IF;

    -- Set V_invnum to v_adjnum if still empty
    IF V_invnum = '' THEN
        V_invnum := v_adjnum;
        RAISE NOTICE 'Invoice number set to adjustment number: %', V_invnum;
    END IF;

    -- Process based on transaction type (Supplier/Customer) and adjustment type (Debit/Credit)
    IF V_totamt > 0 THEN
        RAISE NOTICE 'Processing adjustment with total amount: %', V_totamt;

        IF v_xtype = 'Supplier' THEN
            RAISE NOTICE 'Processing Supplier adjustment.';

            IF v_adjtype = 'Debit' THEN
                -- Supplier Debit Adjustment (Increase amount owed to supplier)
                RAISE NOTICE 'Processing Supplier Debit Adjustment.';
                INSERT INTO cash_flows (
                    ztime, zid, zauserid, xvoucher, xcus, xdate, 
                    xprime, xnote, xsign, xbalprime, 
                    xwh, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase
                )
                VALUES (
                    NOW(), v_zid, v_user, V_invnum, V_sup, V_dategl, 
                    V_totamt, 'Supplier Debit Adjustment', 1, V_totamt, 
                    V_wh, 'Supplier', 'Adjustment', v_adjnum, 'BDT', 1, V_totamt
                );
                RAISE NOTICE 'Inserted Supplier Debit Adjustment into cash_flows.';

            ELSIF v_adjtype = 'Credit' THEN
                -- Supplier Credit Adjustment (Decrease amount owed to supplier)
                RAISE NOTICE 'Processing Supplier Credit Adjustment.';
                INSERT INTO cash_flows (
                    ztime, zid, zauserid, xvoucher, xcus, xdate, 
                    xprime, xnote, xsign, xbalprime, 
                    xwh, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase
                )
                VALUES (
                    NOW(), v_zid, v_user, V_invnum, V_sup, V_dategl, 
                    V_totamt, 'Supplier Credit Adjustment', -1, V_totamt, 
                    V_wh, 'Supplier', 'Adjustment', v_adjnum, 'BDT', 1, V_totamt
                );
                RAISE NOTICE 'Inserted Supplier Credit Adjustment into cash_flows.';
            END IF;

        ELSIF v_xtype = 'Customer' THEN
            RAISE NOTICE 'Processing Customer adjustment.';

            IF v_adjtype = 'Debit' THEN
                -- Customer Debit Adjustment (Increase amount owed by customer)
                RAISE NOTICE 'Processing Customer Debit Adjustment.';
                INSERT INTO cash_flows (
                    ztime, zid, zauserid, xvoucher, xcus, xdate, 
                    xprime, xnote, xsign, xbalprime, 
                    xwh, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase
                )
                VALUES (
                    NOW(), v_zid, v_user, V_invnum, V_sup, V_dategl, 
                    V_totamt, 'Customer Debit Adjustment', 1, V_totamt, 
                    V_wh, 'Customer', 'Adjustment', v_adjnum, 'BDT', 1, V_totamt
                );
                RAISE NOTICE 'Inserted Customer Debit Adjustment into cash_flows.';

            ELSIF v_adjtype = 'Credit' THEN
                -- Customer Credit Adjustment (Decrease amount owed by customer)
                RAISE NOTICE 'Processing Customer Credit Adjustment.';
                INSERT INTO cash_flows (
                    ztime, zid, zauserid, xvoucher, xcus, xdate, 
                    xprime, xnote, xsign, xbalprime, 
                    xwh, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase
                )
                VALUES (
                    NOW(), v_zid, v_user, V_invnum, V_sup, V_dategl, 
                    V_totamt, 'Customer Credit Adjustment', -1, V_totamt, 
                    V_wh, 'Customer', 'Adjustment', v_adjnum, 'BDT', 1, V_totamt
                );
                RAISE NOTICE 'Inserted Customer Credit Adjustment into cash_flows.';
            END IF;
        END IF;

        -- Update adjustment status to confirmed
        UPDATE adjustment
        SET xstatusap = 'Confirmed', xstatus = 'Confirmed'
        WHERE zid = v_zid AND xtrnnumber = v_adjnum;
        RAISE NOTICE 'Updated adjustment status to Confirmed for adjustment: %', v_adjnum;

    ELSE
        RAISE NOTICE 'Total amount is not greater than 0. Skipping adjustment processing.';
    END IF;

    RAISE NOTICE 'Procedure completed for adjustment: %', v_adjnum;
END;
$$;


--
-- Name: generate_transaction_number(text, text, text, integer); Type: FUNCTION; Schema: public
--

CREATE FUNCTION public.generate_transaction_number(table_name text, column_name text, prefix text, length integer) RETURNS text
    LANGUAGE plpgsql
    AS $_$
DECLARE
    latest_value TEXT;
    numeric_part TEXT;
    next_value INT;
    formatted_number TEXT;
    transaction_number TEXT;
BEGIN
    -- Fetch the latest matching value
    EXECUTE FORMAT(
        'SELECT %I FROM %I WHERE %I LIKE $1 ORDER BY %I DESC LIMIT 1',
        column_name, table_name, column_name, column_name
    )
    INTO latest_value
    USING prefix || '%';

    -- Initialize next_value
    next_value := 1;

    IF latest_value IS NOT NULL THEN
        -- Extract numeric part from the latest value
        numeric_part := (REGEXP_MATCHES(latest_value, '\d+$'))[1];

        IF numeric_part IS NOT NULL THEN
            next_value := numeric_part::INT + 1;
        END IF;
    END IF;

    -- Format the new transaction number
    formatted_number := LPAD(next_value::TEXT, length, '0');
    transaction_number := UPPER(prefix) || formatted_number;

    RETURN transaction_number;
END;
$_$;


--
-- Name: payment_collection_confirm(integer, character varying, character varying); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.payment_collection_confirm(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_datedue DATE;
    V_dategl DATE := CURRENT_DATE;
    V_invnum VARCHAR(50);
    V_wh VARCHAR(50);
    V_ordernum VARCHAR(50);
    V_sup VARCHAR(50);
    V_type VARCHAR(50);
    V_totamt DECIMAL(20, 2) := 0;
    V_otheramt DECIMAL(20, 2) := 0;
    V_discamt DECIMAL(20, 2) := 0;
    V_maturity INT;
    V_grndate DATE;
    V_voucherno VARCHAR(50);
    v_trntype VARCHAR(50);
BEGIN
    -- Fetch transaction type
    SELECT xtype INTO v_trntype 
    FROM paymentandcollection 
    WHERE zid = v_zid AND xtrnnumber = v_grnnum;

    IF v_trntype = 'Payment' THEN
        -- Check if the GRN is already confirmed
        IF EXISTS (
            SELECT 1 FROM paymentandcollection 
            WHERE zid = v_zid AND xtrnnumber = v_grnnum AND xstatusap = 'Confirmed'
        ) THEN
            RETURN;
        END IF;

        -- Fetch required data from paymentandcollection
        SELECT COALESCE(xref, ''), xcus, xdate,   
               COALESCE(xwh, ''), 
               COALESCE(xdiscamt, 0), 
               xdate, xlineamt
        INTO V_invnum, V_sup, V_grndate,   
             V_wh, V_discamt, 
             V_grndate, V_totamt
        FROM paymentandcollection
        WHERE zid = v_zid AND xtrnnumber = v_grnnum;

        -- Calculate due date
        V_datedue := V_grndate;

        -- Generate invoice number if necessary
        IF V_invnum = '' OR EXISTS (
            SELECT 1 FROM cash_flows WHERE zid = v_zid AND xvoucher = V_invnum
        ) THEN
            V_invnum := (CASE WHEN COALESCE(V_invnum, '') = '' THEN '' ELSE V_invnum || '-' END) || v_grnnum;
        END IF;

        -- Set V_invnum to v_grnnum if still empty
        IF V_invnum = '' THEN
            V_invnum := v_grnnum;
        END IF;

        -- Insert into cash_flows if total amount is positive
        IF V_totamt > 0 THEN
            INSERT INTO cash_flows (
                ztime, zid, zauserid, xvoucher, xcus, xdate, 
                xprime, xnote, xsign, xbalprime, 
                xwh, xdatedue,  xtypetrn,  
                xgrnnum, xcur, xexch, xbase,xtype
            )
            VALUES (
                NOW(), v_zid, v_user, V_invnum, V_sup, V_dategl, 
                V_totamt, 'Payment for Purchase', 1, V_totamt, 
                V_wh, V_datedue,  'Purchase',  
                v_grnnum, 'BDT', 1, V_totamt,'Supplier'
            );

            UPDATE paymentandcollection
            set xstatusap = 'Confirmed',xstatus='Confirmed'
            WHERE zid = v_zid AND xtrnnumber = v_grnnum;
        END IF;
    END IF;

    IF v_trntype = 'Collection' THEN
        -- Check if the collection is already confirmed
        IF EXISTS (
            SELECT 1 FROM paymentandcollection 
            WHERE zid = v_zid AND xtrnnumber = v_grnnum AND xstatusap = 'Confirmed'
        ) THEN
            RETURN;
        END IF;

        -- Fetch required data from paymentandcollection
        SELECT xcus, xdate,   
               COALESCE(xwh, ''), 
               COALESCE(xdiscamt, 0),
               xdate, xlineamt,coalesce(xref,'')
        INTO V_sup, V_grndate,   
             V_wh, V_discamt, 
             V_grndate, V_totamt,v_invnum
        FROM paymentandcollection
        WHERE zid = v_zid AND xtrnnumber = v_grnnum;

        -- Generate invoice number if necessary
        IF V_invnum = '' OR EXISTS (
            SELECT 1 FROM cash_flows WHERE zid = v_zid AND xvoucher = V_invnum
        ) THEN
            V_invnum := (CASE WHEN COALESCE(V_invnum, '') = '' THEN '' ELSE V_invnum || '-' END) || v_grnnum;
        END IF;

        -- Set V_invnum to v_grnnum if still empty
        IF V_invnum = '' THEN
            V_invnum := v_grnnum;
        END IF;

-- call payment_collection_confirm(10000,'moshiur','COL-25000004')

        -- Insert into cash_flows if total amount is positive
        IF V_totamt > 0 THEN
            INSERT INTO cash_flows (
                ztime, zid, zauserid, xvoucher, xcus, xdate, 
                xprime, xnote, xsign, xbalprime, 
                xwh, xdatedue, xtype, xtypetrn,  
                xgrnnum, xcur, xexch, xbase
            )
            VALUES (
                NOW(), v_zid, v_user, V_invnum, V_sup, V_dategl, 
                V_totamt, 'Collection From Sales', -1, V_totamt, 
                V_wh, V_datedue, 'Customer', 'Collection',  
                v_grnnum, 'BDT', 1, V_totamt
            );

            UPDATE paymentandcollection
            SET xstatusap = 'Confirmed',xstatus='Confirmed'
            WHERE zid = v_zid AND xtrnnumber = v_grnnum;
        END IF;
    END IF;
END;
$$;


--
-- Name: receive_confirm(integer, character varying, character varying, date, character varying, integer); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.receive_confirm(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying, IN v_date date, IN v_wh character varying, IN v_trnlength integer)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_trn VARCHAR(50);
    V_row INT;
    V_item VARCHAR(50);
    V_unitpur VARCHAR(50);
    V_qtygrn DECIMAL(20,5) := 0;
    V_rate DECIMAL(20,5) := 0;
    V_lineamt DECIMAL(20,5) := 0;
    V_totqty DECIMAL(20,5) := 0;
    V_cfpur DECIMAL(20,5) := 0;
    result_cursor refcursor;
BEGIN
    -- Check if the GRN is not already confirmed
    IF EXISTS (
        SELECT 1 
        FROM receiveheader 
        WHERE zid = v_zid AND xgrnnum = v_grnnum AND COALESCE(xstatusgrn,'') <> 'Confirmed'
    ) THEN

        -- Open cursor to fetch details
        OPEN result_cursor FOR
        SELECT a.xrow, a.xitem, c.xunit, a.xqtygrn, a.xrategrn, a.xlineamt, COALESCE(c.xcfpur,0)
        FROM receivedetail a
        JOIN product c ON a.zid = c.zid AND a.xitem = c.xitem
        WHERE a.zid = v_zid AND a.xgrnnum = v_grnnum;

        FETCH result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;

        WHILE FOUND LOOP
            V_totqty := V_qtygrn * COALESCE(V_cfpur, 1);
            V_rate := ROUND((V_lineamt / V_totqty)::NUMERIC, 4);

            V_trn := generate_transaction_number('inventory', 'ximtrnnum', 'GR-', 6);

            INSERT INTO inventory (
                ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate,
                xqty, xval, xvalpost, xdocnum, xdocrow, xnote, xsign, xunit, xrate
            )
            VALUES (
                NOW(), v_user, v_zid, V_trn, V_item, v_wh, v_date,
                V_totqty, V_lineamt, 0, v_grnnum, V_row, '', 1, V_unitpur, V_rate
            );

            FETCH NEXT FROM result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;
        END LOOP;

        CLOSE result_cursor;

        UPDATE receiveheader
        SET xstatusgrn = 'Confirmed', zutime = NOW(), zuuserid = v_user
        WHERE zid = v_zid AND xgrnnum = v_grnnum;

        IF EXISTS (
            SELECT 1 
            FROM receiveheader 
            WHERE zid = v_zid AND xgrnnum = v_grnnum AND xstatusgrn = 'Confirmed' AND COALESCE(xstatusap,'Open') <> 'Confirmed'
        ) THEN
            CALL receive_to_payable(v_zid, v_user, v_grnnum);
        END IF;

    ELSE
        RAISE NOTICE 'GRN % is already confirmed.', v_grnnum;
    END IF;
END;
$$;


--
-- Name: receive_to_payable(integer, character varying, character varying); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.receive_to_payable(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_datedue DATE;
    V_dategl DATE := CURRENT_DATE;
    V_invnum VARCHAR(50);
    V_wh VARCHAR(50);
    V_ordernum VARCHAR(50);
    V_sup VARCHAR(50);
    V_type VARCHAR(50);
    V_totamt DECIMAL(20, 2) := 0;
    V_otheramt DECIMAL(20, 2) := 0;
    V_discamt DECIMAL(20, 2) := 0;
    V_maturity INT;
    V_grndate DATE;
    V_voucherno VARCHAR(50);
BEGIN
        -- Check if the GRN is already confirmed
        IF EXISTS (
            SELECT 1 FROM receiveheader 
            WHERE zid = V_zid AND xgrnnum = V_grnnum AND xstatusap = 'Confirmed'
        ) THEN
            RETURN;
        END IF;

        -- Fetch required data from pogrnheader
        SELECT COALESCE(xref, ''), xcus, xdate,   
                COALESCE(xwh, ''), 
                COALESCE(xdiscamt, 0), 
                xdate
        INTO V_invnum, V_sup, V_grndate,   
              V_wh,  V_discamt, 
              V_grndate
        FROM receiveheader
        WHERE zid = V_zid AND xgrnnum = V_grnnum;

        -- Calculate due date
        V_datedue := V_grndate ;

        -- Generate invoice number if necessary
        IF V_invnum = '' OR EXISTS (
            SELECT 1 FROM cash_flows WHERE zid = V_zid AND xvoucher = V_invnum
        ) THEN
            V_invnum := (CASE WHEN COALESCE(V_invnum, '') = '' THEN '' ELSE V_invnum || '-' END) || V_grnnum;
        END IF;

        -- Calculate total amount
        SELECT COALESCE(SUM(xlineamt), 0)
        INTO V_totamt
        FROM receivedetail
        WHERE zid = V_zid AND xgrnnum = V_grnnum;

        V_totamt := V_totamt + V_otheramt - V_discamt;

        -- Insert into arhed if total amount is positive
        IF V_totamt > 0 THEN
            INSERT INTO cash_flows (
                ztime, zid, zauserid, xvoucher, xcus, xdate, 
                xprime, xnote,  xsign, xbalprime, 
                xwh, xdatedue, xtype,  xtypetrn,  
                xgrnnum, xcur, xexch, xbase
            )
            VALUES (
                NOW(), V_zid, V_user, V_invnum, V_sup, V_dategl, 
                V_totamt, 'Payable from Purchase', -1, V_totamt, 
                V_wh, V_datedue, 'Supplier',  'Purchase',  
                V_grnnum, 'BDT', 1, V_totamt
            );

            UPDATE receiveheader
            SET xstatusap = 'Confirmed'
            WHERE zid = V_zid AND xgrnnum = V_grnnum;

        END IF;

END;
$$;


--
-- Name: return_confirm(integer, character varying, character varying, date, character varying, integer); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.return_confirm(IN v_zid integer, IN v_user character varying, IN v_returnnum character varying, IN v_date date, IN v_wh character varying, IN v_trnlength integer)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_trn VARCHAR(50);
    V_row INT;
    V_docrow INT;
    V_item VARCHAR(50);
    V_unitpur VARCHAR(50);
    V_exch DECIMAL(20,10) := 0;
    V_qtygrn DECIMAL(20,5) := 0;
    V_rate DECIMAL(20,5) := 0;
    V_lineamt DECIMAL(20,5) := 0;
    V_totqty DECIMAL(20,5) := 0;
    V_cfpur DECIMAL(20,5) := 0;
    V_batch VARCHAR(50) := '';
    V_dateexp DATE;
    V_qtyclaim DECIMAL(20,5) := 0;
    V_qtygain DECIMAL(20,5) := 0;
    V_qtybonus DECIMAL(20,2) := 0;
    v_stock DECIMAL(20,4) := 0;
    v_product_name VARCHAR(255);
    result_cursor refcursor;
BEGIN
    -- Check if the return is already confirmed
    IF EXISTS (SELECT 1 FROM returnheader WHERE zid = v_zid AND xtrnxnum = v_returnnum AND COALESCE(xstatus, '') <> 'Confirmed') THEN

        -- Open cursor to fetch details
        OPEN result_cursor FOR
        SELECT a.xrow, a.xitem, c.xunit, a.xqty, a.xrate, a.xlineamt, COALESCE(c.xcfpur, 0)
        FROM returndetail a
        JOIN product c ON a.zid = c.zid AND a.xitem = c.xitem
        WHERE a.zid = v_zid AND a.xtrnxnum = v_returnnum;

        FETCH result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;

        WHILE FOUND LOOP
            SELECT xdesc INTO v_product_name FROM product WHERE zid = v_zid AND xitem = V_item;

            SELECT COALESCE(SUM(a.xqty * a.xsign), 0)
            INTO v_stock
            FROM inventory a
            WHERE a.zid = v_zid AND a.xwh = v_wh AND a.xitem = V_item;

            IF V_qtygrn < v_stock THEN
                V_totqty := V_qtygrn * COALESCE(V_cfpur, 1);
                V_rate := ROUND((V_lineamt / V_totqty)::NUMERIC, 4);

                V_trn := generate_transaction_number('inventory', 'ximtrnnum', 'RTN-', 6);

                INSERT INTO inventory (
                    ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate,
                    xqty, xval, xvalpost, xdocnum, xdocrow, xnote, xsign, xunit, xrate
                )
                VALUES (
                    NOW(), v_user, v_zid, V_trn, V_item, v_wh, v_date,
                    V_totqty, V_lineamt, 0, v_returnnum, V_row, '', -1, V_unitpur, V_rate
                );
            ELSE
                RAISE EXCEPTION 'Insufficient stock for item % (Product: %). Requested: %, Available: %', V_item, v_product_name, V_qtygrn, v_stock;
            END IF;

            FETCH NEXT FROM result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;
        END LOOP;

        CLOSE result_cursor;

        UPDATE returnheader
        SET xstatus = 'Confirmed', zutime = NOW(), zuuserid = v_user
        WHERE zid = v_zid AND xtrnxnum = v_returnnum;

        IF EXISTS (SELECT 1 FROM returnheader WHERE zid = v_zid AND xtrnxnum = v_returnnum AND COALESCE(xstatusap, 'Open') <> 'Confirmed') THEN
            CALL return_to_receivable(v_zid, v_user, v_returnnum);
        END IF;

    ELSE
        RAISE NOTICE 'Return % is already confirmed.', v_returnnum;
    END IF;

END;
$$;


--
-- Name: return_to_receivable(integer, character varying, character varying); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.return_to_receivable(IN v_zid integer, IN v_user character varying, IN v_returnnum character varying)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_datedue DATE;
    V_dategl DATE := CURRENT_DATE;
    V_invnum VARCHAR(50) := ''; -- Initialize V_invnum
    V_wh VARCHAR(50);
    V_ordernum VARCHAR(50);
    V_sup VARCHAR(50);
    V_type VARCHAR(50);
    V_totamt DECIMAL(20, 2) := 0;
    V_otheramt DECIMAL(20, 2) := 0;
    V_discamt DECIMAL(20, 2) := 0;
    V_maturity INT;
    V_grndate DATE;
    V_voucherno VARCHAR(50);
BEGIN
    -- Check if the return is already confirmed
    IF EXISTS (
        SELECT 1 FROM returnheader 
        WHERE zid = V_zid AND xtrnxnum = v_returnnum AND xstatusap = 'Confirmed'
    ) THEN
        RETURN;
    END IF;

    -- Fetch required data from returnheader
    SELECT xcus, COALESCE(xwh, ''), xdate
    INTO V_sup, V_wh, V_grndate
    FROM returnheader
    WHERE zid = V_zid AND xtrnxnum = v_returnnum;

    -- Calculate due date
    V_datedue := V_grndate;

    -- Check if V_invnum is empty or exists in cash_flows
    IF COALESCE(V_invnum, '') = '' OR EXISTS (
        SELECT 1 FROM cash_flows WHERE zid = V_zid AND xvoucher = V_invnum
    ) THEN
        V_invnum := v_returnnum;
    END IF;

    -- Calculate total amount
    SELECT COALESCE(SUM(xlineamt), 0)
    INTO V_totamt
    FROM returndetail
    WHERE zid = V_zid AND xtrnxnum = v_returnnum;

    V_totamt := V_totamt + V_otheramt - V_discamt;

    -- Insert into cash_flows if total amount is positive
    IF V_totamt > 0 THEN
        INSERT INTO cash_flows (
            ztime, zid, zauserid, xvoucher, xcus, xdate, 
            xprime, xnote, xsign, xbalprime, 
            xwh, xdatedue, xtype, xtypetrn,  
            xgrnnum, xcur, xexch, xbase
        )
        VALUES (
            NOW(), V_zid, V_user, V_invnum, V_sup, V_dategl, 
            V_totamt, 'Receivable from Purchase Return', 1, V_totamt, 
            V_wh, V_datedue, 'Supplier', 'Purchase Return',  
            v_returnnum, 'BDT', 1, V_totamt
        );

        -- Update returnheader status
        UPDATE returnheader
        SET xstatusap = 'Confirmed'
        WHERE zid = V_zid AND xtrnxnum = v_returnnum;
    END IF;
END;
$$;


--
-- Name: sales_confirm(integer, character varying, character varying, date, character varying, integer); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.sales_confirm(IN v_zid integer, IN v_user character varying, IN v_invnum character varying, IN v_date date, IN v_wh character varying, IN v_trnlength integer)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_trn VARCHAR(50);
    V_row INT;
    V_docrow INT;
    V_item VARCHAR(50);
    V_unitpur VARCHAR(50);
    V_exch DECIMAL(20,10) := 0;
    v_qty DECIMAL(20,5) := 0;
    V_rate DECIMAL(20,5) := 0;
    V_lineamt DECIMAL(20,5) := 0;
    V_totqty DECIMAL(20,5) := 0;
    V_cfpur DECIMAL(20,5) := 0;
    V_batch VARCHAR(50) := '';
    V_dateexp DATE;
    v_type varchar(50);
    V_sign int;
    V_qtyclaim DECIMAL(20,5) := 0;
    V_qtygain DECIMAL(20,5) := 0;
    V_qtybonus DECIMAL(20,2) := 0;
    v_trntype varchar(20);
    result_cursor refcursor;
BEGIN
    -- Fetch the type of the invoice
    SELECT xtype INTO v_type FROM salesheader WHERE zid = V_zid AND xinvoicenumber = V_invnum;

    IF EXISTS (SELECT 1 FROM salesheader WHERE zid = V_zid AND xinvoicenumber = V_invnum AND COALESCE(xstatussales, '') <> 'Confirmed') THEN
        BEGIN
            OPEN result_cursor FOR
            SELECT a.xrow, a.xitem, c.xunit, a.xqty, a.xrate, a.xlineamt, COALESCE(c.xcfpur, 0)
            FROM salesdetail a
            JOIN product c ON a.zid = c.zid AND a.xitem = c.xitem
            WHERE a.zid = V_zid AND a.xinvoicenumber = V_invnum;

            LOOP
                FETCH result_cursor INTO V_row, V_item, V_unitpur, v_qty, V_rate, V_lineamt, V_cfpur;
                EXIT WHEN NOT FOUND;

                IF (v_type = 'Sales') THEN
                    v_sign := -1;
                    v_trntype := 'SO--';
                ELSE
                    v_sign := 1;
                    v_trntype := 'SLR-';
                END IF;

                V_totqty := v_qty * COALESCE(V_cfpur, 1);
                V_rate := ROUND((V_lineamt / V_totqty)::NUMERIC, 4);
                V_trn := generate_transaction_number('inventory', 'ximtrnnum', v_trntype, 8);

                INSERT INTO inventory (ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate, xqty, xval, xvalpost, xdocnum, xdocrow, xnote, xsign, xunit, xrate)
                VALUES (NOW(), V_user, V_zid, V_trn, V_item, V_wh, V_date, V_totqty, V_lineamt, 0, V_invnum, V_row, '', v_sign, V_unitpur, V_rate);
            END LOOP;

            CLOSE result_cursor;
        EXCEPTION
            WHEN OTHERS THEN
                IF result_cursor IS NOT NULL THEN
                    CLOSE result_cursor;
                END IF;
                RAISE;
        END;

        -- Update salesheader status
        UPDATE salesheader
        SET xstatussales = 'Confirmed', zutime = NOW(), zuuserid = V_user
        WHERE zid = V_zid AND xinvoicenumber = V_invnum;

        -- Call receive_to_payable if applicable
        IF EXISTS (SELECT 1 FROM salesheader WHERE zid = V_zid AND xinvoicenumber = V_invnum AND xstatussales = 'Confirmed' AND COALESCE(xstatusap, 'Open') <> 'Confirmed') THEN
            CALL sales_to_receivable(V_zid, V_user, V_invnum, v_type);
        END IF;
    ELSE
        -- Invoice is already confirmed
        RAISE NOTICE 'Invoice % is already confirmed.', V_invnum;
    END IF;
EXCEPTION
    WHEN OTHERS THEN
        RAISE EXCEPTION 'Error in sales_confirm: %. Parameters: zid=%, user=%, invnum=%, date=%, wh=%, trnlength=%', SQLERRM, V_zid, V_user, V_invnum, V_date, V_wh, V_trnlength;
END;
$$;


--
-- Name: sales_to_receivable(integer, character varying, character varying, character varying); Type: PROCEDURE; Schema: public
--

CREATE PROCEDURE public.sales_to_receivable(IN v_zid integer, IN v_user character varying, IN v_invnum character varying, IN v_type character varying)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_datedue DATE;
    V_dategl DATE := CURRENT_DATE;
    V_wh VARCHAR(50);
    V_xcus VARCHAR(50);
    V_type VARCHAR(50) := 'Sales Receivable';
    V_totamt DECIMAL(20, 2) := 0;
    V_otheramt DECIMAL(20, 2) := 0;
    V_discamt DECIMAL(20, 2) := 0;
	v_sign int;
    V_grndate DATE;
BEGIN
    -- Validate input parameters
    IF COALESCE(v_invnum, '') = '' THEN
        RAISE EXCEPTION 'Invoice number cannot be empty.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM salesheader WHERE zid = v_zid AND xinvoicenumber = v_invnum) THEN
        RAISE EXCEPTION 'Invoice % does not exist in salesheader.', v_invnum;
    END IF;

    IF EXISTS (
        SELECT 1 FROM salesheader 
        WHERE zid = v_zid AND xinvoicenumber = v_invnum AND coalesce(xstatusap, 'Open') = 'Confirmed'
    ) THEN
        RAISE NOTICE 'Invoice % is already confirmed.', v_invnum;
        RETURN;
    END IF;

    -- Fetch required data from salesheader
    SELECT xcus, COALESCE(xwh, ''), xdate
    INTO V_xcus, V_wh, V_grndate
    FROM salesheader
    WHERE zid = v_zid AND xinvoicenumber = v_invnum;

    -- Calculate due date (e.g., 30 days from invoice date)
    V_datedue := V_grndate + INTERVAL '30 days';

    -- Calculate total amount
    SELECT COALESCE(SUM(xlineamt), 0)
    INTO V_totamt
    FROM salesdetail
    WHERE zid = v_zid AND xinvoicenumber = v_invnum;

    V_totamt := V_totamt + V_otheramt - V_discamt;

    if v_type = 'Sales' THEN
		v_sign:=1;
	ELSE
		v_sign:=-1;
	END IF;
    IF V_totamt > 0 THEN
        INSERT INTO cash_flows (
            ztime, zid, zauserid, xvoucher, xcus, xdate, 
            xprime, xnote, xsign, xbalprime, 
            xwh, xdatedue, xtype, xtypetrn,  
            xgrnnum, xcur, xexch, xbase
        )
        VALUES (
            NOW(), v_zid, v_user, v_invnum, V_xcus, V_dategl, 
            V_totamt, 'Receivable from Sales', v_sign, V_totamt, 
            V_wh, V_datedue, 'Customer', 'correction needed here',  
            v_invnum, 'BDT', 1, V_totamt
        );

        -- Update salesheader status
        UPDATE salesheader
        SET xstatusap = 'Confirmed'
        WHERE zid = v_zid AND xinvoicenumber = v_invnum;

        RAISE NOTICE 'Invoice % confirmed and inserted into cash_flows.', v_invnum;
    ELSE
        RAISE NOTICE 'Total amount is not positive. No action taken for invoice: %', v_invnum;
    END IF;
EXCEPTION
    WHEN OTHERS THEN
        RAISE EXCEPTION 'Error in sales_to_receivable: %', SQLERRM;
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: adjustment; Type: TABLE; Schema: public
--

CREATE TABLE public.adjustment (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xtrnnumber character varying(255) NOT NULL,
    xdate date,
    xstatus character varying(255),
    xref character varying(255),
    xnote character varying(255),
    xwh character varying(255),
    xstatusap character varying(255),
    xdiscf numeric(38,2),
    xcus character varying(255),
    xprepdate date,
    xdiscamt numeric(38,2),
    xtype character varying(255),
    xlineamt numeric(38,2),
    xadjtype character varying(255)
);


--
-- Name: audittrail; Type: TABLE; Schema: public
--

CREATE TABLE public.audittrail (
    id bigint NOT NULL,
    query character varying(255),
    parameters text,
    execution_time bigint,
    "timestamp" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    endpoint character varying(255),
    method character varying(255),
    username character varying(255),
    ip character varying(255),
    success boolean,
    error text
);


--
-- Name: audittrail_id_seq; Type: SEQUENCE; Schema: public
--

CREATE SEQUENCE public.audittrail_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: audittrail_id_seq; Type: SEQUENCE OWNED BY; Schema: public
--

ALTER SEQUENCE public.audittrail_id_seq OWNED BY public.audittrail.id;


--
-- Name: business; Type: TABLE; Schema: public
--

CREATE TABLE public.business (
    zid integer NOT NULL,
    xname character varying(255),
    xmadd character varying(255),
    xtin character varying(255),
    ximage character varying(255),
    zaip character varying(255),
    zauserid character varying(255),
    ztime timestamp(6) without time zone,
    zutime timestamp(6) without time zone,
    zuuserid character varying(255),
    xbin character varying(255),
    xphone character varying,
    xcontactphone character varying
);


--
-- Name: cash_flows; Type: TABLE; Schema: public
--

CREATE TABLE public.cash_flows (
    ztime timestamp without time zone,
    zutime timestamp without time zone,
    zuuserid character varying(255),
    zid integer NOT NULL,
    zauserid character varying(255),
    xvoucher character varying(255) NOT NULL,
    xcus character varying(255),
    xdate date,
    xprime numeric(19,4),
    xnote character varying(255),
    xsign integer,
    xbalprime numeric(19,4),
    xwh character varying(255),
    xdatedue date,
    xtype character varying(255),
    xtypetrn character varying(255),
    xgrnnum character varying(255),
    xcur character varying(3),
    xexch numeric(19,4),
    xbase numeric(19,4)
);


--
-- Name: codes; Type: TABLE; Schema: public
--

CREATE TABLE public.codes (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xtype character varying(255) NOT NULL,
    xcode character varying(255) NOT NULL,
    xlong character varying(255),
    zactive character varying(255),
    xacc character varying(50),
    xaccvat character varying(50),
    xaccdisc character varying(50),
    xaccait character varying(50),
    xaccret character varying(50),
    xaccpur character varying(50),
    xaccwo character varying(50),
    xprops character varying(250),
    xmadd character varying(255),
    xphone character varying(255),
    xfax character varying(250),
    xemail character varying(255),
    xarea character varying(50),
    xwh character varying(50),
    xregion character varying(50),
    xfield character varying(50),
    xterritory character varying(50),
    xhrc1 character varying(50),
    xdeptname character varying(50),
    xtypeobj character varying(255),
    xtrcode character varying(250),
    xtargetshare numeric(20,2),
    xpercent numeric(20,2),
    xaccother character varying(50),
    xtwh character varying(50),
    xshiftimin time(6) without time zone,
    xshiftimout time(6) without time zone,
    xattimecon character varying(6),
    xemptimeout character varying(6),
    xincholiday character varying(50),
    xtypestore character varying(50),
    xproject character varying(50),
    xaccreg character varying(50),
    xaccdr character varying(50),
    xacccash character varying(50),
    xgtype character varying(255),
    xvatrate numeric(20,2),
    xmaxbal numeric(20,2),
    xapplyat character varying(50),
    xappleave character varying(1),
    xservicetenure integer,
    xmonthlymax integer,
    xprofitcntrcat character varying(50),
    xdivision character varying(50),
    xdistrict character varying(50),
    xprofitcntr character varying(255)
);


--
-- Name: dblog; Type: TABLE; Schema: public
--

CREATE TABLE public.dblog (
    operation_id bigint NOT NULL,
    user_id character varying(255) NOT NULL,
    "timestamp" timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    xtable character varying(255) NOT NULL,
    xcolumn character varying(255) NOT NULL,
    trn character varying(255) NOT NULL,
    "row" character varying(255),
    old_data character varying(255),
    new_data character varying(255)
);


--
-- Name: database_log_table_operation_id_seq; Type: SEQUENCE; Schema: public
--

CREATE SEQUENCE public.database_log_table_operation_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: database_log_table_operation_id_seq; Type: SEQUENCE OWNED BY; Schema: public
--

ALTER SEQUENCE public.database_log_table_operation_id_seq OWNED BY public.dblog.operation_id;


--
-- Name: employee; Type: TABLE; Schema: public
--

CREATE TABLE public.employee (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xstaff character varying(255) NOT NULL,
    xname character varying(255),
    xmadd character varying(255),
    xpadd character varying(255),
    xbirthdate date,
    xdeptname character varying(255),
    xdesignation character varying(255),
    xmobile character varying(255),
    xhomephone character varying(255),
    xnid character varying(255),
    is_active boolean,
    xfile text
);


--
-- Name: inventory; Type: TABLE; Schema: public
--

CREATE TABLE public.inventory (
    ztime timestamp(3) without time zone,
    zauserid character varying(50),
    zid integer NOT NULL,
    ximtrnnum character varying(50) NOT NULL,
    xitem character varying(50),
    xwh character varying(50),
    xdate date,
    xqty integer,
    xval numeric(20,2),
    xvalpost numeric(20,2),
    xdocnum character varying(50),
    xdocrow integer,
    xnote character varying(5000),
    xsign integer,
    xunit character varying(50),
    xrate numeric(20,3),
    xbatch character varying(20)
);


--
-- Name: party; Type: TABLE; Schema: public
--

CREATE TABLE public.party (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xcus character varying(255) NOT NULL,
    xorg character varying(255),
    xmadd character varying(255),
    xemail character varying(255),
    xphone character varying(255),
    xgcus character varying(50),
    xgsup character varying(50),
    xcontact character varying(255),
    xtype character varying(255),
    xcontactmobile character varying(255),
    xgtype character varying(255)
);


--
-- Name: paymentandcollection; Type: TABLE; Schema: public
--

CREATE TABLE public.paymentandcollection (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xtrnnumber character varying(255) NOT NULL,
    xdate date,
    xstatus character varying(255),
    xref character varying(255),
    xnote character varying(255),
    xwh character varying(255),
    xstatusap character varying(255),
    xdiscf numeric(38,2),
    xcus character varying(255),
    xprepdate date,
    xdiscamt numeric(38,2),
    xtype character varying(255),
    xlineamt numeric(38,2)
);


--
-- Name: product; Type: TABLE; Schema: public
--

CREATE TABLE public.product (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xitem character varying(255) NOT NULL,
    xdesc character varying(255),
    xgitem character varying(255),
    xcitem character varying(50),
    xcatitem character varying(255),
    xrate numeric(38,2),
    xunitpur character varying(255),
    xcost numeric(20,2),
    xvatamt numeric(20,2),
    xrateexp numeric(20,2),
    xhscode character varying(50),
    xunit character varying(255),
    xlong character varying(1000),
    xtitem character varying(255),
    xstype character varying(550),
    xmrp numeric(20,5),
    xdealerp numeric(20,5),
    xpacking character varying(30),
    xdisc numeric(5,2),
    xdateeff date,
    xdateexp date,
    xspecification character varying(1500),
    xpackqty numeric(20,2),
    zactive character varying(255),
    xdiscstatus character varying(50),
    xpsize character varying(50),
    xpnature character varying(50),
    xbrand character varying(500),
    xcfpur numeric(38,2),
    xcfsel numeric(38,2),
    xcfiss numeric(20,6),
    xunitsel character varying(255),
    xunitiss character varying(50),
    xshelf character varying(50),
    xvatrate numeric(20,2),
    xminrate numeric(20,3),
    xminqty numeric(38,2),
    xunitpck character varying(50),
    xtype character varying(50),
    xcus character varying(250),
    xitmedept character varying(50),
    xitemsubdept character varying(50),
    xpackweightnet numeric(20,2),
    xstocktype character varying(50),
    xstockcat character varying(50),
    xnote character varying(5000),
    xmaxqty numeric(38,2),
    xprodnature character varying(255),
    xitemnew character varying(50),
    xitemserial character varying(50),
    xyesno character varying(50),
    xgenericname character varying(255),
    xgenericdesc character varying(255),
    xtypeobj character varying(50),
    xsumtype character varying(50),
    xdrugtype character varying(255),
    xstrength character varying(255),
    xroute character varying(255),
    xwh character varying(50),
    xbatmg character varying(255),
    xorg character varying(50),
    xreordqty double precision,
    xtypeitem character varying(50)
);


--
-- Name: receivedetail; Type: TABLE; Schema: public
--

CREATE TABLE public.receivedetail (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xgrnnum character varying(255) NOT NULL,
    xrow integer NOT NULL,
    xitem character varying(255),
    xqtygrn numeric(38,2),
    xrate numeric(38,2),
    xlineamt numeric(38,2),
    xrategrn numeric(38,2)
);


--
-- Name: receiveheader; Type: TABLE; Schema: public
--

CREATE TABLE public.receiveheader (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xgrnnum character varying(255) NOT NULL,
    xdate date,
    xstatusgrn character varying(255),
    xref character varying(255),
    xnote character varying(255),
    xwh character varying(255),
    xstatusap character varying(255),
    xdiscf numeric(38,2),
    xcus character varying(255),
    xprepdate date,
    xinvnum text,
    xdiscamt numeric(20,4),
    xtrnnum character varying(255)
);


--
-- Name: returndetail; Type: TABLE; Schema: public
--

CREATE TABLE public.returndetail (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xtrnxnum character varying(255) NOT NULL,
    xrow integer NOT NULL,
    xitem character varying(50),
    xqty numeric(38,2),
    xrate numeric(38,2),
    xlineamt numeric(38,2)
);


--
-- Name: returnheader; Type: TABLE; Schema: public
--

CREATE TABLE public.returnheader (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xtrnxnum character varying(255) NOT NULL,
    xdate date,
    xstatus character varying(50),
    xref character varying(50),
    xnote character varying(5000),
    xwh character varying(50),
    xstatusap character varying(50),
    xdiscf double precision,
    xcus character varying(250),
    xprepdate date,
    xgrnnum character varying(255)
);


--
-- Name: role_permits; Type: TABLE; Schema: public
--

CREATE TABLE public.role_permits (
    id integer NOT NULL,
    resource_name character varying(255) NOT NULL,
    role_id bigint NOT NULL,
    can_add boolean DEFAULT false NOT NULL,
    can_update boolean DEFAULT false NOT NULL,
    can_delete boolean DEFAULT false NOT NULL,
    can_view boolean DEFAULT false NOT NULL,
    can_view_report boolean DEFAULT false NOT NULL
);


--
-- Name: role_permits_id_seq; Type: SEQUENCE; Schema: public
--

CREATE SEQUENCE public.role_permits_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: role_permits_id_seq; Type: SEQUENCE OWNED BY; Schema: public
--

ALTER SEQUENCE public.role_permits_id_seq OWNED BY public.role_permits.id;


--
-- Name: roles; Type: TABLE; Schema: public
--

CREATE TABLE public.roles (
    role_id integer NOT NULL,
    name character varying(255) NOT NULL
);


--
-- Name: roles_role_id_seq; Type: SEQUENCE; Schema: public
--

CREATE SEQUENCE public.roles_role_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: roles_role_id_seq; Type: SEQUENCE OWNED BY; Schema: public
--

ALTER SEQUENCE public.roles_role_id_seq OWNED BY public.roles.role_id;


--
-- Name: salesdetail; Type: TABLE; Schema: public
--

CREATE TABLE public.salesdetail (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(50),
    zuuserid character varying(50),
    zid integer NOT NULL,
    xinvoicenumber character varying(50) NOT NULL,
    xrow integer NOT NULL,
    xitem character varying(50),
    xqty numeric(20,3),
    xrate numeric(20,3),
    xlineamt numeric(20,2),
    xsize character varying(100)
);


--
-- Name: salesheader; Type: TABLE; Schema: public
--

CREATE TABLE public.salesheader (
    ztime timestamp(3) without time zone,
    zutime timestamp(3) without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    xinvoicenumber character varying(50) NOT NULL,
    xdate date,
    xstatussales character varying(50),
    xref character varying(50),
    xnote character varying(5000),
    xwh character varying(50),
    xstatusap character varying(50),
    xdiscf numeric(20,2),
    xcus character varying(250),
    xprepdate date,
    xdiscamt numeric(20,4),
    xtype character varying(255)
);


--
-- Name: stockcheckview; Type: TABLE; Schema: public
--

CREATE TABLE public.stockcheckview (
    xitem character varying(255) NOT NULL,
    xwh character varying(255) NOT NULL,
    zid integer NOT NULL,
    xavail numeric(38,2),
    xdesc character varying(255),
    xgitem character varying(255),
    xinhand numeric(38,2),
    xlong character varying(255),
    xmaxqty character varying(255),
    xminqty character varying(255),
    xunit character varying(255),
    zorg character varying(255)
);


--
-- Name: user_permits; Type: TABLE; Schema: public
--

CREATE TABLE public.user_permits (
    id integer DEFAULT nextval('public.role_permits_id_seq'::regclass) NOT NULL,
    resource_name character varying(255) NOT NULL,
    zemail character varying(100) NOT NULL,
    can_add boolean DEFAULT false NOT NULL,
    can_update boolean DEFAULT false NOT NULL,
    can_delete boolean DEFAULT false NOT NULL,
    can_view boolean DEFAULT false NOT NULL,
    can_view_report boolean DEFAULT false NOT NULL
);


--
-- Name: users; Type: TABLE; Schema: public
--

CREATE TABLE public.users (
    ztime timestamp without time zone,
    zutime timestamp without time zone,
    zauserid character varying(255),
    zuuserid character varying(255),
    zid integer NOT NULL,
    zemail character varying(255) NOT NULL,
    xpassword character varying(255),
    xrole character varying(255),
    zactive character varying(255),
    xlastlogdate timestamp without time zone,
    xwh character varying(255),
    xstaff character varying(255),
    roleid bigint,
    xfile text
);


--
-- Name: audittrail id; Type: DEFAULT; Schema: public
--

ALTER TABLE ONLY public.audittrail ALTER COLUMN id SET DEFAULT nextval('public.audittrail_id_seq'::regclass);


--
-- Name: dblog operation_id; Type: DEFAULT; Schema: public
--

ALTER TABLE ONLY public.dblog ALTER COLUMN operation_id SET DEFAULT nextval('public.database_log_table_operation_id_seq'::regclass);


--
-- Name: role_permits id; Type: DEFAULT; Schema: public
--

ALTER TABLE ONLY public.role_permits ALTER COLUMN id SET DEFAULT nextval('public.role_permits_id_seq'::regclass);


--
-- Name: roles role_id; Type: DEFAULT; Schema: public
--

ALTER TABLE ONLY public.roles ALTER COLUMN role_id SET DEFAULT nextval('public.roles_role_id_seq'::regclass);


--
-- Data for Name: business; Type: TABLE DATA; Schema: public
--

INSERT INTO public.business (zid, xname, xmadd, xtin, ximage, zaip, zauserid, ztime, zutime, zuuserid, xbin, xphone, xcontactphone) VALUES
    ('10000', 'Tuly Digital Studio', 'Jamalpur Sadar,Gatepar', 'TIN 1234565432', NULL, NULL, NULL, NULL, '2025-02-12 00:33:24.907472', 'anonymousUser', 'BIN 1234565432', NULL, '01766959995');


--
-- Data for Name: codes; Type: TABLE DATA; Schema: public
--

INSERT INTO public.codes (ztime, zutime, zauserid, zuuserid, zid, xtype, xcode, xlong, zactive, xacc, xaccvat, xaccdisc, xaccait, xaccret, xaccpur, xaccwo, xprops, xmadd, xphone, xfax, xemail, xarea, xwh, xregion, xfield, xterritory, xhrc1, xdeptname, xtypeobj, xtrcode, xtargetshare, xpercent, xaccother, xtwh, xshiftimin, xshiftimout, xattimecon, xemptimeout, xincholiday, xtypestore, xproject, xaccreg, xaccdr, xacccash, xgtype, xvatrate, xmaxbal, xapplyat, xappleave, xservicetenure, xmonthlymax, xprofitcntrcat, xdivision, xdistrict, xprofitcntr) VALUES
    ('2024-12-25 11:05:17.661', '2024-12-25 11:05:17.647', NULL, NULL, '10000', 'Product Group', 'General Materials', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 11:38:31.422', '2024-12-25 11:38:31.422', NULL, NULL, '10000', 'Product Category', 'Electrical Items', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 14:58:43.232', '2024-12-25 14:58:43.231', NULL, NULL, '10000', 'Product Unit', 'Set', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 15:12:19.96', '2024-12-25 15:12:19.947', NULL, NULL, '10000', 'Product Unit', 'Kg', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 15:12:26.115', '2024-12-25 15:12:26.115', NULL, NULL, '10000', 'Product Unit', 'Pcs', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 15:12:31.108', '2024-12-25 15:12:31.108', NULL, NULL, '10000', 'Product Unit', 'Ltr', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 15:13:08.761', '2024-12-25 15:13:08.761', NULL, NULL, '10000', 'Product Group', 'Finished Goods', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2024-12-25 15:13:17.526', '2024-12-25 15:13:17.526', NULL, NULL, '10000', 'Product Group', 'Raw Materials', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:28:53.094', '2025-01-02 05:28:53.094', NULL, NULL, '10000', 'Department', 'Accounts', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:28:59.428', '2025-01-02 05:28:59.428', NULL, NULL, '10000', 'Department', 'Sales', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:29:06.173', '2025-01-02 05:29:06.173', NULL, NULL, '10000', 'Department', 'Procurement', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:29:15.095', '2025-01-02 05:29:15.095', NULL, NULL, '10000', 'Department', 'Combined', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:29:25.462', '2025-01-02 05:29:25.461', NULL, NULL, '10000', 'Department', 'N/A', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:29:34.635', '2025-01-02 05:29:34.635', NULL, NULL, '10000', 'Designation', 'Manager', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-02 05:29:46.591', '2025-01-02 05:29:46.591', NULL, NULL, '10000', 'Designation', 'General', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-04 07:56:00.751', '2025-01-04 07:56:00.742', NULL, NULL, '10000', 'Store', 'Gate Par', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-04 07:56:11.633', '2025-01-04 07:56:11.633', NULL, NULL, '10000', 'Store', 'Hotel Goli', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-04 07:56:22.882', '2025-01-04 07:56:22.882', NULL, NULL, '10000', 'Store', 'Overbridge', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-05 06:27:08.232', '2025-01-05 06:27:08.227', NULL, NULL, '10000', 'Status', 'Open', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('2025-01-05 06:27:17.841', '2025-01-05 06:27:17.841', NULL, NULL, '10000', 'Status', 'Confirmed', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);


--
-- Data for Name: role_permits; Type: TABLE DATA; Schema: public
--

INSERT INTO public.role_permits (id, resource_name, role_id, can_add, can_update, can_delete, can_view, can_view_report) VALUES
    ('2', 'ORDERS', '1', 't', 'f', 't', 't', 'f'),
    ('3', 'USERS', '1', 't', 'f', 't', 't', 'f'),
    ('7', 'ORDERS', '3', 't', 'f', 'f', 't', 'f'),
    ('5', 'ORDERS', '2', 't', 'f', 'f', 't', 'f'),
    ('1', 'PRODUCTS', '1', 't', 'f', 't', 't', 'f'),
    ('6', 'PRODUCTS', '3', 't', 'f', 'f', 't', 'f'),
    ('4', 'PRODUCTS', '2', 't', 'f', 'f', 't', 'f');


--
-- Data for Name: roles; Type: TABLE DATA; Schema: public
--

INSERT INTO public.roles (role_id, name) VALUES
    ('1', 'ADMIN'),
    ('2', 'USER'),
    ('3', 'INVENTORY');


--
-- Data for Name: users; Type: TABLE DATA; Schema: public
--

INSERT INTO public.users (ztime, zutime, zauserid, zuuserid, zid, zemail, xpassword, xrole, zactive, xlastlogdate, xwh, xstaff, roleid, xfile) VALUES
    (NULL, '2025-01-10 11:15:29.201555', NULL, 'anonymousUser', '10000', 'admin', '$2a$10$D3xD6UQ7f6Z8L5uR1Qx6DObQkJcO98SxQ0C9S1pxhRZzM7G6E7T9e', 'ADMIN', '1', NULL, NULL, '1', '2', NULL);


--
-- Name: audittrail_id_seq; Type: SEQUENCE SET; Schema: public
--

SELECT pg_catalog.setval('public.audittrail_id_seq', 1, false);


--
-- Name: database_log_table_operation_id_seq; Type: SEQUENCE SET; Schema: public
--

SELECT pg_catalog.setval('public.database_log_table_operation_id_seq', 1, false);


--
-- Name: role_permits_id_seq; Type: SEQUENCE SET; Schema: public
--

SELECT pg_catalog.setval('public.role_permits_id_seq', 8, true);


--
-- Name: roles_role_id_seq; Type: SEQUENCE SET; Schema: public
--

SELECT pg_catalog.setval('public.roles_role_id_seq', 3, true);


--
-- Name: adjustment adcol_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.adjustment
    ADD CONSTRAINT adcol_pkey PRIMARY KEY (zid, xtrnnumber);


--
-- Name: audittrail audittrail_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.audittrail
    ADD CONSTRAINT audittrail_pkey PRIMARY KEY (id);


--
-- Name: cash_flows cash_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.cash_flows
    ADD CONSTRAINT cash_pkey PRIMARY KEY (zid, xvoucher);


--
-- Name: dblog database_log_table_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.dblog
    ADD CONSTRAINT database_log_table_pkey PRIMARY KEY (operation_id);


--
-- Name: party party_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.party
    ADD CONSTRAINT party_pkey PRIMARY KEY (zid, xcus);


--
-- Name: paymentandcollection paycol_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.paymentandcollection
    ADD CONSTRAINT paycol_pkey PRIMARY KEY (zid, xtrnnumber);


--
-- Name: salesheader pk; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.salesheader
    ADD CONSTRAINT pk PRIMARY KEY (zid, xinvoicenumber);


--
-- Name: employee pk_pdmst; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.employee
    ADD CONSTRAINT pk_pdmst PRIMARY KEY (zid, xstaff);


--
-- Name: codes pk_xcodes; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.codes
    ADD CONSTRAINT pk_xcodes PRIMARY KEY (zid, xcode, xtype);


--
-- Name: product pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.product
    ADD CONSTRAINT pkey PRIMARY KEY (zid, xitem);


--
-- Name: inventory pkey_zid_ximtrnnum; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.inventory
    ADD CONSTRAINT pkey_zid_ximtrnnum PRIMARY KEY (zid, ximtrnnum);


--
-- Name: role_permits role_permits_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.role_permits
    ADD CONSTRAINT role_permits_pkey PRIMARY KEY (id);


--
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (role_id);


--
-- Name: stockcheckview stockcheckview_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.stockcheckview
    ADD CONSTRAINT stockcheckview_pkey PRIMARY KEY (xitem, xwh, zid);


--
-- Name: user_permits user_permits_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.user_permits
    ADD CONSTRAINT user_permits_pkey PRIMARY KEY (id);


--
-- Name: users xusers_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT xusers_pkey PRIMARY KEY (zid, zemail);


--
-- Name: business zbusiness_pkey; Type: CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.business
    ADD CONSTRAINT zbusiness_pkey PRIMARY KEY (zid);


--
-- Name: fki_cus_fkey; Type: INDEX; Schema: public
--

CREATE INDEX fki_cus_fkey ON public.paymentandcollection USING btree (xcus, zid);


--
-- Name: fki_fkey; Type: INDEX; Schema: public
--

CREATE INDEX fki_fkey ON public.product USING btree (zid);


--
-- Name: fki_party_fkey; Type: INDEX; Schema: public
--

CREATE INDEX fki_party_fkey ON public.party USING btree (zid);


--
-- Name: paycol_cus_zid; Type: INDEX; Schema: public
--

CREATE INDEX paycol_cus_zid ON public.paymentandcollection USING btree (xcus, zid);


--
-- Name: adjustment adcol_fk; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.adjustment
    ADD CONSTRAINT adcol_fk FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid);


--
-- Name: adjustment cus_fkey; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.adjustment
    ADD CONSTRAINT cus_fkey FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid);


--
-- Name: paymentandcollection cus_fkey; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.paymentandcollection
    ADD CONSTRAINT cus_fkey FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid) NOT VALID;


--
-- Name: role_permits fk_role; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.role_permits
    ADD CONSTRAINT fk_role FOREIGN KEY (role_id) REFERENCES public.roles(role_id) ON DELETE CASCADE;


--
-- Name: codes fk_xcodes_zid; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.codes
    ADD CONSTRAINT fk_xcodes_zid FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- Name: users fk_zbusiness; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fk_zbusiness FOREIGN KEY (zid) REFERENCES public.business(zid) ON DELETE CASCADE;


--
-- Name: employee fk_zbusiness; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.employee
    ADD CONSTRAINT fk_zbusiness FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- Name: cash_flows fk_zid; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.cash_flows
    ADD CONSTRAINT fk_zid FOREIGN KEY (zid) REFERENCES public.business(zid);


--
-- Name: salesheader fk_zid-; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.salesheader
    ADD CONSTRAINT "fk_zid-" FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- Name: product fkey; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.product
    ADD CONSTRAINT fkey FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- Name: inventory inv_item; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.inventory
    ADD CONSTRAINT inv_item FOREIGN KEY (xitem, zid) REFERENCES public.product(xitem, zid) NOT VALID;


--
-- Name: party party_fkey; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.party
    ADD CONSTRAINT party_fkey FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- Name: paymentandcollection paycol_fk; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.paymentandcollection
    ADD CONSTRAINT paycol_fk FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid) NOT VALID;


--
-- Name: cash_flows xcus; Type: FK CONSTRAINT; Schema: public
--

ALTER TABLE ONLY public.cash_flows
    ADD CONSTRAINT xcus FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid) NOT VALID;


-- Completed on 2025-08-31 14:31:32

--
-- PostgreSQL database dump complete
--

