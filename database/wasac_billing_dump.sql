--
-- PostgreSQL database dump
--

-- Dumped from database version 17.1
-- Dumped by pg_dump version 17.1

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

ALTER TABLE IF EXISTS ONLY public.customers DROP CONSTRAINT IF EXISTS fkrh1g1a20omjmn6kurd35o3eit;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS fkoy9sc2dmxj2qwjeiiilf3yuxp;
ALTER TABLE IF EXISTS ONLY public.meter_readings DROP CONSTRAINT IF EXISTS fknalaulqjlf29g1dlukdeyg0g4;
ALTER TABLE IF EXISTS ONLY public.user_roles DROP CONSTRAINT IF EXISTS fkhfh9dx7w3ubf1co1vdev94g3f;
ALTER TABLE IF EXISTS ONLY public.user_roles DROP CONSTRAINT IF EXISTS fkh8ciramu9cc9q3qcqiv4ue8a6;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS fkfes5685l6y4urtsc0cq3cobo1;
ALTER TABLE IF EXISTS ONLY public.meters DROP CONSTRAINT IF EXISTS fkdgg79dhtsr0eumbce7ipw58lj;
ALTER TABLE IF EXISTS ONLY public.payments DROP CONSTRAINT IF EXISTS fk9565r6579khpdjxnyla0l2ycd;
ALTER TABLE IF EXISTS ONLY public.tariff_tiers DROP CONSTRAINT IF EXISTS fk90xk77nst2f05cmrod4d5q42h;
ALTER TABLE IF EXISTS ONLY public.notifications DROP CONSTRAINT IF EXISTS fk30dp6ycner3dgso3scgc9vghy;
ALTER TABLE IF EXISTS ONLY public.notifications DROP CONSTRAINT IF EXISTS fk28wkse7ifkf33ani76n85rglf;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS fk1rtnpgvhs9hqthvu89tl36fe7;
DROP TRIGGER IF EXISTS trg_bill_paid ON public.bills;
DROP TRIGGER IF EXISTS trg_bill_generated ON public.bills;
DROP INDEX IF EXISTS public.idx_users_email;
DROP INDEX IF EXISTS public.idx_reading_meter;
DROP INDEX IF EXISTS public.idx_payments_reference;
DROP INDEX IF EXISTS public.idx_payments_bill;
DROP INDEX IF EXISTS public.idx_otp_email_verified;
DROP INDEX IF EXISTS public.idx_otp_email;
DROP INDEX IF EXISTS public.idx_notifications_customer;
DROP INDEX IF EXISTS public.idx_meters_number;
DROP INDEX IF EXISTS public.idx_meters_customer;
DROP INDEX IF EXISTS public.idx_customers_national_id;
DROP INDEX IF EXISTS public.idx_customers_email;
DROP INDEX IF EXISTS public.idx_bills_status;
DROP INDEX IF EXISTS public.idx_bills_reference;
DROP INDEX IF EXISTS public.idx_bills_customer;
ALTER TABLE IF EXISTS ONLY public.users DROP CONSTRAINT IF EXISTS users_pkey;
ALTER TABLE IF EXISTS ONLY public.user_roles DROP CONSTRAINT IF EXISTS user_roles_pkey;
ALTER TABLE IF EXISTS ONLY public.meter_readings DROP CONSTRAINT IF EXISTS uq_reading_meter_period;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS uq_bill_meter_period;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS ukr8xti75s6pn2w6ymbjabs1qkn;
ALTER TABLE IF EXISTS ONLY public.roles DROP CONSTRAINT IF EXISTS ukofx66keruapi6vyqpv6f2or37;
ALTER TABLE IF EXISTS ONLY public.meters DROP CONSTRAINT IF EXISTS ukk56j5m520o5me94hml3y3u772;
ALTER TABLE IF EXISTS ONLY public.taxes DROP CONSTRAINT IF EXISTS ukgyniov5vtk145hn4ou2ry850s;
ALTER TABLE IF EXISTS ONLY public.customers DROP CONSTRAINT IF EXISTS ukeuat1oase6eqv195jvb71a93s;
ALTER TABLE IF EXISTS ONLY public.customers DROP CONSTRAINT IF EXISTS uke9mc7sqi5m0vi278e2h2tmioe;
ALTER TABLE IF EXISTS ONLY public.penalties DROP CONSTRAINT IF EXISTS ukcvkh0d9gjnq2pad3qxgygbag9;
ALTER TABLE IF EXISTS ONLY public.users DROP CONSTRAINT IF EXISTS uk6dotkott2kjsp8vw4d0m25fb7;
ALTER TABLE IF EXISTS ONLY public.payments DROP CONSTRAINT IF EXISTS uk4jacl30fsqtdp5mhmg5wnvn7q;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS uk2dw0v70ntv7lky5j1a93q4j5s;
ALTER TABLE IF EXISTS ONLY public.taxes DROP CONSTRAINT IF EXISTS taxes_pkey;
ALTER TABLE IF EXISTS ONLY public.tariffs DROP CONSTRAINT IF EXISTS tariffs_pkey;
ALTER TABLE IF EXISTS ONLY public.tariff_tiers DROP CONSTRAINT IF EXISTS tariff_tiers_pkey;
ALTER TABLE IF EXISTS ONLY public.roles DROP CONSTRAINT IF EXISTS roles_pkey;
ALTER TABLE IF EXISTS ONLY public.penalties DROP CONSTRAINT IF EXISTS penalties_pkey;
ALTER TABLE IF EXISTS ONLY public.payments DROP CONSTRAINT IF EXISTS payments_pkey;
ALTER TABLE IF EXISTS ONLY public.otp_verifications DROP CONSTRAINT IF EXISTS otp_verifications_pkey;
ALTER TABLE IF EXISTS ONLY public.notifications DROP CONSTRAINT IF EXISTS notifications_pkey;
ALTER TABLE IF EXISTS ONLY public.meters DROP CONSTRAINT IF EXISTS meters_pkey;
ALTER TABLE IF EXISTS ONLY public.meter_readings DROP CONSTRAINT IF EXISTS meter_readings_pkey;
ALTER TABLE IF EXISTS ONLY public.customers DROP CONSTRAINT IF EXISTS customers_pkey;
ALTER TABLE IF EXISTS ONLY public.bills DROP CONSTRAINT IF EXISTS bills_pkey;
DROP TABLE IF EXISTS public.users;
DROP TABLE IF EXISTS public.user_roles;
DROP TABLE IF EXISTS public.taxes;
DROP TABLE IF EXISTS public.tariffs;
DROP TABLE IF EXISTS public.tariff_tiers;
DROP TABLE IF EXISTS public.roles;
DROP TABLE IF EXISTS public.penalties;
DROP TABLE IF EXISTS public.payments;
DROP TABLE IF EXISTS public.otp_verifications;
DROP TABLE IF EXISTS public.notifications;
DROP TABLE IF EXISTS public.meters;
DROP TABLE IF EXISTS public.meter_readings;
DROP TABLE IF EXISTS public.customers;
DROP TABLE IF EXISTS public.bills;
DROP FUNCTION IF EXISTS public.fn_notify_bill_paid();
DROP FUNCTION IF EXISTS public.fn_notify_bill_generated();
DROP FUNCTION IF EXISTS public.fn_apply_payment(p_bill_id bigint, p_amount numeric);
-- *not* dropping schema, since initdb creates it
--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

