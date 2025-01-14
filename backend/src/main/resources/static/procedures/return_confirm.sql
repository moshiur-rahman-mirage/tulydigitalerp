CREATE OR REPLACE PROCEDURE public.return_confirm(
    IN v_zid integer,
    IN v_user character varying,
    IN v_returnnum character varying,
    IN v_date date,
    IN v_wh character varying,
    IN v_trnlength integer
)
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
    v_stock DECIMAL(20,4) := 0;
    v_product_name VARCHAR(255); -- Variable to store product name
    result_cursor refcursor;
BEGIN
    -- Start a transaction
    BEGIN
        -- Check if the return is already confirmed
        IF EXISTS (SELECT 1 FROM returnheader WHERE zid = v_zid AND xtrnxnum = v_returnnum AND COALESCE(xstatus, '') <> 'Confirmed') THEN
            -- Open cursor to fetch details
            OPEN result_cursor FOR
            SELECT a.xrow, a.xitem, c.xunit, a.xqty, a.xrate, a.xlineamt, COALESCE(c.xcfpur, 0)
            FROM returndetail a
            JOIN product c ON a.zid = c.zid AND a.xitem = c.xitem
            WHERE a.zid = v_zid AND a.xtrnxnum = v_returnnum;

            -- Fetch the first row
            FETCH result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;

            -- Process each row
            WHILE FOUND LOOP
                -- Calculate the total stock for the given item and warehouse
                -- Fetch product name (xdesc) along with stock

				select xdesc into v_product_name from product where zid=v_zid and xitem=v_item;
				
                SELECT COALESCE(SUM(a.xqty * a.xsign), 0)
                INTO  v_stock
                FROM inventory a
                WHERE a.zid = v_zid AND a.xwh = v_wh AND a.xitem = v_item;

                -- Check if the requested quantity is greater than the available stock
                IF v_qtygrn < v_stock THEN
                    -- Process the item (sufficient stock)
                    -- Calculate total quantity and rate
                    V_totqty := V_qtygrn * COALESCE(V_cfpur, 1);
                    V_rate := ROUND((V_lineamt / V_totqty)::NUMERIC, 4);

                    -- Generate transaction number
                    V_trn := generate_transaction_number('inventory', 'ximtrnnum', 'RTN-', 6);

                    -- Insert into inventory
                    INSERT INTO inventory (ztime, zauserid, zid, ximtrnnum, xitem, xwh, xdate, xqty, xval, xvalpost, xdocnum, xdocrow, xnote, xsign, xunit, xrate)
                    VALUES (NOW(), v_user, v_zid, V_trn, V_item, v_wh, v_date, V_totqty, V_lineamt, 0, v_returnnum, V_row, '', -1, V_unitpur, V_rate);
                ELSE
                    -- Fail immediately if any item does not have sufficient stock
                    RAISE EXCEPTION 'Insufficient stock for item % (Product: %). Requested: %, Available: % END_ERROR', V_item, v_product_name, v_qtygrn, v_stock;
                END IF;

                -- Fetch the next row
                FETCH NEXT FROM result_cursor INTO V_row, V_item, V_unitpur, V_qtygrn, V_rate, V_lineamt, V_cfpur;
            END LOOP;

            -- Close the cursor
            CLOSE result_cursor;

            -- Update returnheader status
            UPDATE returnheader
            SET xstatus = 'Confirmed', zutime = NOW(), zuuserid = v_user
            WHERE zid = v_zid AND xtrnxnum = v_returnnum;

            -- Call return_to_receivable if applicable
            IF EXISTS (SELECT 1 FROM returnheader WHERE zid = v_zid AND xtrnxnum = v_returnnum AND COALESCE(xstatusap, 'Open') <> 'Confirmed') THEN
                CALL return_to_receivable(v_zid, v_user, v_returnnum);
            END IF;
        ELSE
            -- Return is already confirmed
            RAISE NOTICE 'Return % is already confirmed.', v_returnnum;
        END IF;

        -- Commit the transaction if no errors occur
        COMMIT;
    EXCEPTION
        WHEN OTHERS THEN
            -- Rollback the transaction in case of any error
            ROLLBACK;
            -- Re-raise the exception to propagate the error
            RAISE EXCEPTION 'Raised Exception: %', SQLERRM;
    END;
END;
$BODY$;
ALTER PROCEDURE public.return_confirm(integer, character varying, character varying, date, character varying, integer)
    OWNER TO postgres;