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
-- TOC entry 2 (class 3079 OID 16405)
-- Name: hstore; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS hstore WITH SCHEMA public;


--
-- TOC entry 5201 (class 0 OID 0)
-- Dependencies: 2
-- Name: EXTENSION hstore; Type: COMMENT; Schema: -; Owner: 
--

COMMENT ON EXTENSION hstore IS 'data type for storing sets of (key, value) pairs';


--
-- TOC entry 255 (class 1255 OID 16533)
-- Name: action_to_payable(integer, character varying, character varying, text); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.action_to_payable(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying, IN v_action text)
    LANGUAGE plpgsql
    AS $$
DECLARE
    V_datedue DATE;
    V_dategl DATE := CURRENT_DATE;
    V_invnum VARCHAR(50);
    V_wh VARCHAR(50);
    V_ordernum VARCHAR(50);
    V_sup VARCHAR(50);
    V_type VARCHAR(50)='Supplier';
    V_totamt DECIMAL(20, 2) := 0;
    V_otheramt DECIMAL(20, 2) := 0;
    V_discamt DECIMAL(20, 2) := 0;
    V_maturity INT;
    V_grndate DATE;
    V_voucherno VARCHAR(50);
BEGIN
IF v_text='RECEIVE'
	THEN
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
                V_wh, V_datedue, V_type,  'Purchase',  
                V_grnnum, 'BDT', 1, V_totamt
            );

            UPDATE receiveheader
            SET xstatusap = 'Confirmed'
            WHERE zid = V_zid AND xgrnnum = V_grnnum;

        END IF;
END IF;
IF v_action='RETURN'
THEN
	 IF EXISTS (
            SELECT 1 FROM returnheader 
            WHERE zid = V_zid AND xtrnxnum = V_grnnum AND xstatusap = 'Confirmed'
        ) THEN
            RETURN;
        END IF;

        -- Fetch required data from pogrnheader
        SELECT  xcus, xdate,   
                COALESCE(xwh, ''), 
                COALESCE(xdiscamt, 0), 
                xdate
        INTO  V_sup, V_grndate,   
              V_wh,  V_discamt, 
              V_grndate
        FROM returnheader
        WHERE zid = V_zid AND xgrnnum = V_grnnum;

        -- Calculate due date
        V_datedue := V_grndate ;

        -- Calculate total amount
        SELECT COALESCE(SUM(xlineamt), 0)
        INTO V_totamt
        FROM returndetail
        WHERE zid = V_zid AND ximtrnxnum = V_grnnum;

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
                V_totamt, 'Receivable from Purchase Return', 1, V_totamt, 
                V_wh, V_datedue, V_type,  'Purchase Return',  
                V_grnnum, 'BDT', 1, V_totamt
            );

            UPDATE returnheader
            SET xstatusap = 'Confirmed'
            WHERE zid = V_zid AND xtrnxnum = V_grnnum;

        END IF;
END IF;
END;
$$;


ALTER PROCEDURE public.action_to_payable(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying, IN v_action text) OWNER TO postgres;