-- *not* creating schema, since initdb creates it


--
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON SCHEMA public IS '';


--
-- Name: fn_apply_payment(bigint, numeric); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_apply_payment(p_bill_id bigint, p_amount numeric) RETURNS character varying
    LANGUAGE plpgsql
    AS $$
DECLARE
  v_total numeric; v_paid numeric; v_new_paid numeric; v_outstanding numeric; v_status varchar;
BEGIN
  SELECT total_amount, amount_paid INTO v_total, v_paid FROM bills WHERE id = p_bill_id FOR UPDATE;
  v_new_paid := v_paid + p_amount;
  v_outstanding := v_total - v_new_paid;
  IF v_outstanding <= 0 THEN
    v_outstanding := 0; v_status := 'PAID';
  ELSE
    v_status := 'PARTIALLY_PAID';
  END IF;
  UPDATE bills SET amount_paid = v_new_paid, outstanding_balance = v_outstanding,
    status = v_status, updated_at = now(), version = version + 1
  WHERE id = p_bill_id;
  RETURN v_status;
END;
$$;


--
-- Name: fn_notify_bill_generated(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_notify_bill_generated() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE cname text;
BEGIN
  SELECT full_name INTO cname FROM customers WHERE id = NEW.customer_id;
  INSERT INTO notifications(created_at, updated_at, version, customer_id, bill_id, message, notification_type, read_flag)
  VALUES (now(), now(), 0, NEW.customer_id, NEW.id,
    'Dear ' || cname || ', Your ' || to_char(NEW.billing_month, 'FM00') || '/' || NEW.billing_year ||
    ' utility bill of ' || trim(to_char(NEW.total_amount, 'FM999999990.00')) ||
    ' FRW has been successfully processed.',
    'BILL_GENERATED', false);
  RETURN NEW;
END;
$$;


--
-- Name: fn_notify_bill_paid(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_notify_bill_paid() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
DECLARE cname text;
BEGIN
  IF NEW.status = 'PAID' AND (OLD.status IS DISTINCT FROM 'PAID') THEN
    SELECT full_name INTO cname FROM customers WHERE id = NEW.customer_id;
    INSERT INTO notifications(created_at, updated_at, version, customer_id, bill_id, message, notification_type, read_flag)
    VALUES (now(), now(), 0, NEW.customer_id, NEW.id,
      'Dear ' || cname || ', Your ' || to_char(NEW.billing_month, 'FM00') || '/' || NEW.billing_year ||
      ' utility bill of ' || trim(to_char(NEW.total_amount, 'FM999999990.00')) ||
      ' FRW has been fully paid. Thank you.',
      'BILL_PAID', false);
  END IF;
  RETURN NEW;
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: bills; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bills (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    amount_paid numeric(14,2) NOT NULL,
    approved_by character varying(255),
    bill_reference character varying(30) NOT NULL,
    billing_month integer NOT NULL,
    billing_year integer NOT NULL,
    consumption numeric(14,2) NOT NULL,
    due_date date NOT NULL,
    outstanding_balance numeric(14,2) NOT NULL,
    penalty_amount numeric(12,2) NOT NULL,
    service_charge numeric(12,2) NOT NULL,
    status character varying(20) NOT NULL,
    tariff_amount numeric(14,2) NOT NULL,
    tax_amount numeric(12,2) NOT NULL,
    total_amount numeric(14,2) NOT NULL,
    customer_id bigint NOT NULL,
    meter_id bigint NOT NULL,
    reading_id bigint,
    CONSTRAINT bills_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'PARTIALLY_PAID'::character varying, 'PAID'::character varying, 'OVERDUE'::character varying])::text[])))
);


