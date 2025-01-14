-- PROCEDURE: public.receive_to_payable(integer, character varying, character varying)

-- DROP PROCEDURE IF EXISTS public.receive_to_payable(integer, character varying, character varying);

CREATE OR REPLACE PROCEDURE public.receive_to_payable(
	IN v_zid integer,
	IN v_user character varying,
	IN v_grnnum character varying)
LANGUAGE 'plpgsql'
AS $BODY$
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
                V_wh, V_datedue, V_type,  'Purchase',  
                V_grnnum, 'BDT', 1, V_totamt
            );

            UPDATE receiveheader
            SET xstatusap = 'Confirmed'
            WHERE zid = V_zid AND xgrnnum = V_grnnum;

        END IF;

END;
$BODY$;
ALTER PROCEDURE public.receive_to_payable(integer, character varying, character varying)
    OWNER TO postgres;