--
-- TOC entry 333 (class 1255 OID 16534)
-- Name: adjustment_confirm(integer, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.adjustment_confirm(IN v_zid integer, IN v_user character varying, IN v_adjnum character varying) OWNER TO postgres;

--
-- TOC entry 325 (class 1255 OID 16535)
-- Name: checkvalue(character varying, character varying); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.checkvalue(v_param character varying, v_action character varying) RETURNS character varying
    LANGUAGE plpgsql
    AS $$

DECLARE
  V_workingday varchar(100);
  V_pdate DATE;
  V_cdate DATE;
  V_year INT;
  V_month INT;
  V_day INT;
  V_dayinyear INT;
  V_fyear DATE;
  V_yearcounter DATE;
  V_dayinmonth INT;
  V_fmonthwithoutyear DATE;
  V_monthcounter DATE;

begin

IF V_action = 'WD' THEN

  V_workingday := (CASE WHEN SUBSTRING(V_param,1,1)=1 then 'SAT,' else '' END)+(CASE WHEN SUBSTRING(V_param,2,1)=1 then 'SUN,' else '' END)+
(CASE WHEN SUBSTRING(V_param,3,1)=1 then 'MON,' else '' END)+(CASE WHEN SUBSTRING(V_param,4,1)=1 then 'TUE,' else '' END)+
(CASE WHEN SUBSTRING(V_param,5,1)=1 then 'WED,' else '' END)+(CASE WHEN SUBSTRING(V_param,6,1)=1 then 'THU,' else '' END)+
(CASE WHEN SUBSTRING(V_param,7,1)=1 then 'FRI,' else '' END);
END IF;
--------------------------------------
IF V_action = 'Age' THEN
V_pdate := CAST(V_param AS DATE);
V_cdate := CAST(NOW() AS DATE);

	V_pdate := CAST(V_pdate AS DATE);
	V_cdate := CAST((V_cdate + INTERVAL '1 day') AS DATE);
	V_day := DATE_PART('day', V_cdate - V_pdate);
	V_fmonthwithoutyear := V_pdate;

	V_month := 0;
	V_monthcounter := V_fmonthwithoutyear;
	WHILE(V_monthcounter<=V_cdate) LOOP
		V_dayinmonth := DATE_PART('day', DATE_TRUNC('month', V_monthcounter) + INTERVAL '1 month - 1 day');
		IF V_dayinmonth<=V_day THEN
			V_day := V_day - V_dayinmonth;
			V_month := V_month + 1;
		END IF;
		V_monthcounter := (V_monthcounter + INTERVAL '1 month');
		V_dayinmonth := 0;
	END LOOP;

	V_year := CAST(V_month / 12 AS INT);
	V_month := V_month - (V_year*12);

	IF (V_pdate>V_cdate) THEN
		V_workingday := '0 Y, 0 M, 0 D';
	ELSE
		V_workingday := CAST(COALESCE(V_year,0) AS VARCHAR(5))+' Y '+CAST(COALESCE(V_month,0) AS VARCHAR(5))+' M '+CAST(COALESCE(V_day,0) AS VARCHAR(5))+' D';
	END IF;
END IF;

--------------------------------------
return V_workingday;
end; $$;


ALTER FUNCTION public.checkvalue(v_param character varying, v_action character varying) OWNER TO postgres;

--
-- TOC entry 328 (class 1255 OID 16536)
-- Name: generate_transaction_number(text, text, text, integer); Type: FUNCTION; Schema: public; Owner: postgres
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


ALTER FUNCTION public.generate_transaction_number(table_name text, column_name text, prefix text, length integer) OWNER TO postgres;

--
-- TOC entry 335 (class 1255 OID 16537)
-- Name: log_change(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.log_change() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    primary_key_columns TEXT[];
    record_id_value TEXT;
    new_json JSONB;
    old_json JSONB;
BEGIN
    -- Get the primary key column names for the table
    SELECT array_agg(a.attname) INTO primary_key_columns
    FROM pg_index i
    JOIN pg_attribute a ON a.attnum = ANY(i.indkey) AND a.attrelid = i.indrelid
    WHERE i.indrelid = TG_RELID AND i.indisprimary;

    -- Convert NEW and OLD rows to JSONB
    IF TG_OP = 'INSERT' OR TG_OP = 'UPDATE' THEN
        new_json = row_to_json(NEW);
    END IF;
    IF TG_OP = 'UPDATE' OR TG_OP = 'DELETE' THEN
        old_json = row_to_json(OLD);
    END IF;

    -- Construct the record_id based on primary key columns
    IF TG_OP = 'INSERT' OR TG_OP = 'UPDATE' THEN
        SELECT string_agg(new_json->>pk, '-') INTO record_id_value
        FROM unnest(primary_key_columns) AS pk;
    ELSIF TG_OP = 'DELETE' THEN
        SELECT string_agg(old_json->>pk, '-') INTO record_id_value
        FROM unnest(primary_key_columns) AS pk;
    END IF;

    IF TG_OP = 'INSERT' THEN
        INSERT INTO db_operation_logs (table_name, column_name, record_id, old_value, new_value, operation_type, user_id)
        SELECT TG_TABLE_NAME, key, record_id_value, NULL, value, TG_OP, current_user
        FROM jsonb_each_text(new_json) AS kv(key, value);
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO db_operation_logs (table_name, column_name, record_id, old_value, new_value, operation_type, user_id)
        SELECT TG_TABLE_NAME, key, record_id_value, old_json->>key, new_json->>key, TG_OP, current_user
        FROM jsonb_each_text(new_json) AS kv(key, value)
        WHERE new_json->>key IS DISTINCT FROM old_json->>key;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO db_operation_logs (table_name, column_name, record_id, old_value, new_value, operation_type, user_id)
        SELECT TG_TABLE_NAME, key, record_id_value, value, NULL, TG_OP, current_user
        FROM jsonb_each_text(old_json) AS kv(key, value);
    END IF;
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.log_change() OWNER TO postgres;

--
-- TOC entry 271 (class 1255 OID 16538)
-- Name: log_transaction_changes(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.log_transaction_changes() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE
    v_primary_key JSONB;
BEGIN
    -- Determine the primary key columns and values
    IF TG_OP = 'INSERT' OR TG_OP = 'UPDATE' THEN
        v_primary_key := jsonb_build_object(
            'xgrnnum', NEW.xgrnnum,
            'zid', NEW.zid
        );
    ELSE
        v_primary_key := jsonb_build_object(
            'xgrnnum', OLD.xgrnnum,
            'zid', OLD.zid
        );
    END IF;

    -- Log the action
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_log (table_name, action_type, primary_key, new_data, user_id)
        VALUES (TG_TABLE_NAME, 'INSERT', v_primary_key, row_to_json(NEW), current_user);
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_log (table_name, action_type, primary_key, old_data, new_data, user_id)
        VALUES (TG_TABLE_NAME, 'UPDATE', v_primary_key, row_to_json(OLD), row_to_json(NEW), current_user);
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO audit_log (table_name, action_type, primary_key, old_data, user_id)
        VALUES (TG_TABLE_NAME, 'DELETE', v_primary_key, row_to_json(OLD), current_user);
    END IF;

    RETURN NEW;
END;
$$;


ALTER FUNCTION public.log_transaction_changes() OWNER TO postgres;

--
-- TOC entry 262 (class 1255 OID 16539)
-- Name: payment_collection_confirm(integer, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.payment_collection_confirm(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying) OWNER TO postgres;

--
-- TOC entry 286 (class 1255 OID 16540)
-- Name: receive_confirm(integer, character varying, character varying, date, character varying, integer); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.receive_confirm(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying, IN v_date date, IN v_wh character varying, IN v_trnlength integer) OWNER TO postgres;

--
-- TOC entry 289 (class 1255 OID 16541)
-- Name: receive_to_payable(integer, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.receive_to_payable(IN v_zid integer, IN v_user character varying, IN v_grnnum character varying) OWNER TO postgres;

--
-- TOC entry 338 (class 1255 OID 16542)
-- Name: remove_unwanted_columns(text); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.remove_unwanted_columns(IN table_name text)
    LANGUAGE plpgsql
    AS $$
DECLARE
    col RECORD;
    column_list TEXT[] := ARRAY[
       'ztime','zutime','zauserid','zuuserid','zid','xgrnnum','xrow','xitem','xqtygrn','xrate','xlineamt','xrategrn'
    ];
BEGIN
    -- Loop through each column of the specified table
    FOR col IN 
        EXECUTE format(
            'SELECT column_name FROM information_schema.columns WHERE table_name = %L', 
            table_name
        )
    LOOP
        -- Check if the column is not in the provided list
        IF NOT (col.column_name = ANY (column_list)) THEN
            -- Drop the column if it's not in the list
            EXECUTE format('ALTER TABLE %I DROP COLUMN %I', table_name, col.column_name);
        END IF;
    END LOOP;
    
    RAISE NOTICE 'Unwanted columns removed successfully from table %', table_name;
END;
$$;


ALTER PROCEDURE public.remove_unwanted_columns(IN table_name text) OWNER TO postgres;

--
-- TOC entry 336 (class 1255 OID 16543)
-- Name: return_confirm(integer, character varying, character varying, date, character varying, integer); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.return_confirm(IN v_zid integer, IN v_user character varying, IN v_returnnum character varying, IN v_date date, IN v_wh character varying, IN v_trnlength integer) OWNER TO postgres;

--
-- TOC entry 273 (class 1255 OID 16545)
-- Name: return_to_receivable(integer, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.return_to_receivable(IN v_zid integer, IN v_user character varying, IN v_returnnum character varying) OWNER TO postgres;

--
-- TOC entry 317 (class 1255 OID 16546)
-- Name: sales_confirm(integer, character varying, character varying, date, character varying, integer); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.sales_confirm(IN v_zid integer, IN v_user character varying, IN v_invnum character varying, IN v_date date, IN v_wh character varying, IN v_trnlength integer) OWNER TO postgres;

--
-- TOC entry 282 (class 1255 OID 16547)
-- Name: sales_to_receivable(integer, character varying, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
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


ALTER PROCEDURE public.sales_to_receivable(IN v_zid integer, IN v_user character varying, IN v_invnum character varying, IN v_type character varying) OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 218 (class 1259 OID 16548)
-- Name: adjustment; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.adjustment OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 16553)
-- Name: audittrail; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.audittrail OWNER TO postgres;

--
-- TOC entry 220 (class 1259 OID 16559)
-- Name: audittrail_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.audittrail_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.audittrail_id_seq OWNER TO postgres;

--
-- TOC entry 5202 (class 0 OID 0)
-- Dependencies: 220
-- Name: audittrail_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.audittrail_id_seq OWNED BY public.audittrail.id;


--
-- TOC entry 221 (class 1259 OID 16560)
-- Name: business; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.business OWNER TO postgres;

--
-- TOC entry 222 (class 1259 OID 16565)
-- Name: cash_flows; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.cash_flows OWNER TO postgres;

--
-- TOC entry 252 (class 1259 OID 33241)
-- Name: city; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.city (
    id integer NOT NULL,
    name character varying(255) NOT NULL,
    population integer NOT NULL
);


ALTER TABLE public.city OWNER TO postgres;

--
-- TOC entry 251 (class 1259 OID 33240)
-- Name: city_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.city_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.city_id_seq OWNER TO postgres;

--
-- TOC entry 5203 (class 0 OID 0)
-- Dependencies: 251
-- Name: city_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.city_id_seq OWNED BY public.city.id;


--
-- TOC entry 244 (class 1259 OID 16670)
-- Name: codes; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.codes OWNER TO postgres;

--
-- TOC entry 254 (class 1259 OID 33248)
-- Name: country; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.country (
    id integer NOT NULL,
    name character varying(255) NOT NULL,
    population integer NOT NULL
);


ALTER TABLE public.country OWNER TO postgres;

--
-- TOC entry 253 (class 1259 OID 33247)
-- Name: country_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.country_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.country_id_seq OWNER TO postgres;

--
-- TOC entry 5204 (class 0 OID 0)
-- Dependencies: 253
-- Name: country_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.country_id_seq OWNED BY public.country.id;


--
-- TOC entry 223 (class 1259 OID 16570)
-- Name: dblog; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.dblog OWNER TO postgres;

--
-- TOC entry 224 (class 1259 OID 16576)
-- Name: database_log_table_operation_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.database_log_table_operation_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.database_log_table_operation_id_seq OWNER TO postgres;

--
-- TOC entry 5205 (class 0 OID 0)
-- Dependencies: 224
-- Name: database_log_table_operation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.database_log_table_operation_id_seq OWNED BY public.dblog.operation_id;


--
-- TOC entry 225 (class 1259 OID 16577)
-- Name: db_operation_logs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.db_operation_logs (
    log_id integer NOT NULL,
    table_name character varying(255) NOT NULL,
    column_name character varying(255) NOT NULL,
    record_id character varying(255) NOT NULL,
    old_value text,
    new_value text,
    operation_type character varying(50) NOT NULL,
    operation_timestamp timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    user_id character varying(255)
);


ALTER TABLE public.db_operation_logs OWNER TO postgres;

--
-- TOC entry 226 (class 1259 OID 16583)
-- Name: db_operation_logs_log_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.db_operation_logs_log_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.db_operation_logs_log_id_seq OWNER TO postgres;

--
-- TOC entry 5206 (class 0 OID 0)
-- Dependencies: 226
-- Name: db_operation_logs_log_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.db_operation_logs_log_id_seq OWNED BY public.db_operation_logs.log_id;


--
-- TOC entry 227 (class 1259 OID 16584)
-- Name: employee; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.employee OWNER TO postgres;

--
-- TOC entry 228 (class 1259 OID 16589)
-- Name: inventory; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.inventory OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 16594)
-- Name: party; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.party OWNER TO postgres;

--
-- TOC entry 230 (class 1259 OID 16599)
-- Name: paymentandcollection; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.paymentandcollection OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 16604)
-- Name: permissions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.permissions (
    zid integer,
    name character varying(50) NOT NULL
);


ALTER TABLE public.permissions OWNER TO postgres;

--
-- TOC entry 232 (class 1259 OID 16607)
-- Name: product; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.product OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 16612)
-- Name: receivedetail; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.receivedetail OWNER TO postgres;

--
-- TOC entry 234 (class 1259 OID 16617)
-- Name: receiveheader; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.receiveheader OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 16622)
-- Name: resources; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.resources (
    zid integer NOT NULL,
    resource_id integer NOT NULL,
    resource_name text NOT NULL,
    resource_url text NOT NULL
);


ALTER TABLE public.resources OWNER TO postgres;

--
-- TOC entry 236 (class 1259 OID 16627)
-- Name: returndetail; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.returndetail OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 16632)
-- Name: returnheader; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.returnheader OWNER TO postgres;

--
-- TOC entry 238 (class 1259 OID 16637)
-- Name: revinfo; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.revinfo (
    rev integer NOT NULL,
    revtstmp bigint
);


ALTER TABLE public.revinfo OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 16640)
-- Name: revinfo_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.revinfo_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.revinfo_seq OWNER TO postgres;

--
-- TOC entry 249 (class 1259 OID 16888)
-- Name: role_permits; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.role_permits OWNER TO postgres;

--
-- TOC entry 248 (class 1259 OID 16887)
-- Name: role_permits_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.role_permits_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.role_permits_id_seq OWNER TO postgres;

--
-- TOC entry 5207 (class 0 OID 0)
-- Dependencies: 248
-- Name: role_permits_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.role_permits_id_seq OWNED BY public.role_permits.id;


--
-- TOC entry 247 (class 1259 OID 16868)
-- Name: roles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.roles (
    role_id integer NOT NULL,
    name character varying(255) NOT NULL
);


ALTER TABLE public.roles OWNER TO postgres;

--
-- TOC entry 246 (class 1259 OID 16867)
-- Name: roles_role_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.roles_role_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roles_role_id_seq OWNER TO postgres;

--
-- TOC entry 5208 (class 0 OID 0)
-- Dependencies: 246
-- Name: roles_role_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.roles_role_id_seq OWNED BY public.roles.role_id;


--
-- TOC entry 240 (class 1259 OID 16649)
-- Name: salesdetail; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.salesdetail OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 16652)
-- Name: salesheader; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.salesheader OWNER TO postgres;

--
-- TOC entry 242 (class 1259 OID 16657)
-- Name: stockcheckview; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.stockcheckview OWNER TO postgres;