--
-- Name: bills_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.bills ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.bills_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: customers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.customers (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    address character varying(255) NOT NULL,
    email character varying(255) NOT NULL,
    full_name character varying(255) NOT NULL,
    national_id character varying(16) NOT NULL,
    phone character varying(10) NOT NULL,
    status character varying(20) NOT NULL,
    user_id bigint,
    CONSTRAINT customers_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'INACTIVE'::character varying])::text[])))
);


--
-- Name: customers_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.customers ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.customers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: meter_readings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.meter_readings (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    billing_month integer NOT NULL,
    billing_year integer NOT NULL,
    consumption numeric(14,2) NOT NULL,
    current_reading numeric(14,2) NOT NULL,
    previous_reading numeric(14,2) NOT NULL,
    reading_date date NOT NULL,
    meter_id bigint NOT NULL
);


--
-- Name: meter_readings_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.meter_readings ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.meter_readings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: meters; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.meters (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    billing_type character varying(20) NOT NULL,
    installation_date date NOT NULL,
    meter_number character varying(30) NOT NULL,
    meter_type character varying(20) NOT NULL,
    status character varying(20) NOT NULL,
    customer_id bigint NOT NULL,
    CONSTRAINT meters_billing_type_check CHECK (((billing_type)::text = ANY ((ARRAY['PREPAID'::character varying, 'POSTPAID'::character varying])::text[]))),
    CONSTRAINT meters_meter_type_check CHECK (((meter_type)::text = ANY ((ARRAY['WATER'::character varying, 'ELECTRICITY'::character varying])::text[]))),
    CONSTRAINT meters_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'INACTIVE'::character varying])::text[])))
);


--
-- Name: meters_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.meters ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.meters_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: notifications; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notifications (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    message character varying(1000) NOT NULL,
    notification_type character varying(40),
    read_flag boolean NOT NULL,
    bill_id bigint,
    customer_id bigint NOT NULL
);


--
-- Name: notifications_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.notifications ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.notifications_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: otp_verifications; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.otp_verifications (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    email character varying(255) NOT NULL,
    expires_at timestamp(6) without time zone NOT NULL,
    otp character varying(10) NOT NULL,
    verified boolean NOT NULL
);


--
-- Name: otp_verifications_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.otp_verifications ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.otp_verifications_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: payments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.payments (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    amount_paid numeric(14,2) NOT NULL,
    payment_date date NOT NULL,
    payment_method character varying(20) NOT NULL,
    payment_reference character varying(30) NOT NULL,
    recorded_by character varying(255),
    bill_id bigint NOT NULL,
    CONSTRAINT payments_payment_method_check CHECK (((payment_method)::text = ANY ((ARRAY['CASH'::character varying, 'MOBILE_MONEY'::character varying, 'BANK_TRANSFER'::character varying, 'CARD'::character varying])::text[])))
);


--
-- Name: payments_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.payments ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.payments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: penalties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.penalties (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    active boolean NOT NULL,
    grace_period_days integer NOT NULL,
    name character varying(50) NOT NULL,
    penalty_type character varying(20) NOT NULL,
    penalty_value numeric(12,2) NOT NULL,
    CONSTRAINT penalties_penalty_type_check CHECK (((penalty_type)::text = ANY ((ARRAY['PERCENTAGE'::character varying, 'FIXED'::character varying])::text[])))
);


--
-- Name: penalties_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.penalties ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.penalties_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.roles (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    name character varying(50) NOT NULL,
    CONSTRAINT roles_name_check CHECK (((name)::text = ANY ((ARRAY['ROLE_ADMIN'::character varying, 'ROLE_OPERATOR'::character varying, 'ROLE_FINANCE'::character varying, 'ROLE_CUSTOMER'::character varying])::text[])))
);


--
-- Name: roles_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.roles ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: tariff_tiers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tariff_tiers (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    from_unit numeric(14,2) NOT NULL,
    rate_per_unit numeric(12,4) NOT NULL,
    to_unit numeric(14,2),
    tariff_id bigint NOT NULL
);


