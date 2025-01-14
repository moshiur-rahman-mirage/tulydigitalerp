-- PROCEDURE: public.receive_confirm(integer, character varying, character varying, date, character varying, integer)

-- DROP PROCEDURE IF EXISTS public.receive_confirm(integer, character varying, character varying, date, character varying, integer);

CREATE OR REPLACE PROCEDURE public.receive_confirm(
	IN v_zid integer,
	IN v_user character varying,
	IN v_grnnum character varying,
	IN v_date date,
	IN v_wh character varying,
	IN v_trnlength integer)
LANGUAGE 'plpgsql'
AS $BODY$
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
    result_cursor refcursor;
BEGIN
    -- Check if the GRN is not already confirmed
    IF EXISTS (SELECT 1 FROM receiveheader WHERE zid = V_zid AND xgrnnum = V_grnnum AND coalesce(xstatusgrn,'') <> 'Confirmed') THEN
        -- Open cursor to fetch details
        OPEN result_cursor FOR
        SELECT a.xrow, a.xitem, c.xunit, a.xqtygrn, a.xrategrn, a.xlineamt, COALESCE(c.xcfpur, 0)
               
        FROM receivedetail a
        JOIN product c ON a.zid = c.zid AND a.xitem = c.xitem
        WHERE a.zid = V_zid AND a.xgrnnum = V_grnnum;

        -- Fetch the first row
        FETCH result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn,  V_rate, V_lineamt, V_cfpur;

        -- Process each row
        WHILE FOUND LOOP
            -- Calculate total quantity and rate
            V_totqty := V_qtygrn * COALESCE(V_cfpur, 1);
            V_rate := ROUND((V_lineamt / V_totqty)::NUMERIC, 4);

            -- Generate transaction number
            V_trn := generate_transaction_number('inventory', 'ximtrnnum', 'GR-', 6);

            -- Insert into inventory
            INSERT INTO inventory (ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate, xqty, xval, xvalpost, xdocnum, xdocrow, xnote, xsign, xunit, xrate)
            VALUES (NOW(), V_user, V_zid, V_trn, V_item, V_wh, V_date, V_totqty, V_lineamt, 0, V_grnnum, V_row, '', 1, V_unitpur, V_rate);

            -- Fetch the next row
            FETCH NEXT FROM result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;
        END LOOP;

        -- Close the cursor
        CLOSE result_cursor;

        -- Update receiveheader status
        UPDATE receiveheader
        SET xstatusgrn = 'Confirmed', zutime = NOW(), zuuserid = V_user
        WHERE zid = V_zid AND xgrnnum = V_grnnum;

        -- Call receive_to_payable if applicable
        IF EXISTS (SELECT 1 FROM receiveheader WHERE zid = V_zid AND xgrnnum = V_grnnum AND xstatusgrn = 'Confirmed' AND coalesce(xstatusap, 'Open') <> 'Confirmed') THEN
            CALL receive_to_payable(V_zid, V_user, V_grnnum);
        END IF;
    ELSE
        -- GRN is already confirmed
        RAISE NOTICE 'GRN % is already confirmed.', V_grnnum;
    END IF;
EXCEPTION
    WHEN OTHERS THEN
        -- Handle errors
        RAISE EXCEPTION 'Error in receive_confirm: %', SQLERRM;
END;
$BODY$;
ALTER PROCEDURE public.receive_confirm(integer, character varying, character varying, date, character varying, integer)
    OWNER TO postgres;