--
-- TOC entry 250 (class 1259 OID 16922)
-- Name: user_permits; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.user_permits OWNER TO postgres;

--
-- TOC entry 245 (class 1259 OID 16675)
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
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


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 243 (class 1259 OID 16667)
-- Name: v_trntype; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.v_trntype (
    xtype character varying(255)
);


ALTER TABLE public.v_trntype OWNER TO postgres;

--
-- TOC entry 4924 (class 2604 OID 16680)
-- Name: audittrail id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.audittrail ALTER COLUMN id SET DEFAULT nextval('public.audittrail_id_seq'::regclass);


--
-- TOC entry 4943 (class 2604 OID 33244)
-- Name: city id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.city ALTER COLUMN id SET DEFAULT nextval('public.city_id_seq'::regclass);


--
-- TOC entry 4944 (class 2604 OID 33251)
-- Name: country id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.country ALTER COLUMN id SET DEFAULT nextval('public.country_id_seq'::regclass);


--
-- TOC entry 4928 (class 2604 OID 16681)
-- Name: db_operation_logs log_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.db_operation_logs ALTER COLUMN log_id SET DEFAULT nextval('public.db_operation_logs_log_id_seq'::regclass);


--
-- TOC entry 4926 (class 2604 OID 16682)
-- Name: dblog operation_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dblog ALTER COLUMN operation_id SET DEFAULT nextval('public.database_log_table_operation_id_seq'::regclass);


--
-- TOC entry 4931 (class 2604 OID 16891)
-- Name: role_permits id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_permits ALTER COLUMN id SET DEFAULT nextval('public.role_permits_id_seq'::regclass);


--
-- TOC entry 4930 (class 2604 OID 16871)
-- Name: roles role_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles ALTER COLUMN role_id SET DEFAULT nextval('public.roles_role_id_seq'::regclass);


--
-- TOC entry 5194 (class 2613 OID 19839)
-- Name: 19839; Type: BLOB METADATA; Schema: -; Owner: postgres
--

SELECT pg_catalog.lo_create('19839');

ALTER LARGE OBJECT 19839 OWNER TO postgres;

--
-- TOC entry 5157 (class 0 OID 16548)
-- Dependencies: 218
-- Data for Name: adjustment; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.adjustment (ztime, zutime, zauserid, zuuserid, zid, xtrnnumber, xdate, xstatus, xref, xnote, xwh, xstatusap, xdiscf, xcus, xprepdate, xdiscamt, xtype, xlineamt, xadjtype) FROM stdin;
2025-08-31 08:23:39.566	\N	tonoy	\N	10000	SADJ25000001	2025-08-31	Open			Hotel Goli	Open	\N	SUP-006	\N	\N	Supplier	200.00	Credit
2025-08-31 08:24:24.734	\N	tonoy	\N	10000	SADJ25000002	2025-08-31	Open			Hotel Goli	Open	\N	SUP-006	\N	\N	Supplier	200.00	Credit
2025-08-31 08:24:39.72	\N	tonoy	\N	10000	SADJ25000003	2025-08-31	Open			Gate Par	Open	\N	SUP-006	\N	\N	Supplier	200.00	Credit
2025-08-31 08:25:48.013	\N	tonoy	\N	10000	SADJ25000004	2025-08-31	Open			Gate Par	Open	\N	SUP-000004	\N	\N	Supplier	200.00	Debit
2025-08-31 08:26:33.067	\N	tonoy	\N	10000	SADJ25000005	2025-08-31	Open			Gate Par	Open	\N	SUP-000004	\N	\N	Supplier	200.00	Debit
2025-08-31 08:28:09.412	\N	tonoy	\N	10000	CADJ25000001	2025-08-31	Confirmed			Hotel Goli	Confirmed	\N	CUS-000006	\N	\N	Customer	200.00	Credit
\.