--
-- Name: tariff_tiers_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.tariff_tiers ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.tariff_tiers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: tariffs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tariffs (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    active boolean NOT NULL,
    effective_date date NOT NULL,
    fixed_service_charge numeric(12,2) NOT NULL,
    rate_per_unit numeric(12,4),
    tariff_type character varying(20) NOT NULL,
    tariff_version integer NOT NULL,
    utility_type character varying(20) NOT NULL,
    CONSTRAINT tariffs_tariff_type_check CHECK (((tariff_type)::text = ANY ((ARRAY['FLAT'::character varying, 'TIERED'::character varying])::text[]))),
    CONSTRAINT tariffs_utility_type_check CHECK (((utility_type)::text = ANY ((ARRAY['WATER'::character varying, 'ELECTRICITY'::character varying])::text[])))
);


--
-- Name: tariffs_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.tariffs ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.tariffs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: taxes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.taxes (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    active boolean NOT NULL,
    effective_date date NOT NULL,
    name character varying(50) NOT NULL,
    rate_percentage numeric(5,2) NOT NULL
);


--
-- Name: taxes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.taxes ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.taxes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: user_roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_roles (
    user_id bigint NOT NULL,
    role_id bigint NOT NULL
);


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    email character varying(255) NOT NULL,
    email_verified boolean DEFAULT false NOT NULL,
    failed_login_attempts integer DEFAULT 0 NOT NULL,
    full_name character varying(255) NOT NULL,
    locked_until timestamp(6) without time zone,
    password character varying(255) NOT NULL,
    phone character varying(10) NOT NULL,
    status character varying(20) NOT NULL,
    CONSTRAINT users_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'INACTIVE'::character varying])::text[])))
);


--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.users ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Data for Name: bills; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.bills (id, created_at, updated_at, version, amount_paid, approved_by, bill_reference, billing_month, billing_year, consumption, due_date, outstanding_balance, penalty_amount, service_charge, status, tariff_amount, tax_amount, total_amount, customer_id, meter_id, reading_id) FROM stdin;
1	2026-06-05 12:46:47.267003	2026-06-05 12:46:47.854523	3	49324.00	mucyoivan25@gmail.com	BILL-202605-MTR-W-0001	5	2026	120.00	2026-06-20	0.00	0.00	1000.00	PAID	40800.00	7524.00	49324.00	1	1	1
2	2026-06-05 14:07:49.315808	2026-06-05 14:08:10.083473	1	0.00	mucyoivan25@gmail.com	BILL-202606-MTR-W-0001	6	2026	125.00	2026-06-20	51330.00	0.00	1000.00	APPROVED	42500.00	7830.00	51330.00	1	1	2
3	2026-06-05 14:16:21.490697	2026-06-05 14:24:17.2762	2	50000.00	mucyoivan25@gmail.com	BILL-202606-MTR-0002	6	2026	2000.00	2026-06-20	753580.00	0.00	1000.00	PARTIALLY_PAID	680000.00	122580.00	803580.00	3	3	3
4	2026-06-05 14:28:17.173444	2026-06-05 14:28:17.525963	3	101480.00	mucyoivan25@gmail.com	BILL-202606-MTR-W0001	6	2026	250.00	2026-06-20	0.00	0.00	1000.00	PAID	85000.00	15480.00	101480.00	1	2	4
5	2026-06-05 14:28:47.909653	2026-06-05 14:28:48.227695	2	1000.00	mucyoivan25@gmail.com	BILL-202606-MTR-OTHER-1	6	2026	60.00	2026-06-20	24252.00	0.00	1000.00	PARTIALLY_PAID	20400.00	3852.00	25252.00	4	4	5
\.


--
-- Data for Name: customers; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.customers (id, created_at, updated_at, version, address, email, full_name, national_id, phone, status, user_id) FROM stdin;
1	2026-06-05 12:31:29.23067	2026-06-05 12:31:29.397556	1	Nyarugenge, Kigali	customer@example.com	Chris Customer	1199870012345678	0788999999	ACTIVE	2
2	2026-06-05 13:48:40.036959	2026-06-05 13:48:40.036959	0	Kigali, Nyarugenge	kagabo@gmail.com	Kagabo Jean	1199080012345678	0788123456	ACTIVE	\N
3	2026-06-05 14:13:50.352305	2026-06-05 14:13:50.352305	0	Nyamata, Bugesera, Rwanda	mucyoivan24@gmail.com	MUCYO Ivan	1199870012345677	0788754056	ACTIVE	3
4	2026-06-05 14:28:47.621424	2026-06-05 14:28:47.621424	0	Huye	other@example.com	Other Person	2200880011110000	0788222333	ACTIVE	\N
\.


--
-- Data for Name: meter_readings; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meter_readings (id, created_at, updated_at, version, billing_month, billing_year, consumption, current_reading, previous_reading, reading_date, meter_id) FROM stdin;
1	2026-06-05 12:46:47.16278	2026-06-05 12:46:47.16278	0	5	2026	120.00	120.00	0.00	2026-05-31	1
2	2026-06-05 14:02:12.458817	2026-06-05 14:02:12.458817	0	6	2026	125.00	245.00	120.00	2026-06-05	1
3	2026-06-05 14:14:59.275645	2026-06-05 14:14:59.275645	0	6	2026	2000.00	2000.00	0.00	2026-06-05	3
4	2026-06-05 14:28:17.03588	2026-06-05 14:28:17.03588	0	6	2026	250.00	250.00	0.00	2026-06-05	2
5	2026-06-05 14:28:47.821755	2026-06-05 14:28:47.821755	0	6	2026	60.00	60.00	0.00	2026-06-05	4
\.


