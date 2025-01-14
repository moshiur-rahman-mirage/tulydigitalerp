-- PROCEDURE: public.return_to_receivable(integer, character varying, character varying)

-- DROP PROCEDURE IF EXISTS public.return_to_receivable(integer, character varying, character varying);

CREATE OR REPLACE PROCEDURE public.return_to_receivable(
	IN v_zid integer,
	IN v_user character varying,
	IN v_returnnum character varying)
LANGUAGE 'plpgsql'
AS $BODY$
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
            V_wh, V_datedue, V_type, 'Purchase Return',  
            v_returnnum, 'BDT', 1, V_totamt
        );

        -- Update returnheader status
        UPDATE returnheader
        SET xstatusap = 'Confirmed'
        WHERE zid = V_zid AND xtrnxnum = v_returnnum;
    END IF;
END;
$BODY$;
ALTER PROCEDURE public.return_to_receivable(integer, character varying, character varying)
    OWNER TO postgres;