--
-- TOC entry 5158 (class 0 OID 16553)
-- Dependencies: 219
-- Data for Name: audittrail; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.audittrail (id, query, parameters, execution_time, "timestamp", endpoint, method, username, ip, success, error) FROM stdin;
6235	PartyRepository.findByXtype(..)	Customer, 	1277	2025-08-30 13:49:37.11233	N/A	N/A	anonymous	N/A	t	\N
6236	PartyService.getAllCustomer(..)	Customer, 	1451	2025-08-30 13:49:37.28364	N/A	N/A	anonymous	N/A	t	\N
6237	PartyRepository.findByXtype(..)	Supplier, 	6	2025-08-30 13:49:37.29764	N/A	N/A	anonymous	N/A	t	\N
6238	PartyService.getAllSupplier(..)	Supplier, 	15	2025-08-30 13:49:37.306638	N/A	N/A	anonymous	N/A	t	\N
6239	ListCrudRepository.findAll()		14	2025-08-30 13:49:37.32564	N/A	N/A	anonymous	N/A	t	\N
6240	ProductService.getAllItems()		19	2025-08-30 13:49:37.329637	N/A	N/A	anonymous	N/A	t	\N
6241	UserRepository.findByZemailAndZactive(..)	admin, 1, 	9	2025-08-30 13:49:41.139583	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6242	UserRepository.findByZemailAndZactive(..)	admin, 1, 	17	2025-08-30 13:50:19.035006	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6243	UserRepository.findByZemailAndZactive(..)	admin, 1, 	3	2025-08-30 13:50:20.303335	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6244	UserRepository.findByZemailAndZactive(..)	admin, 1, 	4	2025-08-30 13:50:24.56933	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6245	UserRepository.findByZemailAndZactive(..)	admin, 1, 	3	2025-08-30 13:51:09.818657	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6246	UserRepository.findByZemailAndZactive(..)	admin, 1, 	21	2025-08-30 13:51:36.779366	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6247	PartyRepository.findByXtype(..)	Customer, 	165	2025-08-30 13:54:01.33694	N/A	N/A	anonymous	N/A	t	\N
6248	PartyService.getAllCustomer(..)	Customer, 	220	2025-08-30 13:54:01.38994	N/A	N/A	anonymous	N/A	t	\N
6249	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-30 13:54:01.395941	N/A	N/A	anonymous	N/A	t	\N
6250	PartyService.getAllSupplier(..)	Supplier, 	5	2025-08-30 13:54:01.39794	N/A	N/A	anonymous	N/A	t	\N
6251	ListCrudRepository.findAll()		8	2025-08-30 13:54:01.408939	N/A	N/A	anonymous	N/A	t	\N
6252	ProductService.getAllItems()		11	2025-08-30 13:54:01.41094	N/A	N/A	anonymous	N/A	t	\N
6253	UserRepository.findByZemailAndZactive(..)	admin, 1, 	9	2025-08-30 13:54:04.094925	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6254	PartyRepository.findByXtype(..)	Customer, 	168	2025-08-30 13:57:28.592485	N/A	N/A	anonymous	N/A	t	\N
6255	PartyService.getAllCustomer(..)	Customer, 	220	2025-08-30 13:57:28.642486	N/A	N/A	anonymous	N/A	t	\N
6256	PartyRepository.findByXtype(..)	Supplier, 	2	2025-08-30 13:57:28.647486	N/A	N/A	anonymous	N/A	t	\N
6257	PartyService.getAllSupplier(..)	Supplier, 	4	2025-08-30 13:57:28.649486	N/A	N/A	anonymous	N/A	t	\N
6258	ListCrudRepository.findAll()		8	2025-08-30 13:57:28.659486	N/A	N/A	anonymous	N/A	t	\N
6259	ProductService.getAllItems()		9	2025-08-30 13:57:28.660487	N/A	N/A	anonymous	N/A	t	\N
6260	UserRepository.findByZemailAndZactive(..)	admin, 1, 	13	2025-08-30 13:57:31.233408	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6261	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	195	2025-08-30 14:03:41.37711	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6262	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	93	2025-08-30 14:05:12.199653	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6263	PartyRepository.findByXtype(..)	Customer, 	196	2025-08-30 14:07:15.976749	N/A	N/A	anonymous	N/A	t	\N
6264	PartyService.getAllCustomer(..)	Customer, 	251	2025-08-30 14:07:16.029443	N/A	N/A	anonymous	N/A	t	\N
6265	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-30 14:07:16.036445	N/A	N/A	anonymous	N/A	t	\N
6266	PartyService.getAllSupplier(..)	Supplier, 	4	2025-08-30 14:07:16.037444	N/A	N/A	anonymous	N/A	t	\N
6267	ListCrudRepository.findAll()		10	2025-08-30 14:07:16.050974	N/A	N/A	anonymous	N/A	t	\N
6268	ProductService.getAllItems()		13	2025-08-30 14:07:16.053571	N/A	N/A	anonymous	N/A	t	\N
6269	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	13	2025-08-30 14:07:22.885248	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6270	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	11	2025-08-30 14:07:41.683859	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6271	UserRepository.findByZemailAndZactive(..)	admin, 1, 	19	2025-08-30 14:08:50.170514	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6272	UserRepository.findByZemailAndZactive(..)	admin, 1, 	4	2025-08-30 14:08:51.49032	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6273	UserRepository.findByZemailAndZactive(..)	admin, 1, 	65	2025-08-30 14:08:55.439746	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6274	UserRepository.findByZemailAndZactive(..)	admin, 1, 	35	2025-08-30 14:09:04.722172	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6275	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	64	2025-08-30 14:09:54.652166	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6276	UserRepository.findByZemailAndZactive(..)	admin, 1, 	4	2025-08-30 14:09:58.741304	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6277	UserRepository.findByZemailAndZactive(..)	admin, 1, 	4	2025-08-30 14:10:03.86039	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6278	PartyRepository.findByXtype(..)	Customer, 	165	2025-08-30 14:18:41.507954	N/A	N/A	anonymous	N/A	t	\N
6279	PartyService.getAllCustomer(..)	Customer, 	224	2025-08-30 14:18:41.562008	N/A	N/A	anonymous	N/A	t	\N
6280	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-30 14:18:41.569009	N/A	N/A	anonymous	N/A	t	\N
6281	PartyService.getAllSupplier(..)	Supplier, 	5	2025-08-30 14:18:41.571009	N/A	N/A	anonymous	N/A	t	\N
6282	ListCrudRepository.findAll()		9	2025-08-30 14:18:41.582008	N/A	N/A	anonymous	N/A	t	\N
6283	ProductService.getAllItems()		11	2025-08-30 14:18:41.584009	N/A	N/A	anonymous	N/A	t	\N
6284	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	6	2025-08-30 14:19:33.785458	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6285	CrudRepository.save(..)	DatabaseLog(operationId=910, userId=current_user, timestamp=2025-08-30T20:19:33.814443900, table=users, column=zid, trn=tonoy, row=null, oldData=10000, newData=0), 	15	2025-08-30 14:19:33.838444	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6286	CrudRepository.save(..)	DatabaseLog(operationId=911, userId=current_user, timestamp=2025-08-30T20:19:33.841444, table=users, column=xwh, trn=tonoy, row=null, oldData=Overbridge, newData=Hotel Goli), 	3	2025-08-30 14:19:33.844444	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6337	PartyService.getAllCustomer(..)	Customer, 	282	2025-08-31 03:41:25.967074	N/A	N/A	anonymous	N/A	t	\N
6338	PartyRepository.findByXtype(..)	Supplier, 	5	2025-08-31 03:41:25.979075	N/A	N/A	anonymous	N/A	t	\N
6287	CrudRepository.save(..)	DatabaseLog(operationId=912, userId=current_user, timestamp=2025-08-30T20:19:33.846445200, table=users, column=xpassword, trn=tonoy, row=null, oldData=$2a$10$D3xD6UQ7f6Z8L5uR1Qx6DObQkJcO98SxQ0C9S1pxhRZzM7G6E7T9e, newData=$2a$10$3xfqRyK5pd0Rr/FIAYNEs.bof9gJ7DrcvSBxdyl8PXkEu4pe7IXFK), 	3	2025-08-30 14:19:33.84945	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6288	ChangeLogService.logChanges(..)	current_user, users, tonoy, null, User(zid=10000, zemail=tonoy, xpassword=$2a$10$D3xD6UQ7f6Z8L5uR1Qx6DObQkJcO98SxQ0C9S1pxhRZzM7G6E7T9e, xstaff=, zactive=1, roleid=null, xwh=Overbridge), User(zid=0, zemail=tonoy, xpassword=$2a$10$3xfqRyK5pd0Rr/FIAYNEs.bof9gJ7DrcvSBxdyl8PXkEu4pe7IXFK, xstaff=, zactive=1, roleid=null, xwh=Hotel Goli), 	48	2025-08-30 14:19:33.857444	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6289	CrudRepository.save(..)	User(zid=10000, zemail=tonoy, xpassword=$2a$10$3xfqRyK5pd0Rr/FIAYNEs.bof9gJ7DrcvSBxdyl8PXkEu4pe7IXFK, xstaff=, zactive=1, roleid=null, xwh=Hotel Goli), 	39	2025-08-30 14:19:33.900444	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6290	UsersService.save(..)	User(zid=10000, zemail=tonoy, xpassword=$2a$10$3xfqRyK5pd0Rr/FIAYNEs.bof9gJ7DrcvSBxdyl8PXkEu4pe7IXFK, xstaff=, zactive=1, roleid=null, xwh=Hotel Goli), 	43	2025-08-30 14:19:33.902445	/api/users	POST	su	0:0:0:0:0:0:0:1	t	\N
6291	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	13	2025-08-30 14:20:05.577445	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6292	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	4	2025-08-30 14:20:05.679194	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6293	UsersService.findByZemail(..)	tonoy, 	6	2025-08-30 14:20:05.681804	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6294	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	18	2025-08-30 14:20:05.709889	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6295	EmpService.findByZidAndXstaff(..)	10000, , 	28	2025-08-30 14:20:05.713564	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6296	BusinessRepository.findByZid(..)	10000, 	11	2025-08-30 14:20:05.729658	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6297	BusinessService.findByZid(..)	10000, 	17	2025-08-30 14:20:05.733304	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6298	PartyRepository.findByXtype(..)	Customer, 	164	2025-08-30 14:22:37.850946	N/A	N/A	anonymous	N/A	t	\N
6299	PartyService.getAllCustomer(..)	Customer, 	218	2025-08-30 14:22:37.902067	N/A	N/A	anonymous	N/A	t	\N
6300	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-30 14:22:37.909067	N/A	N/A	anonymous	N/A	t	\N
6301	PartyService.getAllSupplier(..)	Supplier, 	4	2025-08-30 14:22:37.910067	N/A	N/A	anonymous	N/A	t	\N
6302	ListCrudRepository.findAll()		7	2025-08-30 14:22:37.920067	N/A	N/A	anonymous	N/A	t	\N
6303	ProductService.getAllItems()		10	2025-08-30 14:22:37.922068	N/A	N/A	anonymous	N/A	t	\N
6304	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	10	2025-08-30 14:22:41.608523	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6305	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	6	2025-08-30 14:22:41.688525	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6306	UsersService.findByZemail(..)	tonoy, 	10	2025-08-30 14:22:41.692524	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6307	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	9	2025-08-30 14:22:41.707525	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6308	EmpService.findByZidAndXstaff(..)	10000, , 	15	2025-08-30 14:22:41.711524	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6309	BusinessRepository.findByZid(..)	10000, 	7	2025-08-30 14:22:41.722525	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6310	BusinessService.findByZid(..)	10000, 	10	2025-08-30 14:22:41.725524	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6311	PartyRepository.findByXtype(..)	Customer, 	111	2025-08-30 14:24:47.048185	N/A	N/A	anonymous	N/A	t	\N
6312	PartyService.getAllCustomer(..)	Customer, 	137	2025-08-30 14:24:47.072829	N/A	N/A	anonymous	N/A	t	\N
6313	PartyRepository.findByXtype(..)	Supplier, 	4	2025-08-30 14:24:47.08034	N/A	N/A	anonymous	N/A	t	\N
6314	PartyService.getAllSupplier(..)	Supplier, 	8	2025-08-30 14:24:47.08452	N/A	N/A	anonymous	N/A	t	\N
6315	ListCrudRepository.findAll()		7	2025-08-30 14:24:47.09552	N/A	N/A	anonymous	N/A	t	\N
6316	ProductService.getAllItems()		10	2025-08-30 14:24:47.097522	N/A	N/A	anonymous	N/A	t	\N
6317	PartyRepository.findByXtype(..)	Customer, 	97	2025-08-30 14:25:25.257425	N/A	N/A	anonymous	N/A	t	\N
6318	PartyService.getAllCustomer(..)	Customer, 	119	2025-08-30 14:25:25.277936	N/A	N/A	anonymous	N/A	t	\N
6319	PartyRepository.findByXtype(..)	Supplier, 	5	2025-08-30 14:25:25.287516	N/A	N/A	anonymous	N/A	t	\N
6320	PartyService.getAllSupplier(..)	Supplier, 	9	2025-08-30 14:25:25.291028	N/A	N/A	anonymous	N/A	t	\N
6321	ListCrudRepository.findAll()		9	2025-08-30 14:25:25.30503	N/A	N/A	anonymous	N/A	t	\N
6322	ProductService.getAllItems()		13	2025-08-30 14:25:25.308382	N/A	N/A	anonymous	N/A	t	\N
6323	PartyRepository.findByXtype(..)	Customer, 	211	2025-08-30 14:41:32.604341	N/A	N/A	anonymous	N/A	t	\N
6324	PartyService.getAllCustomer(..)	Customer, 	284	2025-08-30 14:41:32.674341	N/A	N/A	anonymous	N/A	t	\N
6325	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-30 14:41:32.681341	N/A	N/A	anonymous	N/A	t	\N
6326	PartyService.getAllSupplier(..)	Supplier, 	5	2025-08-30 14:41:32.68334	N/A	N/A	anonymous	N/A	t	\N
6327	ListCrudRepository.findAll()		10	2025-08-30 14:41:32.69634	N/A	N/A	anonymous	N/A	t	\N
6328	ProductService.getAllItems()		12	2025-08-30 14:41:32.698341	N/A	N/A	anonymous	N/A	t	\N
6329	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	9	2025-08-30 14:43:02.92909	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6330	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	4	2025-08-30 14:43:03.03109	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6331	UsersService.findByZemail(..)	tonoy, 	8	2025-08-30 14:43:03.035089	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6332	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	5	2025-08-30 14:43:03.044092	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6333	EmpService.findByZidAndXstaff(..)	10000, , 	8	2025-08-30 14:43:03.04709	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6334	BusinessRepository.findByZid(..)	10000, 	4	2025-08-30 14:43:03.054089	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6335	BusinessService.findByZid(..)	10000, 	7	2025-08-30 14:43:03.05609	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6336	PartyRepository.findByXtype(..)	Customer, 	208	2025-08-31 03:41:25.895071	N/A	N/A	anonymous	N/A	t	\N
6339	PartyService.getAllSupplier(..)	Supplier, 	10	2025-08-31 03:41:25.984075	N/A	N/A	anonymous	N/A	t	\N
6340	ListCrudRepository.findAll()		14	2025-08-31 03:41:26.005074	N/A	N/A	anonymous	N/A	t	\N
6341	ProductService.getAllItems()		19	2025-08-31 03:41:26.010073	N/A	N/A	anonymous	N/A	t	\N
6342	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	20	2025-08-31 03:41:33.047499	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6343	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	2	2025-08-31 03:41:33.385799	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6344	UsersService.findByZemail(..)	tonoy, 	118	2025-08-31 03:41:33.501798	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6345	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	169	2025-08-31 03:41:33.933207	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6346	EmpService.findByZidAndXstaff(..)	10000, , 	277	2025-08-31 03:41:34.041206	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6347	BusinessRepository.findByZid(..)	10000, 	29	2025-08-31 03:41:34.150207	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6348	BusinessService.findByZid(..)	10000, 	123	2025-08-31 03:41:34.243206	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6349	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	3	2025-08-31 03:42:00.781274	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6350	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	2	2025-08-31 03:42:00.848274	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6351	UsersService.findByZemail(..)	tonoy, 	5	2025-08-31 03:42:00.850273	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6352	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	1	2025-08-31 03:42:00.853273	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6353	EmpService.findByZidAndXstaff(..)	10000, , 	3	2025-08-31 03:42:00.855273	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6354	BusinessRepository.findByZid(..)	10000, 	1	2025-08-31 03:42:00.857273	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6355	BusinessService.findByZid(..)	10000, 	3	2025-08-31 03:42:00.859273	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6356	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	2	2025-08-31 03:42:21.181523	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6357	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	2	2025-08-31 03:42:21.250525	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6358	UsersService.findByZemail(..)	tonoy, 	4	2025-08-31 03:42:21.252525	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6359	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	2	2025-08-31 03:42:21.256526	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6360	EmpService.findByZidAndXstaff(..)	10000, , 	5	2025-08-31 03:42:21.259526	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6361	BusinessRepository.findByZid(..)	10000, 	3	2025-08-31 03:42:21.264525	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6362	BusinessService.findByZid(..)	10000, 	5	2025-08-31 03:42:21.266524	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6363	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	3	2025-08-31 03:51:03.153253	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6364	UserRepository.findByZemailAndZactive(..)	tonoy, 1, 	2	2025-08-31 03:51:03.246252	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6365	UsersService.findByZemail(..)	tonoy, 	4	2025-08-31 03:51:03.248252	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6366	EmployeeRepository.findByZidAndXstaff(..)	10000, , 	4	2025-08-31 03:51:03.255253	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6367	EmpService.findByZidAndXstaff(..)	10000, , 	5	2025-08-31 03:51:03.256253	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6368	BusinessRepository.findByZid(..)	10000, 	3	2025-08-31 03:51:03.261256	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6369	BusinessService.findByZid(..)	10000, 	5	2025-08-31 03:51:03.263254	/api/auth/login	POST	anonymousUser	0:0:0:0:0:0:0:1	t	\N
6370	PartyRepository.findByXtype(..)	Customer, 	148	2025-08-31 04:15:02.497603	N/A	N/A	anonymous	N/A	t	\N
6371	PartyService.getAllCustomer(..)	Customer, 	859	2025-08-31 04:15:03.206796	N/A	N/A	anonymous	N/A	t	\N
6372	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-31 04:15:03.419796	N/A	N/A	anonymous	N/A	t	\N
6373	PartyService.getAllSupplier(..)	Supplier, 	139	2025-08-31 04:15:03.555796	N/A	N/A	anonymous	N/A	t	\N
6374	ListCrudRepository.findAll()		6	2025-08-31 04:15:03.597795	N/A	N/A	anonymous	N/A	t	\N
6375	ProductService.getAllItems()		8	2025-08-31 04:15:03.599796	N/A	N/A	anonymous	N/A	t	\N
6376	PartyRepository.findByXtype(..)	Customer, 	77	2025-08-31 04:21:05.663937	N/A	N/A	anonymous	N/A	t	\N
6377	PartyService.getAllCustomer(..)	Customer, 	91	2025-08-31 04:21:05.676937	N/A	N/A	anonymous	N/A	t	\N
6378	PartyRepository.findByXtype(..)	Supplier, 	3	2025-08-31 04:21:05.682939	N/A	N/A	anonymous	N/A	t	\N
6379	PartyService.getAllSupplier(..)	Supplier, 	5	2025-08-31 04:21:05.68494	N/A	N/A	anonymous	N/A	t	\N
6380	ListCrudRepository.findAll()		4	2025-08-31 04:21:05.690937	N/A	N/A	anonymous	N/A	t	\N
6381	ProductService.getAllItems()		6	2025-08-31 04:21:05.692941	N/A	N/A	anonymous	N/A	t	\N
\.