--
-- Data for Name: meters; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meters (id, created_at, updated_at, version, billing_type, installation_date, meter_number, meter_type, status, customer_id) FROM stdin;
1	2026-06-05 12:46:46.966539	2026-06-05 12:46:46.966539	0	POSTPAID	2026-01-15	MTR-W-0001	WATER	ACTIVE	1
2	2026-06-05 13:51:16.326014	2026-06-05 13:51:16.326014	0	POSTPAID	2026-06-01	MTR-W0001	WATER	ACTIVE	1
3	2026-06-05 14:14:08.890577	2026-06-05 14:14:08.890577	0	POSTPAID	2026-06-05	MTR-0002	WATER	ACTIVE	3
4	2026-06-05 14:28:47.714238	2026-06-05 14:28:47.714238	0	POSTPAID	2026-01-01	MTR-OTHER-1	WATER	ACTIVE	4
\.


--
-- Data for Name: notifications; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.notifications (id, created_at, updated_at, version, message, notification_type, read_flag, bill_id, customer_id) FROM stdin;
1	2026-06-05 12:46:47.170754	2026-06-05 12:46:47.170754	0	Dear Chris Customer, Meter reading recorded for meter MTR-W-0001 (05/2026): previous 0, current 120, consumption 120 units on 2026-05-31.	METER_READING	f	\N	1
2	2026-06-05 12:46:47.245263	2026-06-05 12:46:47.245263	0	Dear Chris Customer, Your 05/2026 utility bill of 49324.00 FRW has been successfully processed.	BILL_GENERATED	f	1	1
3	2026-06-05 12:46:47.854523	2026-06-05 12:46:47.854523	0	Dear Chris Customer, Your 05/2026 utility bill of 49324.00 FRW has been fully paid. Thank you.	BILL_PAID	f	1	1
4	2026-06-05 14:02:12.484085	2026-06-05 14:02:12.484085	0	Dear Chris Customer, Meter reading recorded for meter MTR-W-0001 (06/2026): previous 120, current 245, consumption 125 units on 2026-06-05.	METER_READING	f	\N	1
5	2026-06-05 14:07:49.257292	2026-06-05 14:07:49.257292	0	Dear Chris Customer, Your 06/2026 utility bill of 51330.00 FRW has been successfully processed.	BILL_GENERATED	f	2	1
6	2026-06-05 14:14:59.280627	2026-06-05 14:14:59.280627	0	Dear MUCYO Ivan, Meter reading recorded for meter MTR-0002 (06/2026): previous 0, current 2000, consumption 2000 units on 2026-06-05.	METER_READING	f	\N	3
7	2026-06-05 14:16:21.485302	2026-06-05 14:16:21.485302	0	Dear MUCYO Ivan, Your 06/2026 utility bill of 803580.00 FRW has been successfully processed.	BILL_GENERATED	f	3	3
8	2026-06-05 14:28:17.059965	2026-06-05 14:28:17.059965	0	Dear Chris Customer, Meter reading recorded for meter MTR-W0001 (06/2026): previous 0, current 250, consumption 250 units on 2026-06-05.	METER_READING	f	\N	1
9	2026-06-05 14:28:17.146409	2026-06-05 14:28:17.146409	0	Dear Chris Customer, Your 06/2026 utility bill of 101480.00 FRW has been successfully processed.	BILL_GENERATED	f	4	1
10	2026-06-05 14:28:17.525963	2026-06-05 14:28:17.525963	0	Dear Chris Customer, Your 06/2026 utility bill of 101480.00 FRW has been fully paid. Thank you.	BILL_PAID	f	4	1
11	2026-06-05 14:28:47.824257	2026-06-05 14:28:47.824257	0	Dear Other Person, Meter reading recorded for meter MTR-OTHER-1 (06/2026): previous 0, current 60, consumption 60 units on 2026-06-05.	METER_READING	f	\N	4
12	2026-06-05 14:28:47.905316	2026-06-05 14:28:47.905316	0	Dear Other Person, Your 06/2026 utility bill of 25252.00 FRW has been successfully processed.	BILL_GENERATED	f	5	4
\.


--
-- Data for Name: otp_verifications; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.otp_verifications (id, created_at, updated_at, version, email, expires_at, otp, verified) FROM stdin;
1	2026-06-05 12:30:48.345409	2026-06-05 12:31:28.722543	1	customer@example.com	2026-06-05 12:40:48.344412	103716	t
2	2026-06-05 12:57:20.357938	2026-06-05 12:58:20.227054	1	mucyoivan24@gmail.com	2026-06-05 13:07:20.356941	528231	t
3	2026-06-05 13:04:08.708286	2026-06-05 13:04:49.12554	1	otto@wasac.rw	2026-06-05 13:14:08.707334	735666	t
4	2026-06-05 13:11:45.718908	2026-06-05 13:13:55.863885	1	mucyoivan27@gmail.com	2026-06-05 13:21:45.716914	672318	t
5	2026-06-05 13:17:44.506691	2026-06-05 13:19:11.654704	1	ingabirepamella80@gmail.com	2026-06-05 13:27:44.506691	230425	t
6	2026-06-05 13:58:06.383249	2026-06-05 13:59:34.047102	1	chefboydheir@gmail.com	2026-06-05 14:08:06.383249	961908	t
\.