--
-- TOC entry 5160 (class 0 OID 16560)
-- Dependencies: 221
-- Data for Name: business; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.business (zid, xname, xmadd, xtin, ximage, zaip, zauserid, ztime, zutime, zuuserid, xbin, xphone, xcontactphone) FROM stdin;
10000	Tuly Digital Studio	Jamalpur Sadar,Gatepar	TIN 1234565432	D:\\Spring\\35235ba3-e1a5-4266-8e69-91a301cc82e7_logo.png	\N	\N	\N	2025-02-12 00:33:24.907472	anonymousUser	BIN 1234565432	\N	01766959995
\.


--
-- TOC entry 5161 (class 0 OID 16565)
-- Dependencies: 222
-- Data for Name: cash_flows; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.cash_flows (ztime, zutime, zuuserid, zid, zauserid, xvoucher, xcus, xdate, xprime, xnote, xsign, xbalprime, xwh, xdatedue, xtype, xtypetrn, xgrnnum, xcur, xexch, xbase) FROM stdin;
2025-08-31 13:37:09.260434	\N	\N	10000	tonoy	GRN-000001	SUP-000004	2025-08-31	1000.0000	Payable from Purchase	-1	1000.0000	Hotel Goli	2025-08-31	Supplier	Purchase	GRN-000001	BDT	1.0000	1000.0000
2025-08-31 14:02:29.290584	\N	\N	10000	tonoy	PM--25000001	SUP-000004	2025-08-31	200.0000	Payment for Purchase	1	200.0000	Gate Par	2025-08-31	Supplier	Purchase	PM--25000001	BDT	1.0000	200.0000
2025-08-31 14:09:27.42815	\N	\N	10000	tonoy	INV-000002	CUS-000007	2025-08-31	1.0000	Receivable from Sales	-1	1.0000	Hotel Goli	2025-09-30	Customer	correction needed here	INV-000002	BDT	1.0000	1.0000
2025-08-31 14:19:43.331451	\N	\N	10000	tonoy	INV-000001	CUS-000006	2025-08-31	100.0000	Receivable from Sales	-1	100.0000	Hotel Goli	2025-09-30	Customer	correction needed here	INV-000001	BDT	1.0000	100.0000
2025-08-31 14:21:21.923179	\N	\N	10000	tonoy	00	CUS-000007	2025-08-31	2000.0000	Collection From Sales	-1	2000.0000	Hotel Goli	\N	Customer	Collection	COL-25000002	BDT	1.0000	2000.0000
2025-08-31 14:23:20.372304	\N	\N	10000	tonoy	SLR-000002	CUS-000008	2025-08-31	11110.0000	Receivable from Sales	-1	11110.0000	Hotel Goli	2025-09-30	Customer	correction needed here	SLR-000002	BDT	1.0000	11110.0000
2025-08-31 14:28:10.438876	\N	\N	10000	tonoy	CADJ25000001	CUS-000006	2025-08-31	200.0000	Customer Credit Adjustment	-1	200.0000	Hotel Goli	\N	Customer	Adjustment	CADJ25000001	BDT	1.0000	200.0000
\.


--
-- TOC entry 5191 (class 0 OID 33241)
-- Dependencies: 252
-- Data for Name: city; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.city (id, name, population) FROM stdin;
\.


--
-- TOC entry 5183 (class 0 OID 16670)
-- Dependencies: 244
-- Data for Name: codes; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.codes (ztime, zutime, zauserid, zuuserid, zid, xtype, xcode, xlong, zactive, xacc, xaccvat, xaccdisc, xaccait, xaccret, xaccpur, xaccwo, xprops, xmadd, xphone, xfax, xemail, xarea, xwh, xregion, xfield, xterritory, xhrc1, xdeptname, xtypeobj, xtrcode, xtargetshare, xpercent, xaccother, xtwh, xshiftimin, xshiftimout, xattimecon, xemptimeout, xincholiday, xtypestore, xproject, xaccreg, xaccdr, xacccash, xgtype, xvatrate, xmaxbal, xapplyat, xappleave, xservicetenure, xmonthlymax, xprofitcntrcat, xdivision, xdistrict, xprofitcntr) FROM stdin;
2024-12-25 11:05:17.661	2024-12-25 11:05:17.647	\N	\N	10000	Product Group	General Materials	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 11:38:31.422	2024-12-25 11:38:31.422	\N	\N	10000	Product Category	Electrical Items	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 14:58:43.232	2024-12-25 14:58:43.231	\N	\N	10000	Product Unit	Set	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 15:12:19.96	2024-12-25 15:12:19.947	\N	\N	10000	Product Unit	Kg	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 15:12:26.115	2024-12-25 15:12:26.115	\N	\N	10000	Product Unit	Pcs	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 15:12:31.108	2024-12-25 15:12:31.108	\N	\N	10000	Product Unit	Ltr	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 15:13:08.761	2024-12-25 15:13:08.761	\N	\N	10000	Product Group	Finished Goods	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2024-12-25 15:13:17.526	2024-12-25 15:13:17.526	\N	\N	10000	Product Group	Raw Materials	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:28:53.094	2025-01-02 05:28:53.094	\N	\N	10000	Department	Accounts	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:28:59.428	2025-01-02 05:28:59.428	\N	\N	10000	Department	Sales	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:29:06.173	2025-01-02 05:29:06.173	\N	\N	10000	Department	Procurement	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:29:15.095	2025-01-02 05:29:15.095	\N	\N	10000	Department	Combined	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:29:25.462	2025-01-02 05:29:25.461	\N	\N	10000	Department	N/A	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:29:34.635	2025-01-02 05:29:34.635	\N	\N	10000	Designation	Manager	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-02 05:29:46.591	2025-01-02 05:29:46.591	\N	\N	10000	Designation	General	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-04 07:56:00.751	2025-01-04 07:56:00.742	\N	\N	10000	Store	Gate Par	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-04 07:56:11.633	2025-01-04 07:56:11.633	\N	\N	10000	Store	Hotel Goli	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-04 07:56:22.882	2025-01-04 07:56:22.882	\N	\N	10000	Store	Overbridge	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-05 06:27:08.232	2025-01-05 06:27:08.227	\N	\N	10000	Status	Open	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-01-05 06:27:17.841	2025-01-05 06:27:17.841	\N	\N	10000	Status	Confirmed	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-03-03 07:35:16.799	\N	anonymousUser	\N	10000	Product Group	fhfhgfhgf	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:34:18.918	\N	tonoy	\N	10000	Product Unit	da	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
\.


--
-- TOC entry 5193 (class 0 OID 33248)
-- Dependencies: 254
-- Data for Name: country; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.country (id, name, population) FROM stdin;
\.


--
-- TOC entry 5164 (class 0 OID 16577)
-- Dependencies: 225
-- Data for Name: db_operation_logs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.db_operation_logs (log_id, table_name, column_name, record_id, old_value, new_value, operation_type, operation_timestamp, user_id) FROM stdin;
\.


--
-- TOC entry 5162 (class 0 OID 16570)
-- Dependencies: 223
-- Data for Name: dblog; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.dblog (operation_id, user_id, "timestamp", xtable, xcolumn, trn, "row", old_data, new_data) FROM stdin;
910	current_user	2025-08-30 14:19:33.814444	users	zid	tonoy	\N	10000	0
911	current_user	2025-08-30 14:19:33.841444	users	xwh	tonoy	\N	Overbridge	Hotel Goli
912	current_user	2025-08-30 14:19:33.846445	users	xpassword	tonoy	\N	$2a$10$D3xD6UQ7f6Z8L5uR1Qx6DObQkJcO98SxQ0C9S1pxhRZzM7G6E7T9e	$2a$10$3xfqRyK5pd0Rr/FIAYNEs.bof9gJ7DrcvSBxdyl8PXkEu4pe7IXFK
\.


--
-- TOC entry 5166 (class 0 OID 16584)
-- Dependencies: 227
-- Data for Name: employee; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.employee (ztime, zutime, zauserid, zuuserid, zid, xstaff, xname, xmadd, xpadd, xbirthdate, xdeptname, xdesignation, xmobile, xhomephone, xnid, is_active, xfile) FROM stdin;
\N	\N	\N	\N	10000	1001	Abdul Malek			\N	Accounts	Manager	12345678	12		f	\N
\N	2025-02-07 13:58:16.632	\N	anonymousUser	10000	1002	Sujon Mia Samal	test	test 2	\N	Procurement	General	11	12		f	D:\\Spring\\83b1a185-d1a0-4d05-9c5e-f1305acd95e7_fireme.jpg
2025-08-30 02:05:55.531	\N	1001	\N	10000	1003	Tonoy			\N						t	\N
\.


--
-- TOC entry 5167 (class 0 OID 16589)
-- Dependencies: 228
-- Data for Name: inventory; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inventory (ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate, xqty, xval, xvalpost, xdocnum, xdocrow, xnote, xsign, xunit, xrate, xbatch) FROM stdin;
2025-08-31 13:37:09.26	tonoy	10000	GR-000001	10003	Hotel Goli	2025-08-31	5	1000.00	0.00	GRN-000001	1		1	Kg	200.000	\N
2025-08-31 14:06:32.878	tonoy	10000	RTN-000001	10003	Hotel Goli	2025-08-31	2	0.00	0.00	RTN-000001	2		-1	Kg	0.000	\N
2025-08-31 14:09:27.428	tonoy	10000	SO--00000001	10003	Hotel Goli	2025-08-31	1	1.00	0.00	INV-000002	1		-1	Kg	1.000	\N
2025-08-31 14:19:43.331	tonoy	10000	SO--00000002	10003	Hotel Goli	2025-08-31	1	100.00	0.00	INV-000001	1		-1	Kg	100.000	\N
2025-08-31 14:23:20.372	tonoy	10000	SLR-00000001	10003	Hotel Goli	2025-08-31	10	11110.00	0.00	SLR-000002	1		1	Kg	1111.000	\N
\.


--
-- TOC entry 5168 (class 0 OID 16594)
-- Dependencies: 229
-- Data for Name: party; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.party (ztime, zutime, zauserid, zuuserid, zid, xcus, xorg, xmadd, xemail, xphone, xgcus, xgsup, xcontact, xtype, xcontactmobile, xgtype) FROM stdin;
\N	\N	\N	\N	10000	SUP-000005	Jamalpur Station Resturant	Dhaka\nDhaka	\N	017669239995	\N	\N		Supplier		Local
\N	\N	\N	\N	10000	CUS-000006	Roni Station	123456	\N	123456	\N	\N	1234567	Customer	1234567	Local
\N	\N	\N	\N	10000	SUP-006	Simanta Backery & Seets	Dhaka\nDhaka	\N	01766959945	\N	\N		Supplier		Local
\N	\N	\N	\N	10000	SUP-000004	Simanta Backery & Seets Nurundi	Jamalpur, Bangladesh	\N	01766959995	\N	\N	Rakibul hossain	Supplier	01766959995	Local
2025-01-16 06:25:05.789	2025-02-10 01:08:12.622	1001	anonymousUser	10000	CUS-000007	Nur Traders	Jamalpur, Dhaka,Bangladesh	\N	0178365287	\N	\N	Rakib	Customer	098765456	Local
\N	2025-08-31 07:33:39.113	\N	tonoy	10000	SUP-000007	babu bepari	2222222	\N	22	\N	\N	222222222	Supplier	222222222	Local
2025-08-31 07:33:54.552	\N	tonoy	\N	10000	CUS-000008	rumon	555555555	\N	55555	\N	\N	55555555	Customer	555555	Local
\.


--
-- TOC entry 5169 (class 0 OID 16599)
-- Dependencies: 230
-- Data for Name: paymentandcollection; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.paymentandcollection (ztime, zutime, zauserid, zuuserid, zid, xtrnnumber, xdate, xstatus, xref, xnote, xwh, xstatusap, xdiscf, xcus, xprepdate, xdiscamt, xtype, xlineamt) FROM stdin;
2025-08-31 07:43:11.846	\N	tonoy	\N	10000	PM--25000002	2025-08-31	Open	1232	d	Gate Par	Open	\N	SUP-000004	\N	\N	Payment	200.00
2025-08-31 07:44:13.733	\N	tonoy	\N	10000	PM--25000003	2025-08-31	Open	12	12	Gate Par	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:45:03.213	\N	tonoy	\N	10000	PM--25000004	2025-08-31	Open	12	12	Gate Par	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:45:36.923	\N	tonoy	\N	10000	PM--25000005	2025-08-31	Open	12	12	Gate Par	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:46:36.119	\N	tonoy	\N	10000	PM--25000006	2025-08-31	Open			Gate Par	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:46:57.169	\N	tonoy	\N	10000	PM--25000007	2025-08-31	Open			Gate Par	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:47:02.115	\N	tonoy	\N	10000	PM--25000008	2025-08-31	Open			Gate Par	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:47:41.288	\N	tonoy	\N	10000	PM--25000009	2025-08-31	Open	12	12	Overbridge	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:49:18.727	\N	tonoy	\N	10000	PM--25000010	2025-08-31	Open	12	12	Overbridge	Open	\N	SUP-000004	\N	\N	Payment	20.00
2025-08-31 07:50:51.57	\N	tonoy	\N	10000	PM--25000011	2025-08-31	Open			Hotel Goli	Open	\N	SUP-000004	\N	\N	Payment	2.00
2025-08-31 07:51:37.994	\N	tonoy	\N	10000	PM--25000012	2025-08-31	Open			Hotel Goli	Open	\N	SUP-000004	\N	\N	Payment	2.00
2025-08-31 07:52:01.401	\N	tonoy	\N	10000	PM--25000013	2025-08-31	Open			Hotel Goli	Open	\N	SUP-000004	\N	\N	Payment	23.00
2025-08-31 07:39:45.015	\N	tonoy	\N	10000	PM--25000001	2025-08-31	Confirmed			Gate Par	Confirmed	\N	SUP-000004	\N	\N	Payment	200.00
2025-08-31 08:20:07.049	\N	tonoy	\N	10000	COL-25000001	2025-08-31	Open	00		Hotel Goli	Open	\N	CUS-000007	\N	\N	Collection	2000.00
2025-08-31 08:21:19.935	\N	tonoy	\N	10000	COL-25000002	2025-08-31	Confirmed	00		Hotel Goli	Confirmed	\N	CUS-000007	\N	\N	Collection	2000.00
\.


--
-- TOC entry 5170 (class 0 OID 16604)
-- Dependencies: 231
-- Data for Name: permissions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.permissions (zid, name) FROM stdin;
10000	READ
10000	WRITE
10000	DELETE
\.