--
-- Data for Name: payments; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.payments (id, created_at, updated_at, version, amount_paid, payment_date, payment_method, payment_reference, recorded_by, bill_id) FROM stdin;
1	2026-06-05 12:46:47.641694	2026-06-05 12:46:47.641694	0	20000.00	2026-06-05	MOBILE_MONEY	PAY-1-1	mucyoivan25@gmail.com	1
2	2026-06-05 12:46:47.85643	2026-06-05 12:46:47.85643	0	29324.00	2026-06-05	CASH	PAY-1-2	mucyoivan25@gmail.com	1
3	2026-06-05 14:24:17.306893	2026-06-05 14:24:17.306893	0	50000.00	2026-06-05	CASH	PAY-3-1	mucyoivan25@gmail.com	3
4	2026-06-05 14:28:17.398719	2026-06-05 14:28:17.398719	0	5000.00	2026-06-05	MOBILE_MONEY	PAY-4-1	customer@example.com	4
5	2026-06-05 14:28:17.529855	2026-06-05 14:28:17.529855	0	96480.00	2026-06-05	CASH	PAY-4-2	customer@example.com	4
6	2026-06-05 14:28:48.230394	2026-06-05 14:28:48.230394	0	1000.00	2026-06-05	CASH	PAY-5-1	mucyoivan25@gmail.com	5
\.


--
-- Data for Name: penalties; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.penalties (id, created_at, updated_at, version, active, grace_period_days, name, penalty_type, penalty_value) FROM stdin;
1	2026-06-05 13:27:43.356367	2026-06-05 13:28:22.088404	2	t	15	Late Payment Penalty	PERCENTAGE	5.00
\.


--
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.roles (id, created_at, updated_at, version, name) FROM stdin;
1	2026-06-05 12:29:25.398332	2026-06-05 12:29:25.398332	0	ROLE_ADMIN
2	2026-06-05 12:29:25.428243	2026-06-05 12:29:25.428243	0	ROLE_OPERATOR
3	2026-06-05 12:29:25.431218	2026-06-05 12:29:25.431218	0	ROLE_FINANCE
4	2026-06-05 12:29:25.433217	2026-06-05 12:29:25.433217	0	ROLE_CUSTOMER
\.


--
-- Data for Name: tariff_tiers; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.tariff_tiers (id, created_at, updated_at, version, from_unit, rate_per_unit, to_unit, tariff_id) FROM stdin;
1	2026-06-05 13:23:24.573275	2026-06-05 13:23:24.573275	0	0.00	340.0000	10.00	2
2	2026-06-05 13:23:24.578386	2026-06-05 13:23:24.578386	0	10.00	450.0000	\N	2
3	2026-06-05 13:27:04.397374	2026-06-05 13:27:04.397374	0	0.00	340.0000	10.00	3
4	2026-06-05 13:27:04.399365	2026-06-05 13:27:04.399365	0	10.00	450.0000	\N	3
\.


--
-- Data for Name: tariffs; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.tariffs (id, created_at, updated_at, version, active, effective_date, fixed_service_charge, rate_per_unit, tariff_type, tariff_version, utility_type) FROM stdin;
1	2026-06-05 12:46:47.054115	2026-06-05 12:46:47.054115	0	t	2026-06-05	1000.00	340.0000	FLAT	1	WATER
3	2026-06-05 13:27:04.39538	2026-06-05 13:30:36.846949	1	f	2026-06-06	1000.00	\N	TIERED	3	WATER
2	2026-06-05 13:23:24.563679	2026-06-05 13:30:44.590206	1	f	2026-06-06	1000.00	\N	TIERED	2	WATER
\.


--
-- Data for Name: taxes; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.taxes (id, created_at, updated_at, version, active, effective_date, name, rate_percentage) FROM stdin;
1	2026-06-05 12:46:47.112887	2026-06-05 12:46:47.112887	0	t	2026-01-01	VAT	18.00
\.