--
-- TOC entry 5171 (class 0 OID 16607)
-- Dependencies: 232
-- Data for Name: product; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.product (ztime, zutime, zauserid, zuuserid, zid, xitem, xdesc, xgitem, xcitem, xcatitem, xrate, xunitpur, xcost, xvatamt, xrateexp, xhscode, xunit, xlong, xtitem, xstype, xmrp, xdealerp, xpacking, xdisc, xdateeff, xdateexp, xspecification, xpackqty, zactive, xdiscstatus, xpsize, xpnature, xbrand, xcfpur, xcfsel, xcfiss, xunitsel, xunitiss, xshelf, xvatrate, xminrate, xminqty, xunitpck, xtype, xcus, xitmedept, xitemsubdept, xpackweightnet, xstocktype, xstockcat, xnote, xmaxqty, xprodnature, xitemnew, xitemserial, xyesno, xgenericname, xgenericdesc, xtypeobj, xsumtype, xdrugtype, xstrength, xroute, xwh, xbatmg, xorg, xreordqty, xtypeitem) FROM stdin;
2025-08-31 07:14:10.373	\N	tonoy	\N	10000	10001	Plate	Finished Goods	\N	Electrical Items	\N	Set	\N	\N	\N	\N	Set	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:15:25.767	\N	tonoy	\N	10000	10002	wwe	General Materials	\N		\N	Set	\N	\N	\N	\N	Set	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:18:27.171	\N	tonoy	\N	10000	10003	Test Item 1	Finished Goods	\N		\N	Set	\N	\N	\N	\N	Kg	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:19:03.182	\N	tonoy	\N	10000	10004	asdf 23213 	Raw Materials	\N	Electrical Items	\N	Pcs	\N	\N	\N	\N	Pcs	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:19:32.872	\N	tonoy	\N	10000	10005	1121212	General Materials	\N	Electrical Items	\N	Set	\N	\N	\N	\N	Set	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:22:25.907	\N	tonoy	\N	10000	10006	paf	Finished Goods	\N	Electrical Items	\N	Pcs	\N	\N	\N	\N	Kg	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:25:56.451	\N	tonoy	\N	10000	10007	2w3e	Finished Goods	\N		\N	Kg	\N	\N	\N	\N	Kg	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:30:14.841	\N	tonoy	\N	10000	10008	212121	Finished Goods	\N	Electrical Items	\N	Kg	\N	\N	\N	\N	Pcs	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
2025-08-31 07:33:09.739	\N	tonoy	\N	10000	10009	222212	General Materials	\N	Electrical Items	\N	Pcs	\N	\N	\N	\N	Set	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	1.00	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
\.


--
-- TOC entry 5172 (class 0 OID 16612)
-- Dependencies: 233
-- Data for Name: receivedetail; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.receivedetail (ztime, zutime, zauserid, zuuserid, zid, xgrnnum, xrow, xitem, xqtygrn, xrate, xlineamt, xrategrn) FROM stdin;
2025-08-31 07:34:55.078	\N	tonoy	\N	10000	GRN-000001	1	10003	5.00	200.00	1000.00	200.00
\.


--
-- TOC entry 5173 (class 0 OID 16617)
-- Dependencies: 234
-- Data for Name: receiveheader; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.receiveheader (ztime, zutime, zauserid, zuuserid, zid, xgrnnum, xdate, xstatusgrn, xref, xnote, xwh, xstatusap, xdiscf, xcus, xprepdate, xinvnum, xdiscamt, xtrnnum) FROM stdin;
2025-08-31 07:34:55.034	2025-08-31 13:37:09.26	tonoy	tonoy	10000	GRN-000001	2025-08-31	Confirmed			Hotel Goli	Confirmed	\N	SUP-000004	\N	\N	\N	\N
\.


--
-- TOC entry 5174 (class 0 OID 16622)
-- Dependencies: 235
-- Data for Name: resources; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.resources (zid, resource_id, resource_name, resource_url) FROM stdin;
\.


--
-- TOC entry 5175 (class 0 OID 16627)
-- Dependencies: 236
-- Data for Name: returndetail; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.returndetail (ztime, zutime, zauserid, zuuserid, zid, xtrnxnum, xrow, xitem, xqty, xrate, xlineamt) FROM stdin;
2025-08-31 07:53:09.057	\N	tonoy	\N	10000	RTN-000001	2	10003	2.00	0.00	0.00
2025-08-31 08:02:58.206	\N	tonoy	\N	10000	RTN-000002	1	10003	1.00	2.00	2.00
\.


--
-- TOC entry 5176 (class 0 OID 16632)
-- Dependencies: 237
-- Data for Name: returnheader; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.returnheader (ztime, zutime, zauserid, zuuserid, zid, xtrnxnum, xdate, xstatus, xref, xnote, xwh, xstatusap, xdiscf, xcus, xprepdate, xgrnnum) FROM stdin;
2025-08-31 08:02:58.191	2025-08-31 08:03:59.643	tonoy	tonoy	10000	RTN-000002	2025-08-31	Open			Hotel Goli	\N	\N	SUP-000004	\N	\N
2025-08-31 07:52:38.766	2025-08-31 14:06:32.878	tonoy	tonoy	10000	RTN-000001	2025-08-31	Confirmed			Hotel Goli	\N	\N	SUP-000004	\N	\N
\.


--
-- TOC entry 5177 (class 0 OID 16637)
-- Dependencies: 238
-- Data for Name: revinfo; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.revinfo (rev, revtstmp) FROM stdin;
\.


--
-- TOC entry 5188 (class 0 OID 16888)
-- Dependencies: 249
-- Data for Name: role_permits; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.role_permits (id, resource_name, role_id, can_add, can_update, can_delete, can_view, can_view_report) FROM stdin;
2	ORDERS	1	t	f	t	t	f
3	USERS	1	t	f	t	t	f
7	ORDERS	3	t	f	f	t	f
5	ORDERS	2	t	f	f	t	f
1	PRODUCTS	1	t	f	t	t	f
6	PRODUCTS	3	t	f	f	t	f
4	PRODUCTS	2	t	f	f	t	f
\.


--
-- TOC entry 5186 (class 0 OID 16868)
-- Dependencies: 247
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.roles (role_id, name) FROM stdin;
1	ADMIN
2	USER
3	INVENTORY
\.


--
-- TOC entry 5179 (class 0 OID 16649)
-- Dependencies: 240
-- Data for Name: salesdetail; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.salesdetail (ztime, zutime, zauserid, zuuserid, zid, xinvoicenumber, xrow, xitem, xqty, xrate, xlineamt, xsize) FROM stdin;
\N	\N	\N	\N	10000	INV-000001	1	10003	1.000	100.000	100.00	\N
\N	\N	\N	\N	10000	SLR-000001	1	10003	1.000	1.000	1.00	\N
\N	\N	\N	\N	10000	SLR-000002	1	10003	10.000	1111.000	11110.00	\N
\.


--
-- TOC entry 5180 (class 0 OID 16652)
-- Dependencies: 241
-- Data for Name: salesheader; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.salesheader (ztime, zutime, zauserid, zuuserid, zid, xinvoicenumber, xdate, xstatussales, xref, xnote, xwh, xstatusap, xdiscf, xcus, xprepdate, xdiscamt, xtype) FROM stdin;
2025-08-31 08:09:24.039	2025-08-31 14:09:27.428	tonoy	tonoy	10000	INV-000002	2025-08-31	Confirmed			Hotel Goli	Confirmed	\N	CUS-000007	\N	\N	Sales
2025-08-31 08:08:03.425	2025-08-31 14:19:43.331	tonoy	tonoy	10000	INV-000001	2025-08-31	Confirmed	12		Hotel Goli	Confirmed	\N	CUS-000006	\N	\N	Sales
2025-08-31 08:21:51.101	\N	tonoy	\N	10000	SLR-000001	2025-08-31	Open	124		Hotel Goli	\N	\N	CUS-000007	\N	\N	Sales Return
2025-08-31 08:23:19.019	2025-08-31 14:23:20.372	tonoy	tonoy	10000	SLR-000002	2025-08-31	Confirmed	001		Hotel Goli	Confirmed	\N	CUS-000008	\N	\N	Sales Return
\.


--
-- TOC entry 5181 (class 0 OID 16657)
-- Dependencies: 242
-- Data for Name: stockcheckview; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.stockcheckview (xitem, xwh, zid, xavail, xdesc, xgitem, xinhand, xlong, xmaxqty, xminqty, xunit, zorg) FROM stdin;
\.


--
-- TOC entry 5189 (class 0 OID 16922)
-- Dependencies: 250
-- Data for Name: user_permits; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.user_permits (id, resource_name, zemail, can_add, can_update, can_delete, can_view, can_view_report) FROM stdin;
8	PRODUCTS	1001	f	f	f	f	f
\.


--
-- TOC entry 5184 (class 0 OID 16675)
-- Dependencies: 245
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (ztime, zutime, zauserid, zuuserid, zid, zemail, xpassword, xrole, zactive, xlastlogdate, xwh, xstaff, roleid, xfile) FROM stdin;
\N	2025-01-10 11:15:29.201555	\N	anonymousUser	10000	admin	$2a$10$D3xD6UQ7f6Z8L5uR1Qx6DObQkJcO98SxQ0C9S1pxhRZzM7G6E7T9e	ADMIN	1	\N	\N	1	2	\N
\N	2025-08-30 14:19:33.879444	1001	su	10000	tonoy	$2a$10$3xfqRyK5pd0Rr/FIAYNEs.bof9gJ7DrcvSBxdyl8PXkEu4pe7IXFK	\N	1	\N	Hotel Goli		\N	\N
\.


--
-- TOC entry 5182 (class 0 OID 16667)
-- Dependencies: 243
-- Data for Name: v_trntype; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.v_trntype (xtype) FROM stdin;
Collection
Collection
Collection
Collection
Collection
Payment
Payment
Customer
Customer
Payment
Payment
Payment
Payment
Collection
Collection
Collection
Collection
Collection
Collection
Collection
Collection
Collection
Payment
\.


--
-- TOC entry 5209 (class 0 OID 0)
-- Dependencies: 220
-- Name: audittrail_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.audittrail_id_seq', 6381, true);