--
-- Data for Name: user_roles; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.user_roles (user_id, role_id) FROM stdin;
1	1
2	4
3	4
4	2
5	4
6	4
7	2
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.users (id, created_at, updated_at, version, email, email_verified, failed_login_attempts, full_name, locked_until, password, phone, status) FROM stdin;
1	2026-06-05 12:29:25.500995	2026-06-05 12:29:25.500995	0	mucyoivan25@gmail.com	t	0	SYSTEM ADMIN	\N	$2a$10$ZraEHBdQEou5rcAw7s6zNu7HIkrydEgm35zC6EhagiMYT2dGW8DsS	0780000000	ACTIVE
2	2026-06-05 12:30:48.341423	2026-06-05 12:31:29.480407	2	customer@example.com	t	0	Chris M Customer	\N	$2a$10$1NuGDQCkjdHmGCcGyJlY8uRRcmpG/8RPKjzfFe9vw/LjTmIyProd2	0788000003	ACTIVE
3	2026-06-05 12:57:20.31149	2026-06-05 12:58:20.227054	1	mucyoivan24@gmail.com	t	0	Mucyo Ivan	\N	$2a$10$zKGX0vZtpY7BDTlV2BZEI.TRn6csQvTAADYLHCcQ09mG17gzv9a9e	0788567540	ACTIVE
4	2026-06-05 13:04:08.687525	2026-06-05 13:04:49.12554	1	otto@wasac.rw	t	0	Otto Operator	\N	$2a$10$MQyggk3ArDSB9DU2nhacPeqwySvRJgS6R5B1Zlzc.yNW0dmunK2K6	0788111000	ACTIVE
5	2026-06-05 13:11:45.680505	2026-06-05 13:13:55.863885	1	mucyoivan27@gmail.com	t	0	Mucyo Ivan Operator	\N	$2a$10$k5AGi8oqWokBcwgW2AsHoeRuhMN6/5rByDe/kMaWIw5Fh5/DWCP/.	0788123456	ACTIVE
6	2026-06-05 13:17:44.502701	2026-06-05 13:19:11.654704	1	ingabirepamella80@gmail.com	t	0	Ingabire Pamella	\N	$2a$10$eH/NVYSCZ9RLT.m.vgEni.hxqvdN72rupwFcLD/hnCdSAt.FzJlH6	0788123456	ACTIVE
7	2026-06-05 13:58:06.379272	2026-06-05 13:59:34.047102	1	chefboydheir@gmail.com	t	0	Operator Mutoni	\N	$2a$10$31re.ZQKcdcoco1HYcMGXeDnDYQlSr9DXH9/yQZZ8FPiBVx6F1cV.	0788111222	ACTIVE
\.


--
-- Name: bills_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.bills_id_seq', 5, true);


--
-- Name: customers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.customers_id_seq', 4, true);


--
-- Name: meter_readings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meter_readings_id_seq', 5, true);


--
-- Name: meters_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meters_id_seq', 4, true);


--
-- Name: notifications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.notifications_id_seq', 12, true);


--
-- Name: otp_verifications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.otp_verifications_id_seq', 6, true);


--
-- Name: payments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.payments_id_seq', 6, true);


--
-- Name: penalties_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.penalties_id_seq', 1, true);


--
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.roles_id_seq', 4, true);


--
-- Name: tariff_tiers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tariff_tiers_id_seq', 4, true);


--
-- Name: tariffs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tariffs_id_seq', 3, true);


--
-- Name: taxes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.taxes_id_seq', 1, true);


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.users_id_seq', 7, true);


--
-- Name: bills bills_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT bills_pkey PRIMARY KEY (id);


--
-- Name: customers customers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_pkey PRIMARY KEY (id);


--
-- Name: meter_readings meter_readings_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT meter_readings_pkey PRIMARY KEY (id);


--
-- Name: meters meters_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meters
    ADD CONSTRAINT meters_pkey PRIMARY KEY (id);


--
-- Name: notifications notifications_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT notifications_pkey PRIMARY KEY (id);


--
-- Name: otp_verifications otp_verifications_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.otp_verifications
    ADD CONSTRAINT otp_verifications_pkey PRIMARY KEY (id);


--
-- Name: payments payments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_pkey PRIMARY KEY (id);


--
-- Name: penalties penalties_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.penalties
    ADD CONSTRAINT penalties_pkey PRIMARY KEY (id);


--
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- Name: tariff_tiers tariff_tiers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tariff_tiers
    ADD CONSTRAINT tariff_tiers_pkey PRIMARY KEY (id);


--
-- Name: tariffs tariffs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tariffs
    ADD CONSTRAINT tariffs_pkey PRIMARY KEY (id);


--
-- Name: taxes taxes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.taxes
    ADD CONSTRAINT taxes_pkey PRIMARY KEY (id);


--
-- Name: bills uk2dw0v70ntv7lky5j1a93q4j5s; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT uk2dw0v70ntv7lky5j1a93q4j5s UNIQUE (bill_reference);


--
-- Name: payments uk4jacl30fsqtdp5mhmg5wnvn7q; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT uk4jacl30fsqtdp5mhmg5wnvn7q UNIQUE (payment_reference);


--
-- Name: users uk6dotkott2kjsp8vw4d0m25fb7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk6dotkott2kjsp8vw4d0m25fb7 UNIQUE (email);


--
-- Name: penalties ukcvkh0d9gjnq2pad3qxgygbag9; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.penalties
    ADD CONSTRAINT ukcvkh0d9gjnq2pad3qxgygbag9 UNIQUE (name);


--
-- Name: customers uke9mc7sqi5m0vi278e2h2tmioe; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT uke9mc7sqi5m0vi278e2h2tmioe UNIQUE (national_id);


--
-- Name: customers ukeuat1oase6eqv195jvb71a93s; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT ukeuat1oase6eqv195jvb71a93s UNIQUE (user_id);


--
-- Name: taxes ukgyniov5vtk145hn4ou2ry850s; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.taxes
    ADD CONSTRAINT ukgyniov5vtk145hn4ou2ry850s UNIQUE (name);


--
-- Name: meters ukk56j5m520o5me94hml3y3u772; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meters
    ADD CONSTRAINT ukk56j5m520o5me94hml3y3u772 UNIQUE (meter_number);


--
-- Name: roles ukofx66keruapi6vyqpv6f2or37; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT ukofx66keruapi6vyqpv6f2or37 UNIQUE (name);


--
-- Name: bills ukr8xti75s6pn2w6ymbjabs1qkn; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT ukr8xti75s6pn2w6ymbjabs1qkn UNIQUE (reading_id);


--
-- Name: bills uq_bill_meter_period; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT uq_bill_meter_period UNIQUE (meter_id, billing_month, billing_year);


--
-- Name: meter_readings uq_reading_meter_period; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT uq_reading_meter_period UNIQUE (meter_id, billing_month, billing_year);


--
-- Name: user_roles user_roles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT user_roles_pkey PRIMARY KEY (user_id, role_id);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: idx_bills_customer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bills_customer ON public.bills USING btree (customer_id);


--
-- Name: idx_bills_reference; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bills_reference ON public.bills USING btree (bill_reference);


--
-- Name: idx_bills_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_bills_status ON public.bills USING btree (status);


--
-- Name: idx_customers_email; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_customers_email ON public.customers USING btree (email);


--
-- Name: idx_customers_national_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_customers_national_id ON public.customers USING btree (national_id);


--
-- Name: idx_meters_customer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_meters_customer ON public.meters USING btree (customer_id);


--
-- Name: idx_meters_number; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_meters_number ON public.meters USING btree (meter_number);


--
-- Name: idx_notifications_customer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notifications_customer ON public.notifications USING btree (customer_id);


--
-- Name: idx_otp_email; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_otp_email ON public.otp_verifications USING btree (email);


--
-- Name: idx_otp_email_verified; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_otp_email_verified ON public.otp_verifications USING btree (email, verified);


--
-- Name: idx_payments_bill; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_payments_bill ON public.payments USING btree (bill_id);


--
-- Name: idx_payments_reference; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_payments_reference ON public.payments USING btree (payment_reference);


--
-- Name: idx_reading_meter; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_reading_meter ON public.meter_readings USING btree (meter_id);


--
-- Name: idx_users_email; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_users_email ON public.users USING btree (email);


--
-- Name: bills trg_bill_generated; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_bill_generated AFTER INSERT ON public.bills FOR EACH ROW EXECUTE FUNCTION public.fn_notify_bill_generated();


--
-- Name: bills trg_bill_paid; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_bill_paid AFTER UPDATE ON public.bills FOR EACH ROW EXECUTE FUNCTION public.fn_notify_bill_paid();


--
-- Name: bills fk1rtnpgvhs9hqthvu89tl36fe7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fk1rtnpgvhs9hqthvu89tl36fe7 FOREIGN KEY (reading_id) REFERENCES public.meter_readings(id);


--
-- Name: notifications fk28wkse7ifkf33ani76n85rglf; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT fk28wkse7ifkf33ani76n85rglf FOREIGN KEY (bill_id) REFERENCES public.bills(id);


--
-- Name: notifications fk30dp6ycner3dgso3scgc9vghy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT fk30dp6ycner3dgso3scgc9vghy FOREIGN KEY (customer_id) REFERENCES public.customers(id);


--
-- Name: tariff_tiers fk90xk77nst2f05cmrod4d5q42h; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tariff_tiers
    ADD CONSTRAINT fk90xk77nst2f05cmrod4d5q42h FOREIGN KEY (tariff_id) REFERENCES public.tariffs(id);


--
-- Name: payments fk9565r6579khpdjxnyla0l2ycd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT fk9565r6579khpdjxnyla0l2ycd FOREIGN KEY (bill_id) REFERENCES public.bills(id);


--
-- Name: meters fkdgg79dhtsr0eumbce7ipw58lj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meters
    ADD CONSTRAINT fkdgg79dhtsr0eumbce7ipw58lj FOREIGN KEY (customer_id) REFERENCES public.customers(id);


--
-- Name: bills fkfes5685l6y4urtsc0cq3cobo1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkfes5685l6y4urtsc0cq3cobo1 FOREIGN KEY (meter_id) REFERENCES public.meters(id);


--
-- Name: user_roles fkh8ciramu9cc9q3qcqiv4ue8a6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT fkh8ciramu9cc9q3qcqiv4ue8a6 FOREIGN KEY (role_id) REFERENCES public.roles(id);


--
-- Name: user_roles fkhfh9dx7w3ubf1co1vdev94g3f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT fkhfh9dx7w3ubf1co1vdev94g3f FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: meter_readings fknalaulqjlf29g1dlukdeyg0g4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT fknalaulqjlf29g1dlukdeyg0g4 FOREIGN KEY (meter_id) REFERENCES public.meters(id);


--
-- Name: bills fkoy9sc2dmxj2qwjeiiilf3yuxp; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkoy9sc2dmxj2qwjeiiilf3yuxp FOREIGN KEY (customer_id) REFERENCES public.customers(id);


--
-- Name: customers fkrh1g1a20omjmn6kurd35o3eit; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT fkrh1g1a20omjmn6kurd35o3eit FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- PostgreSQL database dump complete
--