--
-- TOC entry 5210 (class 0 OID 0)
-- Dependencies: 251
-- Name: city_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.city_id_seq', 1, false);


--
-- TOC entry 5211 (class 0 OID 0)
-- Dependencies: 253
-- Name: country_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.country_id_seq', 1, true);


--
-- TOC entry 5212 (class 0 OID 0)
-- Dependencies: 224
-- Name: database_log_table_operation_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.database_log_table_operation_id_seq', 912, true);


--
-- TOC entry 5213 (class 0 OID 0)
-- Dependencies: 226
-- Name: db_operation_logs_log_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.db_operation_logs_log_id_seq', 2, true);


--
-- TOC entry 5214 (class 0 OID 0)
-- Dependencies: 239
-- Name: revinfo_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.revinfo_seq', 151, true);


--
-- TOC entry 5215 (class 0 OID 0)
-- Dependencies: 248
-- Name: role_permits_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.role_permits_id_seq', 8, true);


--
-- TOC entry 5216 (class 0 OID 0)
-- Dependencies: 246
-- Name: roles_role_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.roles_role_id_seq', 3, true);


--
-- TOC entry 5195 (class 0 OID 0)
-- Dependencies: 5194 5196
-- Data for Name: 19839; Type: BLOBS; Schema: -; Owner: postgres
--

BEGIN;

SELECT pg_catalog.lo_open('19839', 131072);
SELECT pg_catalog.lo_close(0);

COMMIT;

--
-- TOC entry 4946 (class 2606 OID 16688)
-- Name: adjustment adcol_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.adjustment
    ADD CONSTRAINT adcol_pkey PRIMARY KEY (zid, xtrnnumber);


--
-- TOC entry 4948 (class 2606 OID 16690)
-- Name: audittrail audittrail_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.audittrail
    ADD CONSTRAINT audittrail_pkey PRIMARY KEY (id);


--
-- TOC entry 4952 (class 2606 OID 16692)
-- Name: cash_flows cash_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cash_flows
    ADD CONSTRAINT cash_pkey PRIMARY KEY (zid, xvoucher);


--
-- TOC entry 4994 (class 2606 OID 33246)
-- Name: city city_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.city
    ADD CONSTRAINT city_pkey PRIMARY KEY (id);


--
-- TOC entry 4996 (class 2606 OID 33253)
-- Name: country country_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.country
    ADD CONSTRAINT country_pkey PRIMARY KEY (id);


--
-- TOC entry 4954 (class 2606 OID 16694)
-- Name: dblog database_log_table_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dblog
    ADD CONSTRAINT database_log_table_pkey PRIMARY KEY (operation_id);


--
-- TOC entry 4956 (class 2606 OID 16696)
-- Name: db_operation_logs db_operation_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.db_operation_logs
    ADD CONSTRAINT db_operation_logs_pkey PRIMARY KEY (log_id);


--
-- TOC entry 4963 (class 2606 OID 16698)
-- Name: party party_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party
    ADD CONSTRAINT party_pkey PRIMARY KEY (zid, xcus);


--
-- TOC entry 4967 (class 2606 OID 16700)
-- Name: paymentandcollection paycol_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.paymentandcollection
    ADD CONSTRAINT paycol_pkey PRIMARY KEY (zid, xtrnnumber);


--
-- TOC entry 4969 (class 2606 OID 16702)
-- Name: permissions permissions_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.permissions
    ADD CONSTRAINT permissions_name_key UNIQUE (name);


--
-- TOC entry 4978 (class 2606 OID 16704)
-- Name: salesheader pk; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.salesheader
    ADD CONSTRAINT pk PRIMARY KEY (zid, xinvoicenumber);


--
-- TOC entry 4958 (class 2606 OID 16706)
-- Name: employee pk_pdmst; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.employee
    ADD CONSTRAINT pk_pdmst PRIMARY KEY (zid, xstaff);


--
-- TOC entry 4982 (class 2606 OID 16708)
-- Name: codes pk_xcodes; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.codes
    ADD CONSTRAINT pk_xcodes PRIMARY KEY (zid, xcode, xtype);


--
-- TOC entry 4972 (class 2606 OID 16710)
-- Name: product pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.product
    ADD CONSTRAINT pkey PRIMARY KEY (zid, xitem);


--
-- TOC entry 4960 (class 2606 OID 16712)
-- Name: inventory pkey_zid_ximtrnnum; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inventory
    ADD CONSTRAINT pkey_zid_ximtrnnum PRIMARY KEY (zid, ximtrnnum);


--
-- TOC entry 4974 (class 2606 OID 16714)
-- Name: resources resources_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resources
    ADD CONSTRAINT resources_pkey PRIMARY KEY (zid, resource_id);


--
-- TOC entry 4976 (class 2606 OID 16716)
-- Name: revinfo revinfo_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.revinfo
    ADD CONSTRAINT revinfo_pkey PRIMARY KEY (rev);


--
-- TOC entry 4990 (class 2606 OID 16897)
-- Name: role_permits role_permits_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_permits
    ADD CONSTRAINT role_permits_pkey PRIMARY KEY (id);


--
-- TOC entry 4986 (class 2606 OID 16875)
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- TOC entry 4988 (class 2606 OID 16873)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (role_id);


--
-- TOC entry 4980 (class 2606 OID 16718)
-- Name: stockcheckview stockcheckview_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.stockcheckview
    ADD CONSTRAINT stockcheckview_pkey PRIMARY KEY (xitem, xwh, zid);


--
-- TOC entry 4992 (class 2606 OID 16932)
-- Name: user_permits user_permits_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_permits
    ADD CONSTRAINT user_permits_pkey PRIMARY KEY (id);


--
-- TOC entry 4984 (class 2606 OID 16722)
-- Name: users xusers_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT xusers_pkey PRIMARY KEY (zid, zemail);


--
-- TOC entry 4950 (class 2606 OID 16724)
-- Name: business zbusiness_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.business
    ADD CONSTRAINT zbusiness_pkey PRIMARY KEY (zid);


--
-- TOC entry 4964 (class 1259 OID 16725)
-- Name: fki_cus_fkey; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX fki_cus_fkey ON public.paymentandcollection USING btree (xcus, zid);


--
-- TOC entry 4970 (class 1259 OID 16726)
-- Name: fki_fkey; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX fki_fkey ON public.product USING btree (zid);


--
-- TOC entry 4961 (class 1259 OID 16727)
-- Name: fki_party_fkey; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX fki_party_fkey ON public.party USING btree (zid);


--
-- TOC entry 4965 (class 1259 OID 16728)
-- Name: paycol_cus_zid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX paycol_cus_zid ON public.paymentandcollection USING btree (xcus, zid);


--
-- TOC entry 4997 (class 2606 OID 16729)
-- Name: adjustment adcol_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.adjustment
    ADD CONSTRAINT adcol_fk FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid);


--
-- TOC entry 4998 (class 2606 OID 16734)
-- Name: adjustment cus_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.adjustment
    ADD CONSTRAINT cus_fkey FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid);


--
-- TOC entry 5004 (class 2606 OID 16739)
-- Name: paymentandcollection cus_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.paymentandcollection
    ADD CONSTRAINT cus_fkey FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid) NOT VALID;


--
-- TOC entry 5011 (class 2606 OID 16898)
-- Name: role_permits fk_role; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_permits
    ADD CONSTRAINT fk_role FOREIGN KEY (role_id) REFERENCES public.roles(role_id) ON DELETE CASCADE;


--
-- TOC entry 5009 (class 2606 OID 16744)
-- Name: codes fk_xcodes_zid; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.codes
    ADD CONSTRAINT fk_xcodes_zid FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- TOC entry 5010 (class 2606 OID 16754)
-- Name: users fk_zbusiness; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fk_zbusiness FOREIGN KEY (zid) REFERENCES public.business(zid) ON DELETE CASCADE;


--
-- TOC entry 5001 (class 2606 OID 16759)
-- Name: employee fk_zbusiness; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.employee
    ADD CONSTRAINT fk_zbusiness FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- TOC entry 5007 (class 2606 OID 16769)
-- Name: resources fk_zbusiness; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resources
    ADD CONSTRAINT fk_zbusiness FOREIGN KEY (zid) REFERENCES public.business(zid) ON DELETE CASCADE;


--
-- TOC entry 4999 (class 2606 OID 16774)
-- Name: cash_flows fk_zid; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cash_flows
    ADD CONSTRAINT fk_zid FOREIGN KEY (zid) REFERENCES public.business(zid);


--
-- TOC entry 5008 (class 2606 OID 16779)
-- Name: salesheader fk_zid-; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.salesheader
    ADD CONSTRAINT "fk_zid-" FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- TOC entry 5006 (class 2606 OID 16784)
-- Name: product fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.product
    ADD CONSTRAINT fkey FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- TOC entry 5002 (class 2606 OID 16789)
-- Name: inventory inv_item; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inventory
    ADD CONSTRAINT inv_item FOREIGN KEY (xitem, zid) REFERENCES public.product(xitem, zid) NOT VALID;


--
-- TOC entry 5003 (class 2606 OID 16794)
-- Name: party party_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.party
    ADD CONSTRAINT party_fkey FOREIGN KEY (zid) REFERENCES public.business(zid) NOT VALID;


--
-- TOC entry 5005 (class 2606 OID 16799)
-- Name: paymentandcollection paycol_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.paymentandcollection
    ADD CONSTRAINT paycol_fk FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid) NOT VALID;


--
-- TOC entry 5000 (class 2606 OID 16804)
-- Name: cash_flows xcus; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cash_flows
    ADD CONSTRAINT xcus FOREIGN KEY (xcus, zid) REFERENCES public.party(xcus, zid) NOT VALID;


-- Completed on 2025-08-31 14:31:32

--
-- PostgreSQL database dump complete
--

