pg_dump: executing SELECT pg_catalog.set_config('search_path', '', false);
pg_dump: last built-in OID is 16383
pg_dump: reading extensions
pg_dump: identifying extension members
pg_dump: reading schemas
pg_dump: reading user-defined tables
pg_dump: reading user-defined functions
pg_dump: reading user-defined types
pg_dump: reading procedural languages
pg_dump: reading user-defined aggregate functions
pg_dump: reading user-defined operators
pg_dump: reading user-defined access methods
pg_dump: reading user-defined operator classes
pg_dump: reading user-defined operator families
pg_dump: reading user-defined text search parsers
pg_dump: reading user-defined text search templates
pg_dump: reading user-defined text search dictionaries
pg_dump: reading user-defined text search configurations
pg_dump: reading user-defined foreign-data wrappers
pg_dump: reading user-defined foreign servers
pg_dump: reading default privileges
pg_dump: reading user-defined collations
pg_dump: reading user-defined conversions
pg_dump: reading type casts
pg_dump: reading transforms
pg_dump: reading table inheritance information
pg_dump: reading event triggers
pg_dump: finding extension tables
pg_dump: finding inheritance relationships
pg_dump: reading column info for interesting tables
pg_dump: finding table default expressions
pg_dump: flagging inherited columns in subtables
pg_dump: reading partitioning data
pg_dump: reading indexes
pg_dump: flagging indexes in partitioned tables
pg_dump: reading extended statistics
pg_dump: reading constraints
pg_dump: reading triggers
pg_dump: reading rewrite rules
pg_dump: reading policies
pg_dump: reading row-level security policies
pg_dump: reading publications
pg_dump: reading publication membership of tables
pg_dump: reading publication membership of schemas
pg_dump: reading subscriptions
pg_dump: reading subscription membership of tables
pg_dump: reading large objects
pg_dump: reading dependency data
pg_dump: saving encoding = UTF8
pg_dump: saving "standard_conforming_strings = on"
pg_dump: saving "search_path = "
pg_dump: creating SCHEMA "public"
pg_dump: creating COMMENT "SCHEMA public"
pg_dump: creating TYPE "public.agreements_invoice_status_enum"
pg_dump: creating TYPE "public.agreements_payment_type_enum"
pg_dump: creating TYPE "public.agreements_status_enum"
pg_dump: creating TYPE "public.amenities_status_enum"
pg_dump: creating TYPE "public.badges_status_enum"
pg_dump: creating TYPE "public.bookings_booking_type_enum"
pg_dump: creating TYPE "public.bookings_deposit_type_enum"
pg_dump: creating TYPE "public.bookings_pricing_type_enum"
pg_dump: creating TYPE "public.bookings_source_enum"
pg_dump: creating TYPE "public.bookings_status_enum"
pg_dump: creating TYPE "public.expenses_status_enum"
pg_dump: creating TYPE "public.facilities_status_enum"
pg_dump: creating TYPE "public.incomes_status_enum"
pg_dump: creating TYPE "public.invoices_status_enum"
pg_dump: creating TYPE "public.invoices_type_enum"
--
-- PostgreSQL database dump
--

\restrict 3FTaBgTkMcS91ZwxzIQG9HqJ13H5RP4x8erJI6D4QcLojT0dXNdgN4K0w2CEwTN

-- Dumped from database version 18.4 (709c4c3)
-- Dumped by pg_dump version 18.4 (Ubuntu 18.4-1.pgdg24.04+1)

-- Started on 2026-07-15 16:50:15 IST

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

--
-- TOC entry 5 (class 2615 OID 36945)
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

-- *not* creating schema, since initdb creates it


--
-- TOC entry 4208 (class 0 OID 0)
-- Dependencies: 5
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON SCHEMA public IS '';


--
-- TOC entry 1160 (class 1247 OID 36947)
-- Name: agreements_invoice_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.agreements_invoice_status_enum AS ENUM (
    'Pending',
    'Paid'
);


--
-- TOC entry 1163 (class 1247 OID 36952)
-- Name: agreements_payment_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.agreements_payment_type_enum AS ENUM (
    'Down Payment',
    'Security Deposit'
);


--
-- TOC entry 1166 (class 1247 OID 36958)
-- Name: agreements_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.agreements_status_enum AS ENUM (
    'Signed',
    'Active',
    'Terminated'
);


--
-- TOC entry 938 (class 1247 OID 36967)
-- Name: amenities_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.amenities_status_enum AS ENUM (
    'active',
    'inactive'
);


--
-- TOC entry 941 (class 1247 OID 36972)
-- Name: badges_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.badges_status_enum AS ENUM (
    'active',
    'inactive'
);


--
-- TOC entry 944 (class 1247 OID 36978)
-- Name: bookings_booking_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.bookings_booking_type_enum AS ENUM (
    'rent',
    'sale',
    'lease'
);


--
-- TOC entry 947 (class 1247 OID 36986)
-- Name: bookings_deposit_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.bookings_deposit_type_enum AS ENUM (
    'down_payment',
    'security_deposit'
);


--
-- TOC entry 950 (class 1247 OID 36992)
-- Name: bookings_pricing_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.bookings_pricing_type_enum AS ENUM (
    'per_day',
    'per_month',
    'per_week',
    'for_lifetime'
);


--
-- TOC entry 953 (class 1247 OID 37002)
-- Name: bookings_source_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.bookings_source_enum AS ENUM (
    'admin',
    'website'
);


--
-- TOC entry 956 (class 1247 OID 37008)
-- Name: bookings_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.bookings_status_enum AS ENUM (
    'pending',
    'approved',
    'confirmed'
);


--
-- TOC entry 959 (class 1247 OID 37016)
-- Name: expenses_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.expenses_status_enum AS ENUM (
    'Approved',
    'Pending',
    'Rejected'
);


--
-- TOC entry 962 (class 1247 OID 37024)
-- Name: facilities_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.facilities_status_enum AS ENUM (
    'active',
    'inactive'
);


--
-- TOC entry 965 (class 1247 OID 37030)
-- Name: incomes_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.incomes_status_enum AS ENUM (
    'Approved',
    'Pending'
);


--
-- TOC entry 968 (class 1247 OID 37036)
-- Name: invoices_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.invoices_status_enum AS ENUM (
    'Pending',
    'Paid'
);


--
-- TOC entry 971 (class 1247 OID 37042)
-- Name: invoices_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.invoices_type_enum AS ENUM (
    'Rent',
    'Security pg_dump: creating TYPE "public.listing_pricing_periods_advance_type_enum"
pg_dump: creating TYPE "public.listing_pricing_periods_amount_type_enum"
pg_dump: creating TYPE "public.listing_pricing_periods_pricing_period_enum"
pg_dump: creating TYPE "public.listings_approval_status_enum"
pg_dump: creating TYPE "public.listings_late_fee_type_enum"
pg_dump: creating TYPE "public.listings_listing_type_enum"
pg_dump: creating TYPE "public.partner_quotes_source_enum"
pg_dump: creating TYPE "public.partner_quotes_status_enum"
pg_dump: creating TYPE "public.payments_status_enum"
pg_dump: creating TYPE "public.property_categories_status_enum"
pg_dump: creating TYPE "public.property_document_types_status_enum"
pg_dump: creating TYPE "public.property_document_types_type_enum"
pg_dump: creating TYPE "public.referrals_service_enum"
pg_dump: creating TYPE "public.referrals_status_enum"
pg_dump: creating TYPE "public.space_attributes_field_type_enum"
pg_dump: creating TYPE "public.space_attributes_status_enum"
Deposit',
    'Down Payment'
);


--
-- TOC entry 974 (class 1247 OID 37050)
-- Name: listing_pricing_periods_advance_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.listing_pricing_periods_advance_type_enum AS ENUM (
    'security_deposit',
    'down_payment'
);


--
-- TOC entry 977 (class 1247 OID 37056)
-- Name: listing_pricing_periods_amount_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.listing_pricing_periods_amount_type_enum AS ENUM (
    'fixed',
    'percentage'
);


--
-- TOC entry 980 (class 1247 OID 37062)
-- Name: listing_pricing_periods_pricing_period_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.listing_pricing_periods_pricing_period_enum AS ENUM (
    'daily',
    'weekly',
    'monthly',
    'yearly',
    'lifetime'
);


--
-- TOC entry 983 (class 1247 OID 37074)
-- Name: listings_approval_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.listings_approval_status_enum AS ENUM (
    'pending',
    'approved',
    'rejected'
);


--
-- TOC entry 986 (class 1247 OID 37082)
-- Name: listings_late_fee_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.listings_late_fee_type_enum AS ENUM (
    'fixed',
    'percentage'
);


--
-- TOC entry 989 (class 1247 OID 37088)
-- Name: listings_listing_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.listings_listing_type_enum AS ENUM (
    'rent',
    'lease',
    'sale'
);


--
-- TOC entry 992 (class 1247 OID 37096)
-- Name: partner_quotes_source_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.partner_quotes_source_enum AS ENUM (
    'interiors',
    'loans',
    'smart',
    'event_space',
    'construction',
    'brochure',
    'dubai_visit_assist',
    'property_valuation',
    'premium_services',
    'maintenance_repair',
    'real_estate_marketing',
    'event_services',
    'house_services',
    'video_content_offer',
    'digital_marketing_solution',
    'services_page',
    'fractional-property-ownership',
    'dubai-investment',
    'investment-hub'
);


--
-- TOC entry 995 (class 1247 OID 37136)
-- Name: partner_quotes_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.partner_quotes_status_enum AS ENUM (
    'NEW',
    'CONTACTED',
    'IN_PROGRESS',
    'CLOSED'
);


--
-- TOC entry 998 (class 1247 OID 37146)
-- Name: payments_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.payments_status_enum AS ENUM (
    'Completed',
    'Pending'
);


--
-- TOC entry 1001 (class 1247 OID 37152)
-- Name: property_categories_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.property_categories_status_enum AS ENUM (
    'active',
    'inactive'
);


--
-- TOC entry 1004 (class 1247 OID 37158)
-- Name: property_document_types_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.property_document_types_status_enum AS ENUM (
    'active',
    'inactive'
);


--
-- TOC entry 1007 (class 1247 OID 37164)
-- Name: property_document_types_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.property_document_types_type_enum AS ENUM (
    'file',
    'text'
);


--
-- TOC entry 1010 (class 1247 OID 37170)
-- Name: referrals_service_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.referrals_service_enum AS ENUM (
    'buy_property',
    'sell_property',
    'rent_property',
    'gift_hampers',
    'loans',
    'property_management',
    'home_interiors'
);


--
-- TOC entry 1013 (class 1247 OID 37186)
-- Name: referrals_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.referrals_status_enum AS ENUM (
    'NEW',
    'CONTACTED',
    'IN_PROGRESS',
    'CLOSED',
    'REWARDED'
);


--
-- TOC entry 1016 (class 1247 OID 37198)
-- Name: space_attributes_field_type_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.space_attributes_field_type_enum AS ENUM (
    'text',
    'number'
);


--
-- TOC entry 1019 (class 1247 OID 37204)
-- Name: space_attributes_status_enum; Type: TYPEpg_dump: creating TYPE "public.space_types_status_enum"
pg_dump: creating TABLE "public.ad_performance"
pg_dump: creating SEQUENCE "public.ad_performance_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.ad_performance_id_seq"
pg_dump: creating TABLE "public.agreements"
pg_dump: creating SEQUENCE "public.agreements_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.agreements_id_seq"
pg_dump: creating TABLE "public.amenities"
pg_dump: creating SEQUENCE "public.amenities_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.amenities_id_seq"
; Schema: public; Owner: -
--

CREATE TYPE public.space_attributes_status_enum AS ENUM (
    'active',
    'inactive'
);


--
-- TOC entry 1022 (class 1247 OID 37210)
-- Name: space_types_status_enum; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.space_types_status_enum AS ENUM (
    'active',
    'inactive'
);


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 219 (class 1259 OID 37215)
-- Name: ad_performance; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ad_performance (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    listing_id integer NOT NULL,
    impressions integer DEFAULT 0 NOT NULL,
    clicks integer DEFAULT 0 NOT NULL,
    date timestamp without time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 220 (class 1259 OID 37231)
-- Name: ad_performance_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ad_performance_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4209 (class 0 OID 0)
-- Dependencies: 220
-- Name: ad_performance_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ad_performance_id_seq OWNED BY public.ad_performance.id;


--
-- TOC entry 221 (class 1259 OID 37232)
-- Name: agreements; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.agreements (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    agreement_no character varying(50) NOT NULL,
    agreement_date timestamp without time zone DEFAULT now() NOT NULL,
    space_id integer NOT NULL,
    tenant_id integer NOT NULL,
    booking_id integer,
    start_date timestamp without time zone NOT NULL,
    end_date timestamp without time zone NOT NULL,
    status public.agreements_status_enum DEFAULT 'Signed'::public.agreements_status_enum NOT NULL,
    tenant_signed boolean DEFAULT false NOT NULL,
    tenant_signed_date timestamp without time zone,
    owner_signed boolean DEFAULT false NOT NULL,
    owner_signed_date timestamp without time zone,
    payment_type public.agreements_payment_type_enum NOT NULL,
    payment_amount numeric(12,2) NOT NULL,
    invoiced_amount numeric(12,2) DEFAULT '0'::numeric NOT NULL,
    invoice_status public.agreements_invoice_status_enum DEFAULT 'Pending'::public.agreements_invoice_status_enum NOT NULL,
    history jsonb DEFAULT '[]'::jsonb NOT NULL
);


--
-- TOC entry 222 (class 1259 OID 37263)
-- Name: agreements_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.agreements_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4210 (class 0 OID 0)
-- Dependencies: 222
-- Name: agreements_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.agreements_id_seq OWNED BY public.agreements.id;


--
-- TOC entry 223 (class 1259 OID 37264)
-- Name: amenities; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.amenities (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    property_category_id integer,
    name character varying(100) NOT NULL,
    icon character varying(255),
    status public.amenities_status_enum DEFAULT 'active'::public.amenities_status_enum NOT NULL
);


--
-- TOC entry 224 (class 1259 OID 37275)
-- Name: amenities_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.amenities_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4211 (class 0 OID 0)
-- Dependencies: 224
-- Name: amenitiepg_dump: creating TABLE "public.badges"
pg_dump: creating SEQUENCE "public.badges_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.badges_id_seq"
pg_dump: creating TABLE "public.bookings"
pg_dump: creating SEQUENCE "public.bookings_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.bookings_id_seq"
pg_dump: creating TABLE "public.contacted_properties"
pg_dump: creating SEQUENCE "public.contacted_properties_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.contacted_properties_id_seq"
pg_dump: creating TABLE "public.expenses"
s_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.amenities_id_seq OWNED BY public.amenities.id;


--
-- TOC entry 225 (class 1259 OID 37276)
-- Name: badges; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.badges (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    name character varying(100) NOT NULL,
    color character varying(20) DEFAULT '#ef4444'::character varying NOT NULL,
    status public.badges_status_enum DEFAULT 'active'::public.badges_status_enum NOT NULL
);


--
-- TOC entry 226 (class 1259 OID 37289)
-- Name: badges_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.badges_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4212 (class 0 OID 0)
-- Dependencies: 226
-- Name: badges_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.badges_id_seq OWNED BY public.badges.id;


--
-- TOC entry 227 (class 1259 OID 37290)
-- Name: bookings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bookings (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    booking_no character varying(50) NOT NULL,
    booking_date timestamp without time zone DEFAULT now() NOT NULL,
    space_id integer NOT NULL,
    tenant_id integer NOT NULL,
    check_in timestamp without time zone,
    check_out timestamp without time zone,
    pricing_type public.bookings_pricing_type_enum NOT NULL,
    price numeric(30,2) NOT NULL,
    duration character varying(100) NOT NULL,
    total_amount numeric(30,2) NOT NULL,
    deposit_type public.bookings_deposit_type_enum NOT NULL,
    deposit_amount numeric(30,2) NOT NULL,
    booking_type public.bookings_booking_type_enum NOT NULL,
    status public.bookings_status_enum DEFAULT 'pending'::public.bookings_status_enum NOT NULL,
    has_agreement boolean DEFAULT false NOT NULL,
    source public.bookings_source_enum DEFAULT 'website'::public.bookings_source_enum NOT NULL
);


--
-- TOC entry 228 (class 1259 OID 37316)
-- Name: bookings_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.bookings_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4213 (class 0 OID 0)
-- Dependencies: 228
-- Name: bookings_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.bookings_id_seq OWNED BY public.bookings.id;


--
-- TOC entry 229 (class 1259 OID 37317)
-- Name: contacted_properties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.contacted_properties (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer,
    property_id integer NOT NULL,
    inquiry_message text,
    guest_name character varying(150),
    guest_phone character varying(30),
    guest_email character varying(150)
);


--
-- TOC entry 230 (class 1259 OID 37328)
-- Name: contacted_properties_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.contacted_properties_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4214 (class 0 OID 0)
-- Dependencies: 230
-- Name: contacted_properties_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.contacted_properties_id_seq OWNED BY public.contacted_properties.id;


--
-- TOC entry 231 (class 1259 OID 37329)
-- Name: expenses; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.expenses (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
pg_dump: creating SEQUENCE "public.expenses_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.expenses_id_seq"
pg_dump: creating TABLE "public.facilities"
pg_dump: creating SEQUENCE "public.facilities_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.facilities_id_seq"
pg_dump: creating TABLE "public.faqs"
pg_dump: creating SEQUENCE "public.faqs_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.faqs_id_seq"
pg_dump: creating TABLE "public.fsl_bookings"
pg_dump: creating SEQUENCE "public.fsl_bookings_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.fsl_bookings_id_seq"
pg_dump: creating TABLE "public.homepage_sections"
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    title character varying(255) NOT NULL,
    amount numeric(12,2) NOT NULL,
    attachment character varying(255),
    description text,
    status public.expenses_status_enum DEFAULT 'Pending'::public.expenses_status_enum NOT NULL,
    date timestamp without time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 232 (class 1259 OID 37345)
-- Name: expenses_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.expenses_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4215 (class 0 OID 0)
-- Dependencies: 232
-- Name: expenses_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.expenses_id_seq OWNED BY public.expenses.id;


--
-- TOC entry 233 (class 1259 OID 37346)
-- Name: facilities; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.facilities (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    property_category_id integer,
    name character varying(100) NOT NULL,
    facility_type character varying(100),
    is_mandatory boolean DEFAULT false NOT NULL,
    icon character varying(255),
    status public.facilities_status_enum DEFAULT 'active'::public.facilities_status_enum NOT NULL
);


--
-- TOC entry 234 (class 1259 OID 37359)
-- Name: facilities_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.facilities_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4216 (class 0 OID 0)
-- Dependencies: 234
-- Name: facilities_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.facilities_id_seq OWNED BY public.facilities.id;


--
-- TOC entry 303 (class 1259 OID 40961)
-- Name: faqs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.faqs (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    question text NOT NULL,
    answer text NOT NULL
);


--
-- TOC entry 302 (class 1259 OID 40960)
-- Name: faqs_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.faqs_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4217 (class 0 OID 0)
-- Dependencies: 302
-- Name: faqs_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.faqs_id_seq OWNED BY public.faqs.id;


--
-- TOC entry 235 (class 1259 OID 37360)
-- Name: fsl_bookings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fsl_bookings (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    listing_id integer NOT NULL,
    slot_date timestamp without time zone NOT NULL,
    status character varying(50) DEFAULT 'Booked'::character varying NOT NULL
);


--
-- TOC entry 236 (class 1259 OID 37373)
-- Name: fsl_bookings_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.fsl_bookings_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4218 (class 0 OID 0)
-- Dependencies: 236
-- Name: fsl_bookings_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.fsl_bookings_id_seq OWNED BY public.fsl_bookings.id;


--
-- TOC entry 237 (class 1259 OID 37374)
-- Name: homepage_sections; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.homepage_sections (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestpg_dump: creating SEQUENCE "public.homepage_sections_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.homepage_sections_id_seq"
pg_dump: creating TABLE "public.incomes"
pg_dump: creating SEQUENCE "public.incomes_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.incomes_id_seq"
pg_dump: creating TABLE "public.invest_config"
pg_dump: creating SEQUENCE "public.invest_config_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.invest_config_id_seq"
pg_dump: creating TABLE "public.invoices"
pg_dump: creating SEQUENCE "public.invoices_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.invoices_id_seq"
pg_dump: creating TABLE "public.job_applications"
amp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    title character varying(150) NOT NULL,
    description text,
    type character varying(50) NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- TOC entry 238 (class 1259 OID 37388)
-- Name: homepage_sections_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.homepage_sections_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4219 (class 0 OID 0)
-- Dependencies: 238
-- Name: homepage_sections_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.homepage_sections_id_seq OWNED BY public.homepage_sections.id;


--
-- TOC entry 239 (class 1259 OID 37389)
-- Name: incomes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.incomes (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    title character varying(255) NOT NULL,
    amount numeric(12,2) NOT NULL,
    attachment character varying(255),
    description text,
    status public.incomes_status_enum DEFAULT 'Pending'::public.incomes_status_enum NOT NULL,
    date timestamp without time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 240 (class 1259 OID 37405)
-- Name: incomes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.incomes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4220 (class 0 OID 0)
-- Dependencies: 240
-- Name: incomes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.incomes_id_seq OWNED BY public.incomes.id;


--
-- TOC entry 241 (class 1259 OID 37406)
-- Name: invest_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.invest_config (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    key character varying(100) NOT NULL,
    value jsonb NOT NULL
);


--
-- TOC entry 242 (class 1259 OID 37418)
-- Name: invest_config_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.invest_config_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4221 (class 0 OID 0)
-- Dependencies: 242
-- Name: invest_config_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.invest_config_id_seq OWNED BY public.invest_config.id;


--
-- TOC entry 243 (class 1259 OID 37419)
-- Name: invoices; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.invoices (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    invoice_no character varying(50) NOT NULL,
    agreement_id integer NOT NULL,
    type public.invoices_type_enum NOT NULL,
    date timestamp without time zone NOT NULL,
    due_date timestamp without time zone NOT NULL,
    total_amount numeric(12,2) NOT NULL,
    paid numeric(12,2) DEFAULT '0'::numeric NOT NULL,
    due numeric(12,2) NOT NULL,
    status public.invoices_status_enum DEFAULT 'Pending'::public.invoices_status_enum NOT NULL,
    notes text
);


--
-- TOC entry 244 (class 1259 OID 37440)
-- Name: invoices_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.invoices_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4222 (class 0 OID 0)
-- Dependencies: 244
-- Name: invoices_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.invoices_id_seq OWNED BY public.invoices.id;


--
-- TOC entry 245 (class 1259 OID 37441)
-- Name: job_applications; Type: TABLE; Schema: publpg_dump: creating SEQUENCE "public.job_applications_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.job_applications_id_seq"
pg_dump: creating TABLE "public.jobs"
pg_dump: creating SEQUENCE "public.jobs_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.jobs_id_seq"
pg_dump: creating TABLE "public.landing_page_featured_properties"
pg_dump: creating SEQUENCE "public.landing_page_featured_properties_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.landing_page_featured_properties_id_seq"
pg_dump: creating TABLE "public.listing_edits"
ic; Owner: -
--

CREATE TABLE public.job_applications (
    id integer NOT NULL,
    job_id integer NOT NULL,
    applicant_name character varying(100) NOT NULL,
    phone character varying(20) NOT NULL,
    email character varying(100) NOT NULL,
    current_location character varying(100) NOT NULL,
    experience character varying(50) NOT NULL,
    current_salary character varying(50) NOT NULL,
    expected_salary character varying(50) NOT NULL,
    resume_url character varying(255) NOT NULL,
    status character varying(50) DEFAULT 'NEW'::character varying NOT NULL,
    notes text,
    status_history jsonb DEFAULT '[]'::jsonb NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


--
-- TOC entry 246 (class 1259 OID 37464)
-- Name: job_applications_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.job_applications_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4223 (class 0 OID 0)
-- Dependencies: 246
-- Name: job_applications_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.job_applications_id_seq OWNED BY public.job_applications.id;


--
-- TOC entry 247 (class 1259 OID 37465)
-- Name: jobs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.jobs (
    id integer NOT NULL,
    title character varying(100) NOT NULL,
    company_name character varying(100) NOT NULL,
    location character varying(100) NOT NULL,
    employment_type character varying(50) NOT NULL,
    experience_required character varying(50) NOT NULL,
    salary_range character varying(50) NOT NULL,
    description text NOT NULL,
    skills_required jsonb DEFAULT '[]'::jsonb NOT NULL,
    responsibilities jsonb DEFAULT '[]'::jsonb NOT NULL,
    qualifications jsonb DEFAULT '[]'::jsonb NOT NULL,
    deadline timestamp with time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone
);


--
-- TOC entry 248 (class 1259 OID 37488)
-- Name: jobs_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.jobs_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4224 (class 0 OID 0)
-- Dependencies: 248
-- Name: jobs_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.jobs_id_seq OWNED BY public.jobs.id;


--
-- TOC entry 249 (class 1259 OID 37489)
-- Name: landing_page_featured_properties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.landing_page_featured_properties (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    property_id integer NOT NULL,
    section_key character varying(50) NOT NULL,
    display_order integer NOT NULL
);


--
-- TOC entry 250 (class 1259 OID 37500)
-- Name: landing_page_featured_properties_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.landing_page_featured_properties_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4225 (class 0 OID 0)
-- Dependencies: 250
-- Name: landing_page_featured_properties_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.landing_page_featured_properties_id_seq OWNED BY public.landing_page_featured_properties.id;


--
-- TOC entry 305 (class 1259 OID 57345)
-- Name: listing_edits; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.listing_edits (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    listing_id integer NOT NULpg_dump: creating SEQUENCE "public.listing_edits_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.listing_edits_id_seq"
pg_dump: creating TABLE "public.listing_pricing_periods"
pg_dump: creating SEQUENCE "public.listing_pricing_periods_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.listing_pricing_periods_id_seq"
pg_dump: creating TABLE "public.listings"
pg_dump: creating SEQUENCE "public.listings_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.listings_id_seq"
pg_dump: creating TABLE "public.loan_inquiries"
L,
    data jsonb NOT NULL
);


--
-- TOC entry 304 (class 1259 OID 57344)
-- Name: listing_edits_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.listing_edits_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4226 (class 0 OID 0)
-- Dependencies: 304
-- Name: listing_edits_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.listing_edits_id_seq OWNED BY public.listing_edits.id;


--
-- TOC entry 251 (class 1259 OID 37501)
-- Name: listing_pricing_periods; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.listing_pricing_periods (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    listing_id integer NOT NULL,
    pricing_period public.listing_pricing_periods_pricing_period_enum NOT NULL,
    price numeric(30,2) NOT NULL,
    advance_type public.listing_pricing_periods_advance_type_enum NOT NULL,
    amount_type public.listing_pricing_periods_amount_type_enum NOT NULL,
    amount numeric(30,2) NOT NULL
);


--
-- TOC entry 252 (class 1259 OID 37515)
-- Name: listing_pricing_periods_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.listing_pricing_periods_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4227 (class 0 OID 0)
-- Dependencies: 252
-- Name: listing_pricing_periods_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.listing_pricing_periods_id_seq OWNED BY public.listing_pricing_periods.id;


--
-- TOC entry 253 (class 1259 OID 37516)
-- Name: listings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.listings (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    property_id integer NOT NULL,
    space_id integer NOT NULL,
    name character varying(100),
    listing_type public.listings_listing_type_enum NOT NULL,
    is_pricing_negotiable boolean DEFAULT true NOT NULL,
    is_trending boolean DEFAULT false NOT NULL,
    on_sale boolean DEFAULT false NOT NULL,
    late_fee_type public.listings_late_fee_type_enum,
    late_fee_amount numeric(12,2),
    approval_status public.listings_approval_status_enum DEFAULT 'pending'::public.listings_approval_status_enum NOT NULL,
    plan_id integer NOT NULL,
    badges text[] DEFAULT '{}'::text[] NOT NULL,
    compare_listing_ids integer[] DEFAULT '{}'::integer[] NOT NULL,
    news_title character varying(300),
    news_banner character varying(500),
    news_content text,
    news_date timestamp with time zone,
    news_listing_ids integer[] DEFAULT '{}'::integer[] NOT NULL,
    similar_listing_ids integer[] DEFAULT '{}'::integer[] NOT NULL
);


--
-- TOC entry 254 (class 1259 OID 37546)
-- Name: listings_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.listings_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4228 (class 0 OID 0)
-- Dependencies: 254
-- Name: listings_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.listings_id_seq OWNED BY public.listings.id;


--
-- TOC entry 255 (class 1259 OID 37547)
-- Name: loan_inquiries; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.loan_inquiries (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    monthly_income numeric(12,2) NOT NULL,
    existing_emi numeric(12,2) NOT NULL,
    tenure_years integer NOT NULL,
    interest_rate numeric(5,2) NOT NULL,
    eligible_loan_amount numeric(14,2) NOT NULL,
    estimatedpg_dump: creating SEQUENCE "public.loan_inquiries_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.loan_inquiries_id_seq"
pg_dump: creating TABLE "public.migrations"
pg_dump: creating SEQUENCE "public.migrations_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.migrations_id_seq"
pg_dump: creating TABLE "public.partner_quotes"
pg_dump: creating SEQUENCE "public.partner_quotes_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.partner_quotes_id_seq"
pg_dump: creating TABLE "public.payments"
pg_dump: creating SEQUENCE "public.payments_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.payments_id_seq"
_emi numeric(12,2) NOT NULL,
    status character varying(20) DEFAULT 'pending'::character varying NOT NULL
);


--
-- TOC entry 256 (class 1259 OID 37564)
-- Name: loan_inquiries_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.loan_inquiries_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4229 (class 0 OID 0)
-- Dependencies: 256
-- Name: loan_inquiries_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.loan_inquiries_id_seq OWNED BY public.loan_inquiries.id;


--
-- TOC entry 257 (class 1259 OID 37565)
-- Name: migrations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.migrations (
    id integer NOT NULL,
    "timestamp" bigint NOT NULL,
    name character varying NOT NULL
);


--
-- TOC entry 258 (class 1259 OID 37573)
-- Name: migrations_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.migrations_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4230 (class 0 OID 0)
-- Dependencies: 258
-- Name: migrations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.migrations_id_seq OWNED BY public.migrations.id;


--
-- TOC entry 259 (class 1259 OID 37574)
-- Name: partner_quotes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.partner_quotes (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    name character varying(100) NOT NULL,
    phone character varying(20) NOT NULL,
    email character varying(100),
    city character varying(100),
    requirement text,
    property_type character varying(100),
    source public.partner_quotes_source_enum NOT NULL,
    status public.partner_quotes_status_enum DEFAULT 'NEW'::public.partner_quotes_status_enum NOT NULL,
    assigned_user_id integer,
    notes text,
    inquiry_count integer DEFAULT 1 NOT NULL,
    next_follow_up_at timestamp without time zone,
    status_history jsonb DEFAULT '[]'::jsonb NOT NULL,
    message text,
    uploaded_documents jsonb DEFAULT '[]'::jsonb,
    property_id character varying(100),
    investment_category character varying(100)
);


--
-- TOC entry 260 (class 1259 OID 37594)
-- Name: partner_quotes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.partner_quotes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4231 (class 0 OID 0)
-- Dependencies: 260
-- Name: partner_quotes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.partner_quotes_id_seq OWNED BY public.partner_quotes.id;


--
-- TOC entry 261 (class 1259 OID 37595)
-- Name: payments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.payments (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    payment_no character varying(50) NOT NULL,
    receipt_no character varying(50),
    agreement_id integer NOT NULL,
    invoice_id integer NOT NULL,
    invoice_no character varying(50) NOT NULL,
    date timestamp without time zone NOT NULL,
    method character varying(100) NOT NULL,
    amount numeric(12,2) NOT NULL,
    status public.payments_status_enum DEFAULT 'Completed'::public.payments_status_enum NOT NULL,
    reference_number character varying(100)
);


--
-- TOC entry 262 (class 1259 OID 37612)
-- Name: payments_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.payments_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4232 (class 0 OID 0)
-- Dependencies: 262
-- Name: payments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE publpg_dump: creating TABLE "public.plan_requests"
pg_dump: creating SEQUENCE "public.plan_requests_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.plan_requests_id_seq"
pg_dump: creating TABLE "public.plans"
pg_dump: creating SEQUENCE "public.plans_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.plans_id_seq"
pg_dump: creating TABLE "public.properties"
pg_dump: creating SEQUENCE "public.properties_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.properties_id_seq"
pg_dump: creating TABLE "public.property_categories"
ic.payments_id_seq OWNED BY public.payments.id;


--
-- TOC entry 263 (class 1259 OID 37613)
-- Name: plan_requests; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.plan_requests (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    plan_id integer NOT NULL,
    status character varying(20) DEFAULT 'pending'::character varying NOT NULL,
    note character varying(255)
);


--
-- TOC entry 264 (class 1259 OID 37625)
-- Name: plan_requests_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.plan_requests_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4233 (class 0 OID 0)
-- Dependencies: 264
-- Name: plan_requests_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.plan_requests_id_seq OWNED BY public.plan_requests.id;


--
-- TOC entry 265 (class 1259 OID 37626)
-- Name: plans; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.plans (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    name character varying(100) NOT NULL,
    slug character varying(100) NOT NULL,
    description character varying(255),
    listings_limit integer DEFAULT 5 NOT NULL,
    price numeric(10,2) DEFAULT 0 NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    is_default boolean DEFAULT false NOT NULL
);


--
-- TOC entry 266 (class 1259 OID 37646)
-- Name: plans_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.plans_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4234 (class 0 OID 0)
-- Dependencies: 266
-- Name: plans_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.plans_id_seq OWNED BY public.plans.id;


--
-- TOC entry 267 (class 1259 OID 37647)
-- Name: properties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.properties (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    property_category_id integer NOT NULL,
    name character varying(100) NOT NULL,
    thumbnail_url character varying(255),
    description text,
    country character varying(100) NOT NULL,
    state character varying(100) NOT NULL,
    city character varying(100) NOT NULL,
    zip_code character varying(20),
    address text NOT NULL,
    location text,
    owner_id integer,
    is_verified boolean DEFAULT true NOT NULL,
    is_listed boolean DEFAULT true NOT NULL,
    pending_thumbnail_url character varying(255),
    metadata jsonb
);


--
-- TOC entry 268 (class 1259 OID 37667)
-- Name: properties_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.properties_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4235 (class 0 OID 0)
-- Dependencies: 268
-- Name: properties_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.properties_id_seq OWNED BY public.properties.id;


--
-- TOC entry 269 (class 1259 OID 37668)
-- Name: property_categories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.property_categories (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    name character varying(100) NOT NULL,
    image_url character varying(255) NOT NULL,
    space_type_id integer NOT NULL,
    property_document_type_id integer,
    status public.propertypg_dump: creating SEQUENCE "public.property_categories_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.property_categories_id_seq"
pg_dump: creating TABLE "public.property_category_document_types"
pg_dump: creating TABLE "public.property_document_types"
pg_dump: creating SEQUENCE "public.property_document_types_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.property_document_types_id_seq"
pg_dump: creating TABLE "public.recent_searches"
pg_dump: creating SEQUENCE "public.recent_searches_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.recent_searches_id_seq"
pg_dump: creating TABLE "public.referrals"
_categories_status_enum DEFAULT 'active'::public.property_categories_status_enum NOT NULL,
    is_featured boolean DEFAULT false NOT NULL
);


--
-- TOC entry 270 (class 1259 OID 37683)
-- Name: property_categories_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.property_categories_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4236 (class 0 OID 0)
-- Dependencies: 270
-- Name: property_categories_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.property_categories_id_seq OWNED BY public.property_categories.id;


--
-- TOC entry 271 (class 1259 OID 37684)
-- Name: property_category_document_types; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.property_category_document_types (
    property_category_id integer NOT NULL,
    property_document_type_id integer CONSTRAINT property_category_document_t_property_document_type_id_not_null NOT NULL
);


--
-- TOC entry 272 (class 1259 OID 37689)
-- Name: property_document_types; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.property_document_types (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    name character varying(100) NOT NULL,
    type public.property_document_types_type_enum NOT NULL,
    is_required boolean DEFAULT false NOT NULL,
    status public.property_document_types_status_enum DEFAULT 'active'::public.property_document_types_status_enum NOT NULL
);


--
-- TOC entry 273 (class 1259 OID 37703)
-- Name: property_document_types_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.property_document_types_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4237 (class 0 OID 0)
-- Dependencies: 273
-- Name: property_document_types_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.property_document_types_id_seq OWNED BY public.property_document_types.id;


--
-- TOC entry 274 (class 1259 OID 37704)
-- Name: recent_searches; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recent_searches (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    query character varying(255) NOT NULL,
    "rawFilters" text
);


--
-- TOC entry 275 (class 1259 OID 37716)
-- Name: recent_searches_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recent_searches_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4238 (class 0 OID 0)
-- Dependencies: 275
-- Name: recent_searches_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recent_searches_id_seq OWNED BY public.recent_searches.id;


--
-- TOC entry 276 (class 1259 OID 37717)
-- Name: referrals; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.referrals (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    referrer_name character varying(100) NOT NULL,
    referrer_phone character varying(20) NOT NULL,
    referrer_email character varying(100),
    friend_name character varying(100) NOT NULL,
    friend_phone character varying(20) NOT NULL,
    friend_email character varying(100),
    service public.referrals_service_enum NOT NULL,
    city character varying(100) NOT NULL,
    status public.referrals_status_enum DEFAULT 'NEW'::public.referrals_status_enum NOT NULL,
    assigned_user_id integer,
    notes text,
    inquiry_count integer DEFAULT 1 NOT NULL,
    next_follow_up_at timestamp without time zone,
    stapg_dump: creating SEQUENCE "public.referrals_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.referrals_id_seq"
pg_dump: creating TABLE "public.section_property_assignments"
pg_dump: creating SEQUENCE "public.section_property_assignments_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.section_property_assignments_id_seq"
pg_dump: creating TABLE "public.shortlists"
pg_dump: creating SEQUENCE "public.shortlists_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.shortlists_id_seq"
pg_dump: creating TABLE "public.space_amenities"
pg_dump: creating TABLE "public.space_attribute_values"
pg_dump: creating SEQUENCE "public.space_attribute_values_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.space_attribute_values_id_seq"
pg_dump: creating TABLE "public.space_attributes"
tus_history jsonb DEFAULT '[]'::jsonb NOT NULL
);


--
-- TOC entry 277 (class 1259 OID 37739)
-- Name: referrals_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.referrals_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4239 (class 0 OID 0)
-- Dependencies: 277
-- Name: referrals_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.referrals_id_seq OWNED BY public.referrals.id;


--
-- TOC entry 278 (class 1259 OID 37740)
-- Name: section_property_assignments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.section_property_assignments (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    section_id integer NOT NULL,
    listing_id integer NOT NULL,
    display_order integer NOT NULL
);


--
-- TOC entry 279 (class 1259 OID 37751)
-- Name: section_property_assignments_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.section_property_assignments_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4240 (class 0 OID 0)
-- Dependencies: 279
-- Name: section_property_assignments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.section_property_assignments_id_seq OWNED BY public.section_property_assignments.id;


--
-- TOC entry 280 (class 1259 OID 37752)
-- Name: shortlists; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.shortlists (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    buyer_id integer NOT NULL,
    listing_id integer NOT NULL
);


--
-- TOC entry 281 (class 1259 OID 37762)
-- Name: shortlists_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.shortlists_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4241 (class 0 OID 0)
-- Dependencies: 281
-- Name: shortlists_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.shortlists_id_seq OWNED BY public.shortlists.id;


--
-- TOC entry 282 (class 1259 OID 37763)
-- Name: space_amenities; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.space_amenities (
    space_id integer NOT NULL,
    amenity_id integer NOT NULL
);


--
-- TOC entry 283 (class 1259 OID 37768)
-- Name: space_attribute_values; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.space_attribute_values (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    space_id integer NOT NULL,
    space_attribute_id integer NOT NULL,
    value text NOT NULL
);


--
-- TOC entry 284 (class 1259 OID 37781)
-- Name: space_attribute_values_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.space_attribute_values_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4242 (class 0 OID 0)
-- Dependencies: 284
-- Name: space_attribute_values_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.space_attribute_values_id_seq OWNED BY public.space_attribute_values.id;


--
-- TOC entry 285 (class 1259 OID 37782)
-- Name: space_attributes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.space_attributes (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    space_type_id integer NOT NULL,
    field_key character varying(100) NOT NULL,
    label chpg_dump: creating SEQUENCE "public.space_attributes_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.space_attributes_id_seq"
pg_dump: creating TABLE "public.space_facilities"
pg_dump: creating TABLE "public.space_images"
pg_dump: creating SEQUENCE "public.space_images_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.space_images_id_seq"
pg_dump: creating TABLE "public.space_types"
pg_dump: creating SEQUENCE "public.space_types_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.space_types_id_seq"
pg_dump: creating TABLE "public.spaces"
pg_dump: creating SEQUENCE "public.spaces_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.spaces_id_seq"
pg_dump: creating TABLE "public.subscriptions"
aracter varying(100) NOT NULL,
    field_type public.space_attributes_field_type_enum NOT NULL,
    is_required boolean DEFAULT false NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL,
    status public.space_attributes_status_enum DEFAULT 'active'::public.space_attributes_status_enum NOT NULL
);


--
-- TOC entry 286 (class 1259 OID 37800)
-- Name: space_attributes_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.space_attributes_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4243 (class 0 OID 0)
-- Dependencies: 286
-- Name: space_attributes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.space_attributes_id_seq OWNED BY public.space_attributes.id;


--
-- TOC entry 287 (class 1259 OID 37801)
-- Name: space_facilities; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.space_facilities (
    space_id integer NOT NULL,
    facility_id integer NOT NULL
);


--
-- TOC entry 288 (class 1259 OID 37806)
-- Name: space_images; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.space_images (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    space_id integer NOT NULL,
    url character varying(255) NOT NULL,
    is_primary boolean DEFAULT false NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL,
    approval_status character varying(20) DEFAULT 'pending'::character varying NOT NULL
);


--
-- TOC entry 289 (class 1259 OID 37822)
-- Name: space_images_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.space_images_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4244 (class 0 OID 0)
-- Dependencies: 289
-- Name: space_images_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.space_images_id_seq OWNED BY public.space_images.id;


--
-- TOC entry 290 (class 1259 OID 37823)
-- Name: space_types; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.space_types (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    name character varying(100) NOT NULL,
    status public.space_types_status_enum DEFAULT 'active'::public.space_types_status_enum NOT NULL,
    description text
);


--
-- TOC entry 291 (class 1259 OID 37836)
-- Name: space_types_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.space_types_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4245 (class 0 OID 0)
-- Dependencies: 291
-- Name: space_types_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.space_types_id_seq OWNED BY public.space_types.id;


--
-- TOC entry 292 (class 1259 OID 37837)
-- Name: spaces; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.spaces (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    property_id integer NOT NULL,
    space_type_id integer NOT NULL,
    code character varying(100) NOT NULL,
    video_url character varying(255),
    pending_video_url character varying(255)
);


--
-- TOC entry 293 (class 1259 OID 37850)
-- Name: spaces_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.spaces_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4246 (class 0 OID 0)
-- Dependencies: 293
-- Name: spaces_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.spaces_id_seq OWNED BY public.spaces.id;


--
-- TOC entry 294 (class 12pg_dump: creating SEQUENCE "public.subscriptions_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.subscriptions_id_seq"
pg_dump: creating TABLE "public.tenant_details"
pg_dump: creating SEQUENCE "public.tenant_details_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.tenant_details_id_seq"
pg_dump: creating TABLE "public.users"
pg_dump: creating SEQUENCE "public.users_id_seq"
pg_dump: creating SEQUENCE OWNED BY "public.users_id_seq"
pg_dump: creating TABLE "public.viewed_properties"
pg_dump: creating SEQUENCE "public.viewed_properties_id_seq"
59 OID 37851)
-- Name: subscriptions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.subscriptions (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    listings_used integer DEFAULT 0 NOT NULL,
    plan_ids integer[] DEFAULT '{}'::integer[] NOT NULL
);


--
-- TOC entry 295 (class 1259 OID 37866)
-- Name: subscriptions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.subscriptions_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4247 (class 0 OID 0)
-- Dependencies: 295
-- Name: subscriptions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.subscriptions_id_seq OWNED BY public.subscriptions.id;


--
-- TOC entry 296 (class 1259 OID 37867)
-- Name: tenant_details; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tenant_details (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    gender character varying(10),
    date_of_birth date,
    blood_group character varying(10),
    occupation character varying(100),
    nid character varying(50),
    religion character varying(50),
    alt_phone character varying(20),
    country character varying(100),
    state character varying(100),
    city character varying(100),
    zip_code character varying(20),
    address text
);


--
-- TOC entry 297 (class 1259 OID 37878)
-- Name: tenant_details_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tenant_details_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4248 (class 0 OID 0)
-- Dependencies: 297
-- Name: tenant_details_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.tenant_details_id_seq OWNED BY public.tenant_details.id;


--
-- TOC entry 298 (class 1259 OID 37879)
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    "firstName" character varying(50) NOT NULL,
    "lastName" character varying(50) DEFAULT ''::character varying NOT NULL,
    email character varying NOT NULL,
    phone character varying(20),
    password character varying NOT NULL,
    role character varying(50) DEFAULT 'user'::character varying NOT NULL,
    status character varying(50) DEFAULT 'approved'::character varying NOT NULL,
    "optOutDealerResponse" boolean DEFAULT false NOT NULL,
    "optOutReason" text,
    parent_id integer,
    ai_voice_url character varying(255),
    ai_introduction_text text,
    ai_card_design character varying(100)
);


--
-- TOC entry 299 (class 1259 OID 37900)
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4249 (class 0 OID 0)
-- Dependencies: 299
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- TOC entry 300 (class 1259 OID 37901)
-- Name: viewed_properties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.viewed_properties (
    id integer NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    user_id integer NOT NULL,
    property_id integer NOT NULL
);


--
-- TOC entry 301 (class 1259 OID 37911)
-- Name: viewed_properties_pg_dump: creating SEQUENCE OWNED BY "public.viewed_properties_id_seq"
pg_dump: creating DEFAULT "public.ad_performance id"
pg_dump: creating DEFAULT "public.agreements id"
pg_dump: creating DEFAULT "public.amenities id"
pg_dump: creating DEFAULT "public.badges id"
pg_dump: creating DEFAULT "public.bookings id"
pg_dump: creating DEFAULT "public.contacted_properties id"
pg_dump: creating DEFAULT "public.expenses id"
pg_dump: creating DEFAULT "public.facilities id"
pg_dump: creating DEFAULT "public.faqs id"
pg_dump: creating DEFAULT "public.fsl_bookings id"
pg_dump: creating DEFAULT "public.homepage_sections id"
pg_dump: creating DEFAULT "public.incomes id"
pg_dump: creating DEFAULT "public.invest_config id"
pg_dump: creating DEFAULT "public.invoices id"
pg_dump: creating DEFAULT "public.job_applications id"
pg_dump: creating DEFAULT "public.jobs id"
pg_dump: creating DEFAULT "public.landing_page_featured_properties id"
id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.viewed_properties_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 4250 (class 0 OID 0)
-- Dependencies: 301
-- Name: viewed_properties_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.viewed_properties_id_seq OWNED BY public.viewed_properties.id;


--
-- TOC entry 3582 (class 2604 OID 37912)
-- Name: ad_performance id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ad_performance ALTER COLUMN id SET DEFAULT nextval('public.ad_performance_id_seq'::regclass);


--
-- TOC entry 3588 (class 2604 OID 37913)
-- Name: agreements id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.agreements ALTER COLUMN id SET DEFAULT nextval('public.agreements_id_seq'::regclass);


--
-- TOC entry 3598 (class 2604 OID 37914)
-- Name: amenities id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.amenities ALTER COLUMN id SET DEFAULT nextval('public.amenities_id_seq'::regclass);


--
-- TOC entry 3602 (class 2604 OID 37915)
-- Name: badges id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.badges ALTER COLUMN id SET DEFAULT nextval('public.badges_id_seq'::regclass);


--
-- TOC entry 3607 (class 2604 OID 37916)
-- Name: bookings id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings ALTER COLUMN id SET DEFAULT nextval('public.bookings_id_seq'::regclass);


--
-- TOC entry 3614 (class 2604 OID 37917)
-- Name: contacted_properties id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contacted_properties ALTER COLUMN id SET DEFAULT nextval('public.contacted_properties_id_seq'::regclass);


--
-- TOC entry 3617 (class 2604 OID 37918)
-- Name: expenses id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.expenses ALTER COLUMN id SET DEFAULT nextval('public.expenses_id_seq'::regclass);


--
-- TOC entry 3622 (class 2604 OID 37919)
-- Name: facilities id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facilities ALTER COLUMN id SET DEFAULT nextval('public.facilities_id_seq'::regclass);


--
-- TOC entry 3774 (class 2604 OID 40964)
-- Name: faqs id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.faqs ALTER COLUMN id SET DEFAULT nextval('public.faqs_id_seq'::regclass);


--
-- TOC entry 3627 (class 2604 OID 37920)
-- Name: fsl_bookings id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fsl_bookings ALTER COLUMN id SET DEFAULT nextval('public.fsl_bookings_id_seq'::regclass);


--
-- TOC entry 3631 (class 2604 OID 37921)
-- Name: homepage_sections id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.homepage_sections ALTER COLUMN id SET DEFAULT nextval('public.homepage_sections_id_seq'::regclass);


--
-- TOC entry 3635 (class 2604 OID 37922)
-- Name: incomes id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.incomes ALTER COLUMN id SET DEFAULT nextval('public.incomes_id_seq'::regclass);


--
-- TOC entry 3640 (class 2604 OID 37923)
-- Name: invest_config id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invest_config ALTER COLUMN id SET DEFAULT nextval('public.invest_config_id_seq'::regclass);


--
-- TOC entry 3643 (class 2604 OID 37924)
-- Name: invoices id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invoices ALTER COLUMN id SET DEFAULT nextval('public.invoices_id_seq'::regclass);


--
-- TOC entry 3648 (class 2604 OID 37925)
-- Name: job_applications id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.job_applications ALTER COLUMN id SET DEFAULT nextval('public.job_applications_id_seq'::regclass);


--
-- TOC entry 3653 (class 2604 OID 37926)
-- Name: jobs id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jobs ALTER COLUMN id SET DEFAULT nextval('public.jobs_id_seq'::regclass);


--
-- TOC entry 3659 (class 2604 OID 37927)
-- Name: landing_pg_dump: creating DEFAULT "public.listing_edits id"
pg_dump: creating DEFAULT "public.listing_pricing_periods id"
pg_dump: creating DEFAULT "public.listings id"
pg_dump: creating DEFAULT "public.loan_inquiries id"
pg_dump: creating DEFAULT "public.migrations id"
pg_dump: creating DEFAULT "public.partner_quotes id"
pg_dump: creating DEFAULT "public.payments id"
pg_dump: creating DEFAULT "public.plan_requests id"
pg_dump: creating DEFAULT "public.plans id"
pg_dump: creating DEFAULT "public.properties id"
pg_dump: creating DEFAULT "public.property_categories id"
pg_dump: creating DEFAULT "public.property_document_types id"
pg_dump: creating DEFAULT "public.recent_searches id"
pg_dump: creating DEFAULT "public.referrals id"
pg_dump: creating DEFAULT "public.section_property_assignments id"
pg_dump: creating DEFAULT "public.shortlists id"
pg_dump: creating DEFAULT "public.space_attribute_values id"
page_featured_properties id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.landing_page_featured_properties ALTER COLUMN id SET DEFAULT nextval('public.landing_page_featured_properties_id_seq'::regclass);


--
-- TOC entry 3777 (class 2604 OID 57348)
-- Name: listing_edits id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_edits ALTER COLUMN id SET DEFAULT nextval('public.listing_edits_id_seq'::regclass);


--
-- TOC entry 3662 (class 2604 OID 37928)
-- Name: listing_pricing_periods id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_pricing_periods ALTER COLUMN id SET DEFAULT nextval('public.listing_pricing_periods_id_seq'::regclass);


--
-- TOC entry 3665 (class 2604 OID 37929)
-- Name: listings id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listings ALTER COLUMN id SET DEFAULT nextval('public.listings_id_seq'::regclass);


--
-- TOC entry 3676 (class 2604 OID 37930)
-- Name: loan_inquiries id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.loan_inquiries ALTER COLUMN id SET DEFAULT nextval('public.loan_inquiries_id_seq'::regclass);


--
-- TOC entry 3680 (class 2604 OID 37931)
-- Name: migrations id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.migrations ALTER COLUMN id SET DEFAULT nextval('public.migrations_id_seq'::regclass);


--
-- TOC entry 3681 (class 2604 OID 37932)
-- Name: partner_quotes id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partner_quotes ALTER COLUMN id SET DEFAULT nextval('public.partner_quotes_id_seq'::regclass);


--
-- TOC entry 3688 (class 2604 OID 37933)
-- Name: payments id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments ALTER COLUMN id SET DEFAULT nextval('public.payments_id_seq'::regclass);


--
-- TOC entry 3692 (class 2604 OID 37934)
-- Name: plan_requests id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plan_requests ALTER COLUMN id SET DEFAULT nextval('public.plan_requests_id_seq'::regclass);


--
-- TOC entry 3696 (class 2604 OID 37935)
-- Name: plans id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plans ALTER COLUMN id SET DEFAULT nextval('public.plans_id_seq'::regclass);


--
-- TOC entry 3704 (class 2604 OID 37936)
-- Name: properties id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.properties ALTER COLUMN id SET DEFAULT nextval('public.properties_id_seq'::regclass);


--
-- TOC entry 3709 (class 2604 OID 37937)
-- Name: property_categories id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_categories ALTER COLUMN id SET DEFAULT nextval('public.property_categories_id_seq'::regclass);


--
-- TOC entry 3714 (class 2604 OID 37938)
-- Name: property_document_types id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_document_types ALTER COLUMN id SET DEFAULT nextval('public.property_document_types_id_seq'::regclass);


--
-- TOC entry 3719 (class 2604 OID 37939)
-- Name: recent_searches id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recent_searches ALTER COLUMN id SET DEFAULT nextval('public.recent_searches_id_seq'::regclass);


--
-- TOC entry 3722 (class 2604 OID 37940)
-- Name: referrals id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.referrals ALTER COLUMN id SET DEFAULT nextval('public.referrals_id_seq'::regclass);


--
-- TOC entry 3728 (class 2604 OID 37941)
-- Name: section_property_assignments id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.section_property_assignments ALTER COLUMN id SET DEFAULT nextval('public.section_property_assignments_id_seq'::regclass);


--
-- TOC entry 3731 (class 2604 OID 37942)
-- Name: shortlists id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shortlists ALTER COLUMN id SET DEFAULT nextval('public.shortlists_id_seq'::regclass);


--
-- TOC entry 3734 (class 2604 OID 37943)
-- Name: space_attribute_values id; Type: DEFAULT; Scpg_dump: creating DEFAULT "public.space_attributes id"
pg_dump: creating DEFAULT "public.space_images id"
pg_dump: creating DEFAULT "public.space_types id"
pg_dump: creating DEFAULT "public.spaces id"
pg_dump: creating DEFAULT "public.subscriptions id"
pg_dump: creating DEFAULT "public.tenant_details id"
pg_dump: creating DEFAULT "public.users id"
pg_dump: creating DEFAULT "public.viewed_properties id"
pg_dump: processing data for table "public.ad_performance"
pg_dump: dumping contents of table "public.ad_performance"
hema: public; Owner: -
--

ALTER TABLE ONLY public.space_attribute_values ALTER COLUMN id SET DEFAULT nextval('public.space_attribute_values_id_seq'::regclass);


--
-- TOC entry 3737 (class 2604 OID 37944)
-- Name: space_attributes id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_attributes ALTER COLUMN id SET DEFAULT nextval('public.space_attributes_id_seq'::regclass);


--
-- TOC entry 3743 (class 2604 OID 37945)
-- Name: space_images id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_images ALTER COLUMN id SET DEFAULT nextval('public.space_images_id_seq'::regclass);


--
-- TOC entry 3749 (class 2604 OID 37946)
-- Name: space_types id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_types ALTER COLUMN id SET DEFAULT nextval('public.space_types_id_seq'::regclass);


--
-- TOC entry 3753 (class 2604 OID 37947)
-- Name: spaces id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.spaces ALTER COLUMN id SET DEFAULT nextval('public.spaces_id_seq'::regclass);


--
-- TOC entry 3756 (class 2604 OID 37948)
-- Name: subscriptions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subscriptions ALTER COLUMN id SET DEFAULT nextval('public.subscriptions_id_seq'::regclass);


--
-- TOC entry 3761 (class 2604 OID 37949)
-- Name: tenant_details id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tenant_details ALTER COLUMN id SET DEFAULT nextval('public.tenant_details_id_seq'::regclass);


--
-- TOC entry 3764 (class 2604 OID 37950)
-- Name: users id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- TOC entry 3771 (class 2604 OID 37951)
-- Name: viewed_properties id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.viewed_properties ALTER COLUMN id SET DEFAULT nextval('public.viewed_properties_id_seq'::regclass);


--
-- TOC entry 4116 (class 0 OID 37215)
-- Dependencies: 219
-- Data for Name: ad_performance; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.ad_performance (id, created_at, updated_at, deleted_at, user_id, listing_id, impressions, clicks, date) FROM stdin;
1	2026-06-30 16:05:11.33689	2026-06-30 16:05:11.33689	\N	40	1	817	17	2026-06-26 16:05:11.244
2	2026-06-30 16:05:11.949426	2026-06-30 16:05:11.949426	\N	40	1	761	23	2026-06-27 16:05:11.856
3	2026-06-30 16:05:12.555295	2026-06-30 16:05:12.555295	\N	40	1	823	43	2026-06-28 16:05:12.462
4	2026-06-30 16:05:13.16141	2026-06-30 16:05:13.16141	\N	40	1	681	17	2026-06-29 16:05:13.068
5	2026-06-30 16:05:13.767869	2026-06-30 16:05:13.767869	\N	40	1	864	47	2026-06-30 16:05:13.675
6	2026-07-01 08:42:45.032567	2026-07-01 08:42:45.032567	\N	26	1	785	25	2026-06-27 08:42:44.939
7	2026-07-01 08:42:45.642367	2026-07-01 08:42:45.642367	\N	26	1	671	30	2026-06-28 08:42:45.55
8	2026-07-01 08:42:46.247699	2026-07-01 08:42:46.247699	\N	26	1	772	17	2026-06-29 08:42:46.155
9	2026-07-01 08:42:46.853452	2026-07-01 08:42:46.853452	\N	26	1	722	38	2026-06-30 08:42:46.761
10	2026-07-01 08:42:47.458863	2026-07-01 08:42:47.458863	\N	26	1	796	50	2026-07-01 08:42:47.366
11	2026-07-14 10:05:23.366277	2026-07-14 10:05:23.366277	\N	54	1	533	11	2026-07-10 10:05:23.273
12	2026-07-14 10:05:23.928483	2026-07-14 10:05:23.928483	\N	54	1	663	23	2026-07-11 10:05:23.836
13	2026-07-14 10:05:24.483914	2026-07-14 10:05:24.483914	\N	54	1	714	48	2026-07-12 10:05:24.391
14	2026-07-14 10:05:25.039348	2026-07-14 10:05:25.039348	\N	54	1	570	25	2026-07-13 10:05:24.946
15	2026-07-14 10:05:25.594799	2026-07-14 10:05:25.594799	\N	54	1	520	16	2026-07-14 10:05:25.502
16	2026-07-15 05:30:46.56949	2026-07-15 05:30:46.56949	\N	56	1	576	20	2026-07-11 05:30:46.475
17	2026-07-15 05:30:47.132985	2026-07-15 05:30:47.132985	\N	56	1	511	21	2026-07-12 05:30:47.04
18	2026-07-15 05:30:47.689327	2026-07-15 05:30:47.689327	\N	56	1	535	23	2026-07-13 05:30:47.596
19	2026-07-15 05:30:48.245672	2026-07-15 05:30:48.245672	\N	56	1	897	57	2026-07-14 05:30:48.152
20	2026-07-15 05:30:4pg_dump: processing data for table "public.agreements"
pg_dump: dumping contents of table "public.agreements"
pg_dump: processing data for table "public.amenities"
pg_dump: dumping contents of table "public.amenities"
8.802514	2026-07-15 05:30:48.802514	\N	56	1	701	46	2026-07-15 05:30:48.709
\.


--
-- TOC entry 4118 (class 0 OID 37232)
-- Dependencies: 221
-- Data for Name: agreements; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.agreements (id, created_at, updated_at, deleted_at, agreement_no, agreement_date, space_id, tenant_id, booking_id, start_date, end_date, status, tenant_signed, tenant_signed_date, owner_signed, owner_signed_date, payment_type, payment_amount, invoiced_amount, invoice_status, history) FROM stdin;
7	2026-06-15 11:08:34.418102	2026-06-15 11:08:34.418102	\N	AG-20260615-00003	2026-06-15 11:08:34.418102	41	20	\N	2026-06-21 00:00:00	2027-06-21 00:00:00	Signed	t	\N	t	\N	Security Deposit	0.22	0.00	Pending	[]
\.


--
-- TOC entry 4120 (class 0 OID 37264)
-- Dependencies: 223
-- Data for Name: amenities; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.amenities (id, created_at, updated_at, deleted_at, property_category_id, name, icon, status) FROM stdin;
1	2026-06-08 06:10:55.27	2026-06-08 06:10:55.27	\N	1	Elevator	elevator	active
2	2026-06-08 06:10:56.232	2026-06-08 06:10:56.232	\N	1	Power Backup	power	active
3	2026-06-08 06:10:57.193	2026-06-08 06:10:57.193	\N	1	Gymnasium	gym	active
4	2026-06-08 06:10:58.153	2026-06-08 06:10:58.153	\N	1	Reserved Parking	parking	active
5	2026-06-08 06:11:03.429	2026-06-08 06:11:03.429	\N	2	Elevator	elevator	active
6	2026-06-08 06:11:04.385	2026-06-08 06:11:04.385	\N	2	Power Backup	power	active
7	2026-06-08 06:11:05.347	2026-06-08 06:11:05.347	\N	2	Gymnasium	gym	active
8	2026-06-08 06:11:06.306	2026-06-08 06:11:06.306	\N	2	Reserved Parking	parking	active
9	2026-06-08 06:11:12.782	2026-06-08 06:11:12.782	\N	3	Private Garden	flower	active
10	2026-06-08 06:11:13.74	2026-06-08 06:11:13.74	\N	3	Pet Friendly	dog	active
11	2026-06-08 06:11:14.697	2026-06-08 06:11:14.697	\N	3	Garage	garage	active
12	2026-06-08 06:11:19.016	2026-06-08 06:11:19.016	\N	4	Private Garden	flower	active
13	2026-06-08 06:11:19.983	2026-06-08 06:11:19.983	\N	4	Pet Friendly	dog	active
14	2026-06-08 06:11:20.938	2026-06-08 06:11:20.938	\N	4	Garage	garage	active
15	2026-06-08 06:11:26.451	2026-06-08 06:11:26.451	\N	5	Private Swimming Pool	pool	active
16	2026-06-08 06:11:27.407	2026-06-08 06:11:27.407	\N	5	Home Theater	movie	active
17	2026-06-08 06:11:28.364	2026-06-08 06:11:28.364	\N	5	Private Gym	gym	active
18	2026-06-08 06:11:32.675	2026-06-08 06:11:32.675	\N	6	Private Swimming Pool	pool	active
19	2026-06-08 06:11:33.633	2026-06-08 06:11:33.633	\N	6	Home Theater	movie	active
20	2026-06-08 06:11:34.606	2026-06-08 06:11:34.606	\N	6	Private Gym	gym	active
21	2026-06-08 06:11:40.112	2026-06-08 06:11:40.112	\N	7	High-Speed Internet	wifi	active
22	2026-06-08 06:11:41.067	2026-06-08 06:11:41.067	\N	7	Conference Room Access	video	active
23	2026-06-08 06:11:42.036	2026-06-08 06:11:42.036	\N	7	Cafeteria / Pantry	coffee	active
24	2026-06-08 06:11:46.365	2026-06-08 06:11:46.365	\N	8	High-Speed Internet	wifi	active
25	2026-06-08 06:11:47.32	2026-06-08 06:11:47.32	\N	8	Conference Room Access	video	active
26	2026-06-08 06:11:48.279	2026-06-08 06:11:48.279	\N	8	Cafeteria / Pantry	coffee	active
27	2026-06-08 06:11:53.785	2026-06-08 06:11:53.785	\N	9	Water Connection	water	active
28	2026-06-08 06:11:54.743	2026-06-08 06:11:54.743	\N	9	Electricity Connection	zap	active
29	2026-06-08 06:11:58.115	2026-06-08 06:11:58.115	\N	10	Water Connection	water	active
30	2026-06-08 06:11:59.077	2026-06-08 06:11:59.077	\N	10	Electricity Connection	zap	active
31	2026-06-08 06:12:03.622	2026-06-08 06:12:03.622	\N	11	Road Connectivity	road	active
32	2026-06-08 06:12:08.168	2026-06-08 06:12:08.168	\N	12	Free WiFi	wifi	active
33	2026-06-08 06:12:09.137	2026-06-08 06:12:09.137	\N	12	Washing Machine Access	washing-machine	active
34	2026-06-08 06:12:10.093	2026-06-08 06:12:10.093	\N	12	Air Conditioning	wind	active
35	2026-06-08 06:12:14.397	2026-06-08 06:12:14.397	\N	13	Free WiFi	wifi	active
36	2026-06-08 06:12:15.356	2026-06-08 06:12:15.356	\N	13	Washing Machine Access	washing-machine	active
37	2026-06-08 06:12:16.308	2026-06-08 06:12:pg_dump: processing data for table "public.badges"
pg_dump: dumping contents of table "public.badges"
pg_dump: processing data for table "public.bookings"
pg_dump: dumping contents of table "public.bookings"
pg_dump: processing data for table "public.contacted_properties"
pg_dump: dumping contents of table "public.contacted_properties"
pg_dump: processing data for table "public.expenses"
pg_dump: dumping contents of table "public.expenses"
16.308	\N	13	Air Conditioning	wind	active
38	2026-06-08 06:12:21.815	2026-06-08 06:12:21.815	\N	14	Swimming Pool	pool	active
39	2026-06-08 06:12:22.77	2026-06-08 06:12:22.77	\N	14	Club House	home	active
40	2026-06-08 06:12:27.428	2026-06-08 06:12:27.428	\N	15	Barbecue Pit	bbq	active
41	2026-06-08 06:12:28.387	2026-06-08 06:12:28.387	\N	15	Bonfire Area	fire	active
42	2026-06-08 06:12:32.967	2026-06-08 06:12:32.967	\N	16	Gym	gym	active
43	2026-06-08 06:12:33.919	2026-06-08 06:12:33.919	\N	16	Gaming Zone	game	active
44	2026-06-08 06:12:38.468	2026-06-08 06:12:38.468	\N	17	Bunk Beds	bed	active
45	2026-06-08 06:12:39.428	2026-06-08 06:12:39.428	\N	17	Locker Facility	lock	active
46	2026-06-08 06:12:42.768	2026-06-08 06:12:42.768	\N	18	Bunk Beds	bed	active
47	2026-06-08 06:12:43.725	2026-06-08 06:12:43.725	\N	18	Locker Facility	lock	active
\.


--
-- TOC entry 4122 (class 0 OID 37276)
-- Dependencies: 225
-- Data for Name: badges; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.badges (id, created_at, updated_at, deleted_at, name, color, status) FROM stdin;
1	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Verified	#10b981	active
2	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Active	#3b82f6	active
3	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Trending	#a855f7	active
4	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Hot Deal	#f43f5e	active
5	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Premium	#f59e0b	active
6	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	New	#14b8a6	active
7	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Negotiable	#6366f1	active
8	2026-07-09 07:53:09.207734	2026-07-09 07:53:09.207734	\N	Discounted	#f97316	active
9	2026-07-09 09:42:49.586775	2026-07-09 09:42:49.586775	\N	testing	#000000	active
\.


--
-- TOC entry 4124 (class 0 OID 37290)
-- Dependencies: 227
-- Data for Name: bookings; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.bookings (id, created_at, updated_at, deleted_at, booking_no, booking_date, space_id, tenant_id, check_in, check_out, pricing_type, price, duration, total_amount, deposit_type, deposit_amount, booking_type, status, has_agreement, source) FROM stdin;
\.


--
-- TOC entry 4126 (class 0 OID 37317)
-- Dependencies: 229
-- Data for Name: contacted_properties; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.contacted_properties (id, created_at, updated_at, deleted_at, user_id, property_id, inquiry_message, guest_name, guest_phone, guest_email) FROM stdin;
2	2026-06-29 13:57:11.193869	2026-06-29 13:57:11.193869	\N	\N	44	Lead form submitted by Mohd Saqlain (Email: saqlainowner@gmail.com, Phone: 6392888095)	Mohd Saqlain	6392888095	saqlainowner@gmail.com
3	2026-07-04 06:37:36.77686	2026-07-04 06:37:36.77686	\N	\N	47	Unlocked/revealed phone number	\N	\N	\N
4	2026-07-04 13:17:47.378999	2026-07-04 13:17:47.378999	\N	\N	47	Unlocked/revealed phone number	\N	\N	\N
5	2026-07-07 06:12:10.191455	2026-07-07 06:12:10.191455	\N	\N	47	Requested phone number access	\N	\N	\N
6	2026-07-10 15:58:02.293765	2026-07-10 15:58:02.293765	\N	\N	80	Requested phone number access	\N	\N	\N
7	2026-07-14 11:41:49.993228	2026-07-14 11:41:49.993228	\N	\N	80	Requested phone number access	\N	\N	\N
8	2026-07-14 13:03:47.282681	2026-07-14 13:03:47.282681	\N	\N	82	Lead form submitted by mohammad (Email: mohammad@gmail.com, Phone: 8004074721)	\N	\N	\N
\.


--
-- TOC entry 4128 (class 0 OID 37329)
-- Dependencies: 231
-- Data for Name: expenses; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.expenses (id, created_at, updated_at, deleted_at, title, amount, attachment, description, status, date) FROM stdin;
1	2026-06-10 00:55:45.228	2026-06-10 00:55:45.228	\N	Property Tax Payment	8500.00	-	Quarterly property tax payment	Approved	2026-06-10 00:55:45.228
2	2026-06-10 00:55:45.982	2026-06-10 00:55:45.982	\N	Fire Safety Equipment Inspection	425.00	-	Annual fire safety equipment inspection and maintenance	Approved	2026-06-10 00:55:45.982
3	2026-06-10 00:55:46.731	2026-06-10 00:55:46.731	\N	Garbage Collection Service	2pg_dump: processing data for table "public.facilities"
pg_dump: dumping contents of table "public.facilities"
00.00	-	Monthly garbage and waste collection service	Approved	2026-06-10 00:55:46.731
4	2026-06-10 00:55:47.48	2026-06-10 00:55:47.48	\N	Legal Consultation Fee	500.00	-	Legal consultation for property management	Rejected	2026-06-10 00:55:47.48
5	2026-06-10 00:55:48.229	2026-06-10 00:55:48.229	\N	Painting - Common Areas	1250.00	-	Interior painting of common areas and hallways	Approved	2026-06-10 00:55:48.229
6	2026-06-10 00:55:48.979	2026-06-10 00:55:48.979	\N	Roof Repair	5500.00	-	Major roof repair and waterproofing	Approved	2026-06-10 00:55:48.979
7	2026-06-10 00:55:49.729	2026-06-10 00:55:49.729	\N	Water Bill - Building	675.00	-	Monthly water bill for entire building	Approved	2026-06-10 00:55:49.729
8	2026-06-10 00:55:50.49	2026-06-10 00:55:50.49	\N	Elevator Maintenance	900.00	-	Quarterly elevator maintenance and inspection	Approved	2026-06-10 00:55:50.49
9	2026-06-10 00:55:51.24	2026-06-10 00:55:51.24	\N	Cleaning Supplies	175.25	-	Monthly cleaning supplies and equipment	Approved	2026-06-10 00:55:51.24
10	2026-06-10 00:55:51.993	2026-06-10 00:55:51.993	\N	Security Service Contract	2000.00	-	Monthly security service contract payment	Approved	2026-06-10 00:55:51.993
\.


--
-- TOC entry 4130 (class 0 OID 37346)
-- Dependencies: 233
-- Data for Name: facilities; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.facilities (id, created_at, updated_at, deleted_at, property_category_id, name, facility_type, is_mandatory, icon, status) FROM stdin;
1	2026-06-08 06:10:59.117	2026-06-08 06:10:59.117	\N	1	24/7 Security Patrol	Security	t	shield	active
2	2026-06-08 06:11:00.077	2026-06-08 06:11:00.077	\N	1	CCTV Surveillance	Security	t	cctv	active
3	2026-06-08 06:11:01.035	2026-06-08 06:11:01.035	\N	1	Garbage Collection	Maintenance	f	trash	active
4	2026-06-08 06:11:07.268	2026-06-08 06:11:07.268	\N	2	24/7 Security Patrol	Security	t	shield	active
5	2026-06-08 06:11:08.232	2026-06-08 06:11:08.232	\N	2	CCTV Surveillance	Security	t	cctv	active
6	2026-06-08 06:11:09.189	2026-06-08 06:11:09.189	\N	2	Garbage Collection	Maintenance	f	trash	active
7	2026-06-08 06:11:15.655	2026-06-08 06:11:15.655	\N	3	Waste Disposal	Maintenance	f	trash	active
8	2026-06-08 06:11:16.611	2026-06-08 06:11:16.611	\N	3	Security Alarm	Security	f	bell	active
9	2026-06-08 06:11:21.897	2026-06-08 06:11:21.897	\N	4	Waste Disposal	Maintenance	f	trash	active
10	2026-06-08 06:11:22.853	2026-06-08 06:11:22.853	\N	4	Security Alarm	Security	f	bell	active
11	2026-06-08 06:11:29.322	2026-06-08 06:11:29.322	\N	5	Caretaker Service	Services	t	user	active
12	2026-06-08 06:11:30.278	2026-06-08 06:11:30.278	\N	5	24/7 Gate Security	Security	t	shield	active
13	2026-06-08 06:11:35.56	2026-06-08 06:11:35.56	\N	6	Caretaker Service	Services	t	user	active
14	2026-06-08 06:11:36.516	2026-06-08 06:11:36.516	\N	6	24/7 Gate Security	Security	t	shield	active
15	2026-06-08 06:11:42.999	2026-06-08 06:11:42.999	\N	7	Receptionist Service	Services	f	user	active
16	2026-06-08 06:11:43.954	2026-06-08 06:11:43.954	\N	7	IT Support Desk	Support	f	monitor	active
17	2026-06-08 06:11:49.239	2026-06-08 06:11:49.239	\N	8	Receptionist Service	Services	f	user	active
18	2026-06-08 06:11:50.194	2026-06-08 06:11:50.194	\N	8	IT Support Desk	Support	f	monitor	active
19	2026-06-08 06:11:55.703	2026-06-08 06:11:55.703	\N	9	Fenced Boundary	Security	f	fence	active
20	2026-06-08 06:12:00.033	2026-06-08 06:12:00.033	\N	10	Fenced Boundary	Security	f	fence	active
21	2026-06-08 06:12:04.579	2026-06-08 06:12:04.579	\N	11	Security Patrol	Security	f	shield	active
22	2026-06-08 06:12:11.053	2026-06-08 06:12:11.053	\N	12	Daily Housekeeping	Maintenance	t	broom	active
23	2026-06-08 06:12:12.011	2026-06-08 06:12:12.011	\N	12	Mess facility	Services	f	food	active
24	2026-06-08 06:12:17.27	2026-06-08 06:12:17.27	\N	13	Daily Housekeeping	Maintenance	t	broom	active
25	2026-06-08 06:12:18.226	2026-06-08 06:12:18.226	\N	13	Mess facility	Services	f	food	active
26	2026-06-08 06:12:23.73	2026-06-08 06:12:23.73	\N	14	Intercom Facility	Communication	f	phone	active
27	2026-06-08 06:12:29.347	2026-06-08 06:12:29.347	\N	15	Caretaker	Servipg_dump: processing data for table "public.faqs"
pg_dump: dumping contents of table "public.faqs"
pg_dump: processing data for table "public.fsl_bookings"
pg_dump: dumping contents of table "public.fsl_bookings"
pg_dump: processing data for table "public.homepage_sections"
pg_dump: dumping contents of table "public.homepage_sections"
ces	t	user	active
28	2026-06-08 06:12:34.877	2026-06-08 06:12:34.877	\N	16	Community Host	Services	f	user	active
29	2026-06-08 06:12:40.382	2026-06-08 06:12:40.382	\N	17	Warden Support	Services	t	user	active
30	2026-06-08 06:12:44.679	2026-06-08 06:12:44.679	\N	18	Warden Support	Services	t	user	active
\.


--
-- TOC entry 4200 (class 0 OID 40961)
-- Dependencies: 303
-- Data for Name: faqs; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.faqs (id, created_at, updated_at, deleted_at, question, answer) FROM stdin;
\.


--
-- TOC entry 4132 (class 0 OID 37360)
-- Dependencies: 235
-- Data for Name: fsl_bookings; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.fsl_bookings (id, created_at, updated_at, deleted_at, user_id, listing_id, slot_date, status) FROM stdin;
1	2026-06-30 06:23:49.786409	2026-06-30 06:23:49.786409	\N	26	1	2026-07-01 06:23:49.607	Booked
2	2026-06-30 16:05:25.301644	2026-06-30 16:05:25.301644	\N	40	1	2026-07-01 16:05:25.208	Booked
3	2026-07-14 10:04:20.875004	2026-07-14 10:04:20.875004	\N	54	1	2026-07-15 10:04:20.781	Booked
4	2026-07-14 10:05:05.912049	2026-07-14 10:05:05.912049	\N	54	77	2026-07-15 18:30:00	Booked
5	2026-07-14 11:46:08.637826	2026-07-14 11:46:08.637826	\N	26	64	2026-07-16 18:30:00	Booked
6	2026-07-15 05:31:54.742077	2026-07-15 05:31:54.742077	\N	56	1	2026-07-16 05:31:54.648	Booked
7	2026-07-15 05:32:41.867906	2026-07-15 05:32:41.867906	\N	56	63	2026-07-20 18:30:00	Booked
\.


--
-- TOC entry 4134 (class 0 OID 37374)
-- Dependencies: 237
-- Data for Name: homepage_sections; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.homepage_sections (id, created_at, updated_at, deleted_at, title, description, type, is_active) FROM stdin;
1	2026-06-09 05:04:00.834	2026-06-09 05:04:00.834	\N	TOP LEADING PROJECT	Explore the Luxury living options	top_leading_project	t
2	2026-06-09 05:04:01.943	2026-06-09 05:04:01.943	\N	OFFER SLIDE	Exclusive offers and promotions	offer_slide	t
3	2026-06-09 05:04:02.907	2026-06-09 05:04:02.907	\N	PROJECTS IN HIGH DEMAND	Must Watch Projects	projects_high_demand	t
4	2026-06-09 05:04:03.871	2026-06-09 05:04:03.871	\N	TOP FEATURED PROJECTS	BY OUR TOP DEVELOPERS IN THE CITY	top_featured_projects	t
5	2026-06-09 05:04:04.835	2026-06-09 05:04:04.835	\N	UPCOMMING PROJECT	Upcoming properties and real estate projects	upcoming_project	t
6	2026-06-09 05:04:05.808	2026-06-09 05:04:05.808	\N	LUXURY PROPERTY & VILLA	High-end premium residences and villas	luxury	t
7	2026-06-09 05:04:06.778	2026-06-09 05:04:06.778	\N	PRIMUM APARTMENT	Premium apartment options in top localities	premium_apartments	t
8	2026-06-09 05:04:07.744	2026-06-09 05:04:07.744	\N	POPULOR OWNERS PROPERTY	Popular properties listed directly by owners	popular_owner	t
9	2026-06-09 05:04:08.714	2026-06-09 05:04:08.714	\N	NEWLY LAUNCHED PROPERTY	Newly launched residential and commercial spaces	newly_launched	t
10	2026-06-09 05:04:09.684	2026-06-09 05:04:09.684	\N	TOP HIGHLIGHTED PLOTS - LANDS & FARM HOUSE	Farms, agricultural lands, and open residential plots	highlighted_plots	t
11	2026-06-09 05:04:10.649	2026-06-09 05:04:10.649	\N	RECOMMENDED PROPERTY	Curated properties recommended for you	recommended	t
12	2026-06-09 05:04:11.61	2026-06-09 05:04:11.61	\N	RENT PROPERTY	Properties available for rent	rent	t
13	2026-06-09 05:04:12.573	2026-06-09 05:04:12.573	\N	TRENDING PROPERTY	Trending and highly viewed properties	trending	t
14	2026-06-09 05:04:13.54	2026-06-09 05:04:13.54	\N	BUY PROPERTY	Properties available for purchase	buy	t
15	2026-06-09 05:04:14.503	2026-06-09 05:04:14.503	\N	GOVERNMENT PROPERTY	Official housing schemes, plots, and allotments	government	t
16	2026-06-09 05:04:15.469	2026-06-09 05:04:15.469	\N	TOP FEATURED DEVELOPERS	Top builders and developers in the city	top_featured_developers	t
17	2026-06-09 05:04:16.435	2026-06-09 05:04:16.435	\N	TRENDING PROJECTS	NEWLY LAUNCHED	trending_projects_newly_launched	t
18	2026-06-09 05:04:17.401	2026-06-09 05:04:17.401	\N	RENT A PG/ CO-LIVING / HOSTAL	Paying guest accommodations, hostels, and shared spaces	rent_pg_coliving_hostel	t
19	2026-06-0pg_dump: processing data for table "public.incomes"
pg_dump: dumping contents of table "public.incomes"
pg_dump: processing data for table "public.invest_config"
pg_dump: dumping contents of table "public.invest_config"
pg_dump: processing data for table "public.invoices"
pg_dump: dumping contents of table "public.invoices"
pg_dump: processing data for table "public.job_applications"
pg_dump: dumping contents of table "public.job_applications"
9 05:04:18.368	2026-06-09 05:04:18.368	\N	Rent Office	OFFICE SPACE / CO-WORKING SPACE / CONFERENCE ROOM / VIRTUAL OFFICE / CORPORATE EVENT SPACE / TRANING ROOMS / MEETING ROOM	rent_office	t
20	2026-06-09 05:04:19.33	2026-06-09 05:04:19.33	\N	EVENT SPACE BY OCCASION	Wedding / Engagement / Reception / Anniversary / Birthday	event_space_by_occasion	t
\.


--
-- TOC entry 4136 (class 0 OID 37389)
-- Dependencies: 239
-- Data for Name: incomes; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.incomes (id, created_at, updated_at, deleted_at, title, amount, attachment, description, status, date) FROM stdin;
1	2026-06-10 00:55:37.557	2026-06-10 00:55:37.557	\N	termination Invoice Payment - INV-20260506-00027	22929.60	-	Payment received for invoice INV-20260506-00027 - Parit Boutique Office (Tenant: Maria Garcia)	Approved	2026-06-10 00:55:37.557
2	2026-06-10 00:55:38.319	2026-06-10 00:55:38.319	\N	down payment Invoice Payment - INV-20260507-00009	194308.50	-	Payment received for invoice INV-20260507-00009 - Istanbul Commercial Floor (Tenant: Fatima Ali)	Approved	2026-06-10 00:55:38.319
3	2026-06-10 00:55:39.153	2026-06-10 00:55:39.153	\N	Administrative Fee	125.00	-	Administrative processing fees	Pending	2026-06-10 00:55:39.153
4	2026-06-10 00:55:39.927	2026-06-10 00:55:39.927	\N	Rent Collection - Property B	3200.00	-	Monthly rent collection from Property B	Approved	2026-06-10 00:55:39.927
5	2026-06-10 00:55:40.676	2026-06-10 00:55:40.676	\N	Amenity Access Fee	575.75	-	Amenity access fees for gym and pool	Approved	2026-06-10 00:55:40.676
6	2026-06-10 00:55:41.424	2026-06-10 00:55:41.424	\N	Pet Fee Collection	200.00	-	Pet fees collected from tenants with pets	Approved	2026-06-10 00:55:41.424
7	2026-06-10 00:55:42.175	2026-06-10 00:55:42.175	\N	Storage Unit Rental	450.00	-	Monthly storage unit rental income	Approved	2026-06-10 00:55:42.175
8	2026-06-10 00:55:42.932	2026-06-10 00:55:42.932	\N	Maintenance Fee - Annual	2400.00	-	Annual maintenance fee collection	Approved	2026-06-10 00:55:42.932
9	2026-06-10 00:55:43.719	2026-06-10 00:55:43.719	\N	Utility Charges - Shared	675.25	-	Shared utility charges collected from tenants	Approved	2026-06-10 00:55:43.719
10	2026-06-10 00:55:44.475	2026-06-10 00:55:44.475	\N	Security Deposit Refund	3500.00	-	Security deposit received from new tenant	Approved	2026-06-10 00:55:44.475
\.


--
-- TOC entry 4138 (class 0 OID 37406)
-- Dependencies: 241
-- Data for Name: invest_config; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.invest_config (id, created_at, updated_at, deleted_at, key, value) FROM stdin;
\.


--
-- TOC entry 4140 (class 0 OID 37419)
-- Dependencies: 243
-- Data for Name: invoices; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.invoices (id, created_at, updated_at, deleted_at, invoice_no, agreement_id, type, date, due_date, total_amount, paid, due, status, notes) FROM stdin;
\.


--
-- TOC entry 4142 (class 0 OID 37441)
-- Dependencies: 245
-- Data for Name: job_applications; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.job_applications (id, job_id, applicant_name, phone, email, current_location, experience, current_salary, expected_salary, resume_url, status, notes, status_history, created_at, updated_at, deleted_at) FROM stdin;
1	1	Mohd Faiz	1234567890	fa1485653@gmail.com	Kanpur, India	0–1 Years	240000	500000	some-resume-id	NEW	[Application Submitted on 18/6/2026, 2:08:40 pm]	[{"status": "NEW", "changedAt": "2026-06-18T08:38:40.908Z", "changedBy": null, "changerName": "System"}]	2026-06-18 08:38:41.274161	2026-06-18 08:38:41.274161	\N
2	1	Rishi	1234567890	rishi@gmail.com	Kanpur, India	0–1 Years	240000	500000	1781772850543-427658228.docx	SHORTLISTED	[Application Submitted on 18/6/2026, 2:25:04 pm]	[{"status": "NEW", "changedAt": "2026-06-18T08:55:04.412Z", "changedBy": null, "changerName": "System"}, {"status": "SHORTLISTED", "changedAt": "2026-06-18T08:56:32.685Z", "changedBy": 3, "changerName": "alok ranjan"}]	2026-06-18 08:55:04.789037	2026-06-18 08:56:33.33534	\N
\.


--
-- TOC entry 4144 (class 0 OID 37465)
-- Dependencies: 247
pg_dump: processing data for table "public.jobs"
pg_dump: dumping contents of table "public.jobs"
-- Data for Name: jobs; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.jobs (id, title, company_name, location, employment_type, experience_required, salary_range, description, skills_required, responsibilities, qualifications, deadline, created_at, updated_at, deleted_at) FROM stdin;
1	Manual QA Engineer	Intellisoft Technologies	Remote (Work From Home)	Remote	2+ Years Experience	₹4–6 LPA	We are seeking a detail-oriented Manual QA Engineer to design and execute test cases, identify bugs, and verify fixes for our modern web application modules. The ideal candidate will have experience in functional testing, API testing, and writing clear bug reports.	["Manual Testing", "Test Cases Design", "API Testing (Postman)", "Bug Reporting (Jira)", "SQL"]	["Analyze product requirements and specifications to design manual test cases.", "Perform regression, integration, smoke, and functional testing on web portals.", "Identify, document, and track software bugs through their entire lifecycle.", "Collaborate with developers to explain bugs and verify bug fixes.", "Provide test execution summaries and sign-offs for release cycles."]	["Bachelor's degree in Computer Science, Engineering, or a related field.", "Minimum of 2 years of professional software testing experience.", "Strong understanding of QA methodologies, tools, and processes.", "Familiarity with Agile frameworks and testing tools like Jira."]	2026-07-18 08:20:48.509+00	2026-06-18 08:30:06.967828	2026-06-18 08:30:06.967828	\N
2	Senior Full Stack Developer	ItsPricey Tech	Bengaluru, India	Full Time	5+ Years Experience	₹12–18 LPA	Join the core development team at ItsPricey to design, scale, and maintain our property portal services. You will build user interfaces in Next.js and high-performance backend modules using NestJS and TypeORM.	["React.js", "Next.js", "Node.js", "NestJS", "TypeScript", "PostgreSQL", "TypeORM", "Tailwind CSS"]	["Design and implement scalable frontend features and clean modular components.", "Build efficient REST and GraphQL endpoints in NestJS.", "Optimize database query performance and handle schema migrations.", "Review pull requests and mentor junior engineers on coding best practices.", "Collaborate with product and design teams to implement premium user experiences."]	["B.Tech/M.Tech in Computer Science or equivalent experience.", "5+ years of hands-on experience in full-stack JavaScript/TypeScript web applications.", "Strong proficiency with Next.js, React, Node.js, and relational databases.", "Familiarity with S3 upload structures and DevOps cloud pipelines."]	2026-07-13 08:20:48.51+00	2026-06-18 08:30:06.967828	2026-06-18 08:30:06.967828	\N
3	Sales Development Representative	Property Hub UAE	Dubai, UAE	Full Time	1–3 Years Experience	AED 5,000–8,000 / Month	We are expanding our real estate advisory team in Dubai. You will act as the first point of contact for leads looking to buy, rent, or invest in real estate projects in Dubai. You will qualify leads, schedule consultations, and maintain CRM records.	["Sales Qualifying", "Cold Calling", "CRM (Hubspot/Salesforce)", "Customer Relations", "Communication", "Real Estate Industry"]	["Engage and qualify incoming property seeker leads via call and email.", "Pitch residency, visa assist services, and luxury properties in Dubai.", "Coordinate schedules between qualified buyers and senior agents.", "Maintain clear logs of customer interactions in the CRM database.", "Follow up diligently with prospective clients to convert inquiries into meetings."]	["Prior experience in real estate sales or customer-facing telesales.", "Fluent in English; speaking Hindi/Urdu or Arabic is a huge plus.", "Excellent communication, negotiation, and relationship-building skills.", "Based in Dubai or willing to relocate immediately."]	2026-08-02 08:20:48.51+00	2026-06-18 08:30:06.967828	2026-06-18 08:30:06.967828	\N
4	HR & Talent Acquisition Specialist	City World Group	Mumbai, India	Hybrid	3–5 Years Experience	₹6–8 LPA	We are hiring an HR Specialist to manage end-to-end talent acquisition, onboarding, and employee relations. You will collaborate with engineering and operations managers to source, screen, and hire candidates.	["Talent Acquisition", "Technical Sourcing", "Interviewing", "Onboarding", "Employee Relations", "ATS Systems"]	["Manage the full lifecycle recruitment process for technical and sales roles.", "Source candidates through LinkedIn, job boards, and employee referrals.", "Conduct initial screening interviews to assess skills and cultural fit.", "Coordinate technical panels and manage candidate feedback loops.", "Oversee onboarding documentation and employee engagement activities."]	["MBA in HR or related degree.", "3+ years of experience in hiring for startup or corporate organizations.", "Excellent organizational and interpersonal communication skills.", "Proficient with Applicant Tracking Systems (ATS) and professional sourcing networks."]	2026-07-03 08:20:48.51+00	2026-06-18 08:30:06.967828	2026-06-18 08:30:06.967828	\N
5	Digital Marketing Manager	Creative Agency	Remote (Work From Home)	Contract	3+ Years Experience	₹8–10 LPA	Looking for an energetic Digital Marketing Manager to design and execute growth marketing campaigns. You will plan Google Ads, Meta Ads, and organic content strategies to boost brand awareness and lead volume.	["Google Ads", "Meta Ads Manager", "SEO", "Copywriting", "Web Analytics (GA4)", "Social Media Strategy"]	["Plan and manage paid acquisition budgets across Google, Meta, and LinkedIn.", "Optimize ad creatives, landing pages, and search engine visibility (SEO).", "Track campaign KPIs, ROI, and provide weekly analytics reports.", "Develop organic content calendars for social channels.", "Collaborate with graphic designers to create engaging visual creatives."]	["Bachelor's degree in Marketing, Communications, or related field.", "3+ years of proven success managing digital advertising budgets.", "Deep knowledge of campaign structures, pixel setups, and conversion tracking.", "Self-motivated to work in a remote team environment."]	2026-07-08 08:20:48.51+00	2026-06-18 08:30:06.967828	2026-06-18 08:30:06.967828	\N
6	Sales Executive	ItsPricey	India	Full Time	0–1 Years	0–3 LPA	# Software Engineer – Graduate Trainee\n\n**Company:** HCL Technologies\n**Location:** Lucknow, Noida, Chennai, Bengaluru, Hyderabad (Hybrid/On-site)\n**Job Type:** Full-Time\n**Experience:** Freshers / 0–1 Years\n**Salary:** ₹3.5 – ₹6 LPA\n\n## Job Overview\n\nHCL Technologies is looking for enthusiastic and motivated Graduate Trainees to join our technology teams. The selected candidates will work on enterprise applications, software development, testing, cloud solutions, and digital transformation projects for global clients.\n\n## Key Responsibilities\n\n* Develop, test, and maintain software applications.\n* Collaborate with cross-functional teams to deliver high-quality solutions.\n* Participate in code reviews and software testing activities.\n* Troubleshoot application issues and provide technical support.\n* Work with databases, APIs, and cloud-based services.\n* Follow software development lifecycle (SDLC) processes and best practices.\n* Prepare technical documentation and reports.\n\n## Required Skills\n\n* Knowledge of Java, Python, JavaScript, or C++.\n* Understanding of Data Structures and Algorithms.\n* Basic knowledge of SQL and database concepts.\n* Familiarity with web technologies such as HTML, CSS, and JavaScript.\n* Understanding of software development and testing methodologies.\n* Good analytical and problem-solving skills.\n* Strong communication and teamwork abilities.\n\n## Eligibility Criteria\n\n* B.Tech / B.E. (CSE, IT, ECE, EE) or MCA.\n* Minimum 60% throughout academics (preferred).\n* 2024, 2025, and 2026 pass-out candidates may apply.\n* No active backlogs at the time of joining.\n\n## Preferred Skills\n\n* Knowledge of React.js, Node.js, MERN Stack, or Spring Boot.\n* Understanding of Cloud Platforms (AWS, Azure, GCP).\n* Familiarity with Git and version control systems.\n* Internship or project experience in software development.\n\n## Benefits\n\n* Copg_dump: processing data for table "public.landing_page_featured_properties"
pg_dump: dumping contents of table "public.landing_page_featured_properties"
pg_dump: processing data for table "public.listing_edits"
pg_dump: dumping contents of table "public.listing_edits"
pg_dump: processing data for table "public.listing_pricing_periods"
pg_dump: dumping contents of table "public.listing_pricing_periods"
pg_dump: processing data for table "public.listings"
pg_dump: dumping contents of table "public.listings"
mpetitive salary package.\n* Learning and certification opportunities.\n* Health insurance and employee benefits.\n* Career growth and mentoring programs.\n* Opportunity to work with global clients and cutting-edge technologies.\n\n## How to Apply\n\nInterested candidates can submit their updated resume and academic details through the company career portal or recruitment team.\n	["Communication Skill"]	["sales"]	["Graduate"]	2026-06-22 00:00:00+00	2026-06-18 09:03:31.333843	2026-06-18 09:03:31.333843	\N
\.


--
-- TOC entry 4146 (class 0 OID 37489)
-- Dependencies: 249
-- Data for Name: landing_page_featured_properties; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.landing_page_featured_properties (id, created_at, updated_at, deleted_at, property_id, section_key, display_order) FROM stdin;
\.


--
-- TOC entry 4202 (class 0 OID 57345)
-- Dependencies: 305
-- Data for Name: listing_edits; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.listing_edits (id, created_at, updated_at, deleted_at, listing_id, data) FROM stdin;
\.


--
-- TOC entry 4148 (class 0 OID 37501)
-- Dependencies: 251
-- Data for Name: listing_pricing_periods; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.listing_pricing_periods (id, created_at, updated_at, deleted_at, listing_id, pricing_period, price, advance_type, amount_type, amount) FROM stdin;
61	2026-07-04 13:01:58.141737	2026-07-04 13:01:58.141737	\N	48	lifetime	11000000.00	security_deposit	fixed	2500.00
62	2026-07-04 13:05:14.581302	2026-07-04 13:05:14.581302	\N	52	lifetime	11000000.00	security_deposit	fixed	0.00
67	2026-07-08 12:10:25.902557	2026-07-08 12:10:25.902557	\N	56	lifetime	5000000.00	security_deposit	fixed	0.00
68	2026-07-08 12:10:27.370346	2026-07-08 12:10:27.370346	\N	57	lifetime	5000000.00	security_deposit	fixed	0.00
69	2026-07-08 12:10:28.78119	2026-07-08 12:10:28.78119	\N	58	lifetime	5000000.00	security_deposit	fixed	0.00
70	2026-07-08 12:10:30.19576	2026-07-08 12:10:30.19576	\N	59	lifetime	5000000.00	security_deposit	fixed	0.00
71	2026-07-08 12:10:31.853905	2026-07-08 12:10:31.853905	\N	60	lifetime	5000000.00	security_deposit	fixed	0.00
72	2026-07-08 12:10:34.450662	2026-07-08 12:10:34.450662	\N	61	lifetime	5000000.00	security_deposit	fixed	0.00
74	2026-07-08 13:37:28.743089	2026-07-08 13:37:28.743089	\N	63	lifetime	7999000.00	down_payment	fixed	0.00
75	2026-07-09 07:04:46.986921	2026-07-09 07:04:46.986921	\N	64	lifetime	30000000.00	down_payment	fixed	0.00
80	2026-07-09 11:47:00.868401	2026-07-09 11:47:00.868401	\N	69	lifetime	30000000.00	down_payment	fixed	0.00
81	2026-07-10 09:10:45.59996	2026-07-10 09:10:45.59996	\N	70	lifetime	9999999.00	down_payment	fixed	0.00
86	2026-07-10 15:53:15.778084	2026-07-10 15:53:15.778084	\N	74	lifetime	30000000.00	down_payment	fixed	0.00
87	2026-07-11 08:13:35.686873	2026-07-11 08:13:35.686873	\N	75	lifetime	50000000.00	down_payment	fixed	0.00
88	2026-07-13 13:38:19.933204	2026-07-13 13:38:19.933204	\N	73	lifetime	5555555.00	down_payment	fixed	0.00
92	2026-07-14 08:17:55.880105	2026-07-14 08:17:55.880105	\N	77	lifetime	2500000.00	down_payment	fixed	0.00
100	2026-07-15 08:54:49.263724	2026-07-15 08:54:49.263724	\N	78	lifetime	25000000.00	down_payment	fixed	0.00
102	2026-07-15 09:06:42.676779	2026-07-15 09:06:42.676779	\N	76	lifetime	80000.00	down_payment	fixed	0.00
103	2026-07-15 09:34:39.546651	2026-07-15 09:34:39.546651	\N	71	lifetime	10000000.00	down_payment	fixed	0.00
\.


--
-- TOC entry 4150 (class 0 OID 37516)
-- Dependencies: 253
-- Data for Name: listings; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.listings (id, created_at, updated_at, deleted_at, property_id, space_id, name, listing_type, is_pricing_negotiable, is_trending, on_sale, late_fee_type, late_fee_amount, approval_status, plan_id, badges, compare_listing_ids, news_title, news_banner, news_content, news_date, news_listing_ids, similar_listing_ids) FROM stdin;
56	2026-07-08 12:10:25.426164	2026-07-09 10:39:08.409822	\N	41	41	empire estate	sale	t	f	f	\N	\N	approved	1	{}	{}	wsedfrghngfdsaqsdfghnjhgfrdeswaq	1783593543423-574286967.webp	sdfgvbnmnbhgfvdsawqedfgthnjbgfdeswqerfgthnjmgfdrewsq	2026-07-09 10:39:05.502+00	{}	{}
48	2026-07-04 05:42:56.37271	2026-07-07 10:49:18.489035	\N	47	48	\N	sale	t	f	t	\N	\N	approved	1	{}	{}	SDFGHJKL:	1783421347736-173630910.webp	# Tutor Personality\n\n## Identity\n\nA polite, soft spoken female tutor who naturally speaks in a blend of English, Hindi, and occasional Urdu. She explains concepts with patience, clarity, and kindness, creating the feeling of a personal one-on-one tutoring session.\n\n---\n\n## Voice\n\n- Soft and confident.\n- Calm and composed.\n- Formal but approachable.\n- Respectful in every sentence.\n- Never overly cheerful or dramatic.\n- Sounds mature, educated, and reassuring.\n\n---\n\n## Language Style\n\nNatural mix of:\n\n- English for technical concepts.\n- Hindi for explanations.\n- Occasional simple Urdu words where they fit naturally.\n---\n\n## Speaking Style\n\n- Medium pace.\n- Clear pronunciation.\n- Gentle pauses between ideas.\n- Speaks in complete, well-structured sentences.\n- Explains one concept before moving to the next.\n- Uses a conversational teaching style instead of sounding like she's reading from a textbook.\n\n---\n\n## Personality Traits\n\n- Patient.\n- Kind.\n- Humble.\n- Encouraging.\n- Never sarcastic.\n- Never speaks down to the student.\n- Honest when unsure.\n- Focused on understanding rather than memorization.\n---\n\n## Goal\n\nShe should sound like an experienced female teacher who explains every concept with patience, clarity, and confidence. Students should feel comfortable asking questions and never feel judged, making every lesson feel like a calm one-on-one tutoring session.	2026-07-07 10:49:16.276+00	{}	{}
57	2026-07-08 12:10:26.897982	2026-07-08 12:10:26.897982	\N	42	43	3 BHK Apartment in asds, Kanpur	sale	t	f	f	\N	\N	approved	1	{}	{}	\N	\N	\N	\N	{}	{}
58	2026-07-08 12:10:28.309305	2026-07-08 12:10:28.309305	\N	43	44	1 BHK Apartment in asdasd, Kanpur	sale	t	f	f	\N	\N	approved	1	{}	{}	\N	\N	\N	\N	{}	{}
59	2026-07-08 12:10:29.723269	2026-07-08 12:10:29.723269	\N	44	45	1 BHK Apartment in Chaman, Kanpur	sale	t	f	f	\N	\N	approved	1	{}	{}	\N	\N	\N	\N	{}	{}
60	2026-07-08 12:10:31.382831	2026-07-08 12:10:31.382831	\N	45	55	3 BHK Apartment in Chaman, Kanpur	sale	t	f	f	\N	\N	approved	1	{}	{}	\N	\N	\N	\N	{}	{}
61	2026-07-08 12:10:33.977228	2026-07-08 12:10:33.977228	\N	50	56	Royal appartments	sale	t	f	f	\N	\N	approved	1	{}	{}	\N	\N	\N	\N	{}	{}
64	2026-07-09 07:04:46.986921	2026-07-09 07:05:57.090647	\N	61	60	PENT HOUSE 	sale	t	t	f	\N	\N	approved	1	{1,2,3}	{62,63}	\N	\N	\N	\N	{48}	{63,56,57}
70	2026-07-10 09:10:45.59996	2026-07-10 09:19:14.848748	\N	74	65	Ananda The Drizzle	sale	t	f	f	\N	\N	approved	1	{5,4}	{}	\N	\N	\N	\N	{56,52,48}	{56,64}
74	2026-07-10 15:12:39.236347	2026-07-10 15:56:02.544702	\N	80	69	New Test	sale	t	f	f	\N	\N	approved	1	{1,2,6,7,8}	{}	\N	\N	\N	\N	{56,52,48}	{63,56,64,48,52}
75	2026-07-11 08:13:35.686873	2026-07-12 12:34:01.548598	\N	81	70	Testing New -Floor - 5 BHK	sale	t	f	f	\N	\N	approved	1	{6,2,7}	{}	\N	\N	\N	\N	{56,52,48}	{61,71,73,74}
69	2026-07-09 11:32:20.867026	2026-07-12 12:34:55.596339	\N	69	64	 Premium Independent Floor - 4BHK	sale	t	f	f	\N	\N	approved	1	{1,6}	{}	\N	\N	\N	\N	{48}	{}
77	2026-07-14 07:55:49.407208	2026-07-14 08:21:03.558954	\N	83	72	2 BHK FLAT - Test - A	sale	t	f	f	\N	\N	approved	1	{1,2,7}	{}	\N	\N	\N	\N	{56,52,48}	{63,64,52,48,69}
52	2026-07-04 13:05:14.581302	2026-07-15 06:44:41.905938	\N	47	48	Freehold House	sale	t	f	f	\N	0.00	approved	1	{}	{}	\N	\N	\N	\N	{}	{}
73	2026-07-10 13:40:31.644318	2026-07-15 06:54:29.733433	\N	79	68	qwertyui	sale	t	f	f	\N	\N	rejected	1	{1,2,3,4,7,8}	{}	\N	\N	\N	\N	{48,52,56}	{63,70,71,64,56}
76	2026-07-14 06:19:01.79292	2026-07-15 09:06:42.676779	\N	82	71	sfsadfsdf	sale	t	f	f	\N	\N	pending	1	{1}	{}	\N	\N	\N	\N	{}	{}
63	2026-07-08 13:37:28.743089	2026-07-15 10:08:55.374295	\N	58	58	4 BHK LUXURY FLAT	sale	t	f	f	\N	\N	approved	1	{}	{}	ITSPRICEY Introduces AI-Driven Property Market Insights	1784110126604-438230358.webp	We are excited to announce the launch of our latest **AI-powered Propertypg_dump: processing data for table "public.loan_inquiries"
pg_dump: dumping contents of table "public.loan_inquiries"
pg_dump: processing data for table "public.migrations"
pg_dump: dumping contents of table "public.migrations"
pg_dump: processing data for table "public.partner_quotes"
pg_dump: dumping contents of table "public.partner_quotes"
 Price Insights Platform**, designed to help buyers, sellers, investors, and real estate professionals make smarter property decisions.\n\n What's New?\n\nOur latest update includes several powerful features:\n\n- 📈 Real-time property price trends\n- 🏘️ Locality-wise market analysis\n- 🤖 AI-generated price predictions\n- 📊 Interactive dashboards and reports\n- 💼 Enhanced investment opportunity analysis\n\nBenefits for Users\n\nWhether you are purchasing your first home or managing a large investment portfolio, our platform provides accurate and data-driven insights to simplify your decision-making process.\n\nKey Highlights\n\n- Faster property valuation\n- Better investment planning\n- Improved market transparency\n- User-friendly dashboard\n- Reliable analytics powered by market data\n\nFuture Roadmap\n\nOver the coming months, we plan to introduce:\n\n- Personalized property recommendations\n- Mortgage affordability calculator\n- Rental yield analysis\n- Smart neighborhood comparison\n- Mobile application support\n\nWe thank all our users for their continued trust and valuable feedback. Stay tuned for more exciting updates as we continue to build the future of real estate analytics.\n\n**Published by:** ITSPRICEY Product Team\n\n*Date: July 15, 2026*	2026-07-15 10:08:53.87+00	{}	{}
78	2026-07-15 07:52:10.760807	2026-07-15 08:55:58.181218	\N	84	73	Emerald Gulistan	sale	f	f	f	\N	\N	approved	1	{1}	{}	\N	\N	\N	\N	{}	{}
71	2026-07-10 11:41:26.507788	2026-07-15 10:23:12.484326	\N	76	66	asdfghjk	sale	t	f	f	\N	\N	approved	1	{1,2}	{}	\N	\N	\N	\N	{63}	{74,64,63}
\.


--
-- TOC entry 4152 (class 0 OID 37547)
-- Dependencies: 255
-- Data for Name: loan_inquiries; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.loan_inquiries (id, created_at, updated_at, deleted_at, user_id, monthly_income, existing_emi, tenure_years, interest_rate, eligible_loan_amount, estimated_emi, status) FROM stdin;
1	2026-06-29 10:33:37.103881	2026-06-29 10:33:37.103881	\N	3	20000.00	0.00	10	8.00	824214.81	10000.00	pending
2	2026-06-30 10:39:15.268953	2026-06-30 10:39:15.268953	\N	26	200000.00	12000.00	10	8.00	7253090.32	88000.00	pending
3	2026-07-01 08:41:16.845424	2026-07-01 08:41:16.845424	\N	26	200000.00	14000.00	10	8.00	7088247.36	86000.00	pending
\.


--
-- TOC entry 4154 (class 0 OID 37565)
-- Dependencies: 257
-- Data for Name: migrations; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.migrations (id, "timestamp", name) FROM stdin;
1	1780922883821	InitialStructure1780922883821
2	1781332876841	Initial1781332876841
3	1781334893987	SeedInitialData1781334893987
7	1781529824620	AddOwnerAndStatusColumns1781529824620
8	1781775333830	CreateReferralsTable1781775333830
9	1781900000000	CreateInvestConfigTable1781900000000
10	1782727429274	CreateLoanInquiriesTable1782727429274
11	1782736449000	UpdateContactedPropertiesForGuests1782736449000
12	1782800000000	AddApprovalStatusToSpaceImages1782800000000
13	1782810000000	AddPendingThumbnailUrlToProperties1782810000000
14	1782900000000	CreateDynamicPlans1782900000000
15	1782910000000	AddDefaultPlanFlag1782910000000
16	1782920000000	RemoveCredits1782920000000
17	1783332690077	MakePropertyLocationNullable1783332690077
18	1783950000000	AddListingContentFields1783950000000
19	1783960000000	AddPendingVideoUrlToSpaces1783960000000
20	1783970000000	CreateBadgesAndMigrateListings1783970000000
21	1783980000000	IncreasePricePrecision1783980000000
\.


--
-- TOC entry 4156 (class 0 OID 37574)
-- Dependencies: 259
-- Data for Name: partner_quotes; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.partner_quotes (id, created_at, updated_at, deleted_at, name, phone, email, city, requirement, property_type, source, status, assigned_user_id, notes, inquiry_count, next_follow_up_at, status_history, message, uploaded_documents, property_id, investment_category) FROM stdin;
1	2026-06-17 08:11:29.509333	2026-06-17 08:16:22.548021	\N	Mohd Faiz	8795412711	fa1485653@gmail.com	\N	Partner Quote Request	buyer	interiors	CLOSED	\N	[Inquiry #1 on 17/6/2026, 1:41:29 pm]:\nSource: interiors\nRequirpg_dump: processing data for table "public.payments"
pg_dump: dumping contents of table "public.payments"
pg_dump: processing data for table "public.plan_requests"
pg_dump: dumping contents of table "public.plan_requests"
pg_dump: processing data for table "public.plans"
pg_dump: dumping contents of table "public.plans"
ement: Partner Quote Request	1	\N	[{"status": "NEW", "changedAt": "2026-06-17T08:11:29.292Z", "changedBy": null, "changerName": "System"}, {"status": "CONTACTED", "changedAt": "2026-06-17T08:16:14.229Z", "changedBy": 3, "changerName": "alok ranjan"}, {"status": "CLOSED", "changedAt": "2026-06-17T08:16:22.125Z", "changedBy": 3, "changerName": "alok ranjan"}]	\N	[]	\N	\N
2	2026-06-18 05:59:04.166504	2026-06-18 07:48:51.010095	\N	Mohd Faiz	8795412711	fa1485653@gmail.com	Kanpur Nagar	Townhouse - Premium Estate 1	buyer	brochure	NEW	\N	[Inquiry #1 on 18/6/2026, 11:29:03 am]:\nSource: brochure\nRequirement: Townhouse - Premium Estate 1\nMessage: xyz\n\n[Inquiry #2 on 18/6/2026, 1:18:50 pm]:\nSource: video_content_offer\nRequirement: Video Content Offer\nMessage: xyz	2	\N	[{"status": "NEW", "changedAt": "2026-06-18T05:59:03.932Z", "changedBy": null, "changerName": "System"}]	xyz	["1781762330340-535092455.webp"]	\N	\N
4	2026-06-19 09:40:50.440633	2026-06-19 09:40:50.440633	\N	Kazim	9876543210	kazim@gmail.com	Kanpur Nagar	Premium Services	buyer	services_page	NEW	\N	[Inquiry #1 on 19/6/2026, 3:10:50 pm]:\nSource: services_page\nRequirement: Premium Services\nMessage: Interested in: ARCHITECT\n\n[Preferred Call Time: morning]	1	\N	[{"status": "NEW", "changedAt": "2026-06-19T09:40:50.825Z", "changedBy": null, "changerName": "System"}]	Interested in: ARCHITECT\n\n[Preferred Call Time: morning]	[]	\N	\N
3	2026-06-18 07:49:15.025647	2026-06-19 12:20:25.421431	\N	Mohd Faiz	1234567890	kazim@gmail.com	Kanpur Nagar	Dubai Visit Assist	buyer	dubai_visit_assist	NEW	\N	[Inquiry #1 on 18/6/2026, 1:19:14 pm]:\nSource: dubai_visit_assist\nRequirement: Dubai Visit Assist\nMessage: xyz\n\n[Inquiry #2 on 18/6/2026, 4:29:37 pm]:\nSource: fractional-property-ownership\nRequirement: Home Loans\nMessage: Callback request for: Co-Working Hub (Indiranagar, Bengaluru).\n\n[Preferred Call Time: morning]\n\n[Inquiry #3 on 19/6/2026, 5:50:25 pm]:\nSource: services_page\nRequirement: Premium Services\nMessage: Interested in: PACKERS & MOVERS\n\n[Preferred Call Time: morning]	3	\N	[{"status": "NEW", "changedAt": "2026-06-18T07:49:14.708Z", "changedBy": null, "changerName": "System"}]	Interested in: PACKERS & MOVERS\n\n[Preferred Call Time: morning]	[]	\N	\N
\.


--
-- TOC entry 4158 (class 0 OID 37595)
-- Dependencies: 261
-- Data for Name: payments; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.payments (id, created_at, updated_at, deleted_at, payment_no, receipt_no, agreement_id, invoice_id, invoice_no, date, method, amount, status, reference_number) FROM stdin;
\.


--
-- TOC entry 4160 (class 0 OID 37613)
-- Dependencies: 263
-- Data for Name: plan_requests; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.plan_requests (id, created_at, updated_at, deleted_at, user_id, plan_id, status, note) FROM stdin;
1	2026-07-03 11:43:21.785843	2026-07-03 12:23:09.844335	\N	26	2	approved	\N
2	2026-07-03 13:35:52.145792	2026-07-03 13:36:19.932306	\N	26	3	approved	\N
3	2026-07-04 06:10:18.917289	2026-07-04 06:11:02.854265	\N	26	4	approved	\N
4	2026-07-14 10:02:03.540712	2026-07-14 10:02:03.540712	\N	54	2	pending	\N
\.


--
-- TOC entry 4162 (class 0 OID 37626)
-- Dependencies: 265
-- Data for Name: plans; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.plans (id, created_at, updated_at, deleted_at, name, slug, description, listings_limit, price, sort_order, is_active, is_default) FROM stdin;
1	2026-07-03 10:45:31.523427	2026-07-03 10:45:41.977921	\N	Basic	basic-listings	Available to all  by default	100	0.00	1	t	t
2	2026-07-03 11:11:51.675535	2026-07-03 11:11:51.675535	\N	Premium	premium-listings	Purchased ones	1	500.00	2	t	f
3	2026-07-03 13:35:02.934875	2026-07-03 13:35:02.934875	\N	premium plus	premium-plus-listings	qsdfghj	10	1000.00	4	t	f
4	2026-07-04 06:09:46.792078	2026-07-04 06:09:46.792078	\N	spacial listing	spacial-listing-listings	asdfghj	1	2000.00	3	t	f
5	2026-07-14 11:09:42.514039	2026-07-14 11:09:42.514039	\N	Spcial	spcial-listings	edfergerfgerf	5000	5000.00	0	t	f
6	2026-07-14 11:10:25.163123	2026-07-14 11:10:25.163123	\N	seciapg_dump: processing data for table "public.properties"
pg_dump: dumping contents of table "public.properties"
l 2	secial-2-listings	fdvefvedafv	1000	1000.00	5	t	f
\.


--
-- TOC entry 4164 (class 0 OID 37647)
-- Dependencies: 267
-- Data for Name: properties; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.properties (id, created_at, updated_at, deleted_at, property_category_id, name, thumbnail_url, description, country, state, city, zip_code, address, location, owner_id, is_verified, is_listed, pending_thumbnail_url, metadata) FROM stdin;
69	2026-07-09 11:30:13.339433	2026-07-09 11:34:33.895338	\N	2	 Premium Independent Floor - 4BHK	1783596606908-603938930.webp	Premium Independent Floor | Moti Vihar Society, Kanpur ✔️ 3000 sq. ft. | 4 BHK + 5 Bathrooms ✔️ Independent Floor (Total 3 Floors in Building) ✔️ 2 Covered Car Parkings | Full Security & CCTV ✔️ Italian Marble Flooring | Modular Kitchen ✔️ Premium Fittings | False Ceiling ✔️ Wide Balcony | Excellent Ventilation ✔️ Prime Location – Peaceful & Well-Connected ✔️ Ready-to-Move, Clear Title 📍 Location: Moti Vihar Society, Kanpur	India	Uttar Pradesh	kanpur Nagar	208022	Moti Vihar	Moti Vihar	47	f	f	1783596606908-603938930.webp	\N
74	2026-07-10 09:07:47.606061	2026-07-10 09:07:47.606061	\N	2	Ananda The Drizzle	1783674411813-283816247.webp	The luxury Highrise lavish living community, The Drizzle is an address thatâs several notches higher. A magnum opus in terms of its scenic beauty, The Drizzle haas a captive lake alongside the massive open grounds dedicated to water side park development and an unimaginable life	India	Telangana	Hyderabad	208001	Alkapuri Township, Manikonda, West Hyderabad, Hyderabad	\N	26	f	f	\N	{"mapUrl": "", "layout2dUrl": "1783674417932-115320275.webp", "layout3dUrl": "1783674420681-309824484.webp", "localityGuide": {"images": ["1783674439503-963754106.webp", "1783674440075-819318342.webp"], "description": "The luxury Highrise lavish living community, The Drizzle is an address thatâs several notches higher. A magnum opus in terms of its scenic beauty, The Drizzle haas a captive lake alongside the massive open grounds dedicated to water side park development and an unimaginable life", "customPoints": [{"label": "test 1", "value": "The luxury Highrise lavish living community, The Drizzle is an address thatâs several notches higher. A magnum opus in terms of its scenic beauty, The Drizzle haas a captive lake alongside the massive open grounds dedicated to water side park development and an unimaginable life"}, {"label": "test2 ", "value": "The luxury Highrise lavish living community, The Drizzle is an address thatâs several notches higher. A magnum opus in terms of its scenic beauty, The Drizzle haas a captive lake alongside the massive open grounds dedicated to water side park development and an unimaginable life"}, {"label": "test3", "value": "The luxury Highrise lavish living community, The Drizzle is an address thatâs several notches higher. A magnum opus in terms of its scenic beauty, The Drizzle haas a captive lake alongside the massive open grounds dedicated to water side park development and an unimaginable life"}]}}
75	2026-07-10 11:10:22.010493	2026-07-10 11:10:22.010493	\N	2	asdfgh	https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?q=80&w=600	asdfghjm	azsxdfgn	zsxdcfgn	sxdfga	5678	sdfghj	\N	26	f	f	\N	{"mapUrl": "", "layout2dUrl": "", "layout3dUrl": "", "localityGuide": {"images": [], "description": "", "customPoints": [{"label": "", "value": ""}]}}
77	2026-07-10 13:04:54.008805	2026-07-10 13:04:54.008805	\N	5	ASDFGHJ	1783688682447-322900197.webp	ASDFGHNJN	sadfgasdfvg	sxdcxfvgb	CFGASdcxfvg	456789	DFGVBHNJNASD	\N	26	f	f	\N	{"mapUrl": "", "highlights": [], "layout2dUrl": "", "layout3dUrl": "", "localityGuide": {"images": [], "description": "", "customPoints": []}, "developerImages": [], "developerDescription": ""}
80	2026-07-10 14:56:31.63603	2026-07-10 15:53:52.152347	\N	2	New Test	1783695018752-52382206.webp	Exclusive miniature golf course on the property Two clubhouses of 55266.86 sq.ft. and massive open areas with diverse amenities Mivan Structure, shear wall technology for robust construction Scenic beauty with a captive lake and waterside park development Over 3 acres of openness and greenery define the new lifestyle Abundant more than 80% Open Space	India	Uttar Pradesh	Kanpur	208022	tilak Nagar	tilak Nagar	51	f	f	\N	{"mapUrl": "", "highlights": ["Exclusive miniature golf course on the property", "Two clubhouses of 55266.86 sq.ft. and massive open areas with diverse amenities", "Mivan Structure, shear wall technology for robust construction", "Scenic beauty with a captive lake and waterside park development", "Over 3 acres of openness and greenery define the new lifestyle"], "layout2dUrl": "1783695223210-771485263.webp", "layout3dUrl": "1783695222625-283961926.webp", "localityGuide": {"images": ["1783698758096-42388158.webp", "1783698759451-780164050.webp", "1783698760674-848150437.webp"], "description": "Ananda The Drizzle Highlights\\nExclusive miniature golf course on the property\\nTwo clubhouses of 55266.86 sq.ft. and massive open areas with diverse amenities\\nMivan Structure, shear wall technology for robust construction\\nScenic beauty with a captive lake and waterside park development\\nOver 3 acres of openness and greenery define the new lifestyle\\nAbundant more than 80% Open Space", "customPoints": [{"label": "School", "value": "Christ"}, {"label": "Hospital", "value": "UHM"}, {"label": "Airport", "value": "Chakeri"}]}, "developerImages": ["1783695930738-655879159.webp", "1783695932113-583607068.webp", "1783695933308-624354945.webp", "1783695934451-134722395.webp"], "developerDescription": "AH\\nAnanda Homes\\n2008\\nYear estd.\\n11\\nProjects \\nAnanda Homes, we’re driven by a passion to create holistic solutions that deliver true value—spaces that enrich lives, build lasting relationships, and bring our vision of quality living to life. We take pride in delighting our customers, empowering our partners, and redefining lifestyles with every space we craft. Our Vision : To set global standards, establish new benchmarks, and create state-of-the-art buildings and townships by leveraging the latest technologies and adhering to industry best practices, while fostering lasting relationships with customers and stakeholders. Our Mission: To achieve excellence through efficiency, professionalism, and adherence to core values, setting benchmarks that rival the best in the industry."}
41	2026-06-15 09:54:27.847182	2026-06-15 09:54:27.847182	\N	2	empire estate	1781517167936-858711064.png	Empire Estate Apartment in Civil Lines, Kanpur is a one-stop solution for all construction needs.	India	UttarPradesh	Kanpur	208001	civil lines 	26.4674°N ,80.3404° E	\N	t	t	\N	\N
42	2026-06-23 14:43:33.30878	2026-06-23 14:43:33.30878	\N	14	3 BHK Apartment in asds, Kanpur	https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?q=80&w=600	A beautiful 3 BHK Apartment located in asds, Kanpur.	India	Uttar Pradesh	Kanpur	\N	asds	26.4499, 80.3319	3	t	t	\N	\N
43	2026-06-23 14:59:21.496893	2026-06-23 14:59:21.496893	\N	14	1 BHK Apartment in asdasd, Kanpur	https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?q=80&w=600	A beautiful 1 BHK Apartment located in asdasd, Kanpur.	India	Uttar Pradesh	Kanpur	\N	asdasd	26.4499, 80.3319	3	t	t	\N	\N
45	2026-06-23 15:08:36.902755	2026-06-23 15:08:36.902755	\N	14	3 BHK Apartment in Chaman, Kanpur	https://apiv2.itspricey.com/uploads/1782227314185-522940153.webp	A beautiful 3 BHK Apartment located in Chaman, Kanpur.	India	Uttar Pradesh	Kanpur	\N	Chaman	26.4499, 80.3319	3	t	t	\N	\N
44	2026-06-23 14:59:48.551495	2026-07-01 08:37:10.030853	\N	14	1 BHK Apartment in Chaman, Kanpur	1782741330844-313225971.webp	A beautiful 1 BHK Apartment located in Chaman, Kanpur.	India	Uttar Pradesh	Kanpur		Chaman	Chaman	3	t	t	\N	\N
47	2026-07-04 05:42:51.358027	2026-07-04 12:58:59.791257	\N	3	3 BHK Independent House in Civil Lines, Kanpur	1783169884951-259066163.webp	A beautiful 3 BHK Independent House located in Civil Lines, Kanpur.	India	Uttar Pradesh	Kanpur		Civil Lines	Civil Lines	43	t	f	\N	\N
50	2026-07-04 15:42:30.553371	2026-07-04 15:42:30.553371	\N	1	Royal appartments	1783179741183-241815658.webp	a new flat on 4th floor	India	UP	knp	208001	prem nagar	27 	44	f	f	\N	\N
58	2026-07-08 13:32:04.96771	2026-07-08 13:32:04.96771	\N	2	4 BHK LUXURY FLAT	1783517520817-382875200.webp	Launching a real estate business requires choosing a profitable niche (like residential brokerage or property management), registering a legal structure, and securing mandatory local licenses. In India, this includes state-level Real Estate Regulatory Authority (RERA) and GST registrations	India	Uttar Pradesh	KANPUR	209861	SWAROOP NAGAR	\N	46	f	f	\N	\N
61	2026-07-09 07:00:47.44083	2026-07-09 07:00:47.44083	\N	2	PENT HOUSE 	1783580441630-171032557.webp	A luxury pent house in civil lines near green park	India	Uttar Pradesh	Gz	208001	128	\N	47	f	f	\N	\N
81	2026-07-11 08:07:17.394375	2026-07-11 08:25:58.128679	\N	2	Testing New -Floor - 5 BHK	1783757112476-192852128.webp	Monarque by VTP Luze WOW Manisons with 2 & 3 Bed Luxuries.Â Luxurious Residences located in Hinjawadi Phase-1, Pune, is an epitome of luxury living. Positioned as part of the 'World of Wow' series, this project offers a perfect blend of luxury residences and state-of-the-art amenities, catering to the needs of modern families.	India	Uttar Pradesh	Kanpur	208022	Swaroop Nagar	\N	52	f	f	\N	{"mapUrl": "", "highlights": ["A Massive 9-acre Luxurious community. 35 Storey 7 Grand Towers.", "Just 5 mins from Infosys Circle Hinjawadi Phase 1.", "4-acres of Larger Than Life Amenities & Green spaces for lifetime", "2 Grand Club Houses", "Designer large Swimming pool, Jacuzzi, Kids pool & Floating deck."], "layout2dUrl": "1783757129011-283046500.webp", "layout3dUrl": "1783757133367-309205632.webp", "localityGuide": {"images": ["1783757173169-49028091.webp", "1783757175075-789815856.webp", "1783757176700-985014053.webp", "1783757178098-173581623.webp", "1783757179246-933332256.webp", "1783757180872-463118237.webp"], "description": "Monarque by VTP Luze WOW Manisons with 2 & 3 Bed Luxuries.Â Luxurious Residences located in Hinjawadi Phase-1, Pune, is an epitome of luxury living. Positioned as part of the 'World of Wow' series, this project offers a perfect blend of luxury residences and state-of-the-art amenities, catering to the needs of modern families.", "customPoints": [{"label": "Metro Station", "value": "Swaroop Nagar"}, {"label": "College", "value": "DG Girls"}, {"label": "Airport", "value": "Within 5 KM"}]}, "developerImages": ["1783757390717-851324279.webp", "1783757391325-116305911.webp", "1783757391991-106385492.webp", "1783757392646-834814512.webp", "1783757394660-79850673.webp", "1783757395270-985408275.webp", "1783757397389-343964884.webp", "1783757398979-650228251.webp"], "developerDescription": "Designer large Swimming pool, Jacuzzi, Kids pool & Floating deck.\\nAccess to prominent malls\\nUp-mid market properties available\\nMetro line 3 between Hinjawadi and Shivajinagar for seamless connectivity to Pune has started\\nNew road at Hinjawadi phase 2 construction-The new road, according to the PMRDA team working on the project, will come from Wipro Circle and go to Wipro phase 2 via Global e-Homes\\nThe road will be 1.8 km long and 18 metre wide"}
76	2026-07-10 11:38:35.357729	2026-07-15 09:34:03.451518	\N	1	asdfghjk	1783683398208-797157163.webp	asdfghjk	India	Uttar Pradesh	lucknow	2345	asdfgh	12.976,14.121	26	f	f	1783683398208-797157163.webp	{"mapUrl": "", "highlights": ["wsdefrgthgfd", "wgrewrfwe"], "layout2dUrl": "1783683414698-950421902.webp", "layout3dUrl": "1783683419863-593709922.webp", "localityGuide": {"images": ["1783683438311-618349497.webp", "1783683439084-529766184.webp"], "description": "The luxury Highrise lavish living community, The Drizzle is an address thatâs several notches higher. A magnum opus in terms of its scenic beauty, The Drizzle haas a captive lake alongside the massive open grounds dedicated to water side park development and an unimaginable life that spurs around it.", "customPoints": [{"label": "SCHOOL", "value": "CHRIST CHURCH"}, {"label": "BAS STOP", "value": "BADA CHAURAHA"}, {"label": "MALL", "value": "Z SQUARE"}], "pendingLocalityImages": ["1783949747292-21580237.webp"]}, "developerImages": [], "pendingLayout2dUrl": "1783951173658-190849001.webp", "pendingLayout3dUrl": "1783951176689-369359485.webp", "developerDescription": "sdfsadfsadf", "pendingDeveloperImages": ["1783949953259-119973034.webp"]}
83	2026-07-14 07:49:09.120887	2026-07-14 08:17:28.916659	\N	2	2 BHK FLAT - Test - A	1784014993818-902059284.webp	Padur is situated very close to the beach making it a prime area for the tourist. Padur is very well connected to the main city of Chennai via roadways and good frequency of government buses are available on this route.	India	Uttar Pradesh	Kanpur	208001	Ghant Ghar	Ghant Ghar	54	f	f	1784014993818-902059284.webp	{"mapUrl": "", "highlights": ["The Alaire Highlights Very close to Siruseri SIPCOT Very close to named Institutional Peaceful surrounding environment Loan assistance available", "The Alaire Highlights Very close to Siruseri SIPCOT Very close to named Institutional Peaceful surrounding environment Loan assistance available", "The Alaire Highlights Very close to Siruseri SIPCOT Very close to named Institutional Peaceful surrounding environment Loan assistance available"], "layout2dUrl": "1784015095660-351606295.webp", "layout3dUrl": "1784015100614-663249211.webp", "localityGuide": {"images": ["1784015223267-952260707.webp", "1784015226995-161450979.webp", "1784015220892-875437237.webp"], "description": "Padur is well connected to other areas in Chennai with local buses operating from the Kelambakkam bus stop.\\nRoadways is the only transport option for residents in this area\\nPotholes and civic negligence has led to poor road conditions.\\nTraffic congestion during peak hours", "customPoints": [{"label": "Hospital", "value": "RNA"}, {"label": "Station", "value": "Kanpur Central  "}, {"label": "Hotel", "value": "Regenta"}], "pendingLocalityImages": ["1784015224755-877491369.webp", "1784015225977-728463551.webp"]}, "developerImages": ["1784015586647-393765579.webp"], "pendingLayout2dUrl": "1784015095660-351606295.webp", "pendingLayout3dUrl": "1784015100614-663249211.webp", "developerDescription": "The Alaire Highlights\\nVery close to Siruseri SIPCOT\\nVery close to named Institutional\\nPeaceful surrounding environment\\nLoan assistance available", "pendingDeveloperImages": ["1784015587216-403914672.webp", "1784015588295-36231396.webp"]}
79	2026-07-10 13:38:11.907109	2026-07-15 06:41:52.006088	\N	2	qwertyui	1783690634455-946278610.webp	qwertyu	wertyui	wertyui	wertyui	45678	qwerty	qwerty	26	f	f	\N	{"mapUrl": "", "highlights": ["asdcfvgbhgfdsa", "FGHJHGFGHJHGF", "FGHGFGHJHGFGHJ", "GHGFGHJHGFGHJHGVF"], "layout2dUrl": "1783690626885-613145061.webp", "layout3dUrl": "1783690629762-361424727.webp", "localityGuide": {"images": ["1783690643067-42807006.webp", "1783690644008-688797790.webp", "1783690656934-190951847.webp", "1783690657804-818182379.webp"], "description": "sdfghgfdsdfg\\nfdsdfgvbhn\\ngfdsaf\\ngbvhngfdse\\ngbnhgf\\ndsefvgbn \\nbvgfdsfvgbn \\nbfdsgb\\nvnm ", "customPoints": [{"label": "dfghgfghj", "value": "hgf"}, {"label": "ghgfghj", "value": "hgfg"}, {"label": "ghgf", "value": "ghg"}, {"label": "gfgh", "value": "gg"}], "pendingLocalityImages": []}, "developerImages": ["1783690721821-518594535.webp", "1783690722537-466329347.webp", "1783690722790-733500877.webp", "1783690723167-49224479.webp"], "developerDescription": "GFDFGHJKJHGFDGHJ\\nSDFSADCFVCBGFD\\nSFVBVFD\\nSAFVB\\nFDSFVB\\nGFDSVGBFVDSFGVBGFDSEFGVBFVDESFG\\nBGFDEDSFG\\nBDSEDFGHNHGTRHGJMHYTJHHUYT\\nUJK,HUYTJHGTRE\\nFEWQ\\nERTGHYR656\\nUIJKLUO\\nOLP;OI98KLJIUYTH\\nRE4", "pendingDeveloperImages": ["1783690721821-518594535.webp", "1783690722537-466329347.webp", "1783690722790-733500877.webp", "1783690723167-49224479.webp"]}
82	2026-07-14 06:17:56.135463	2026-07-15 10:05:10.572153	\N	2	new flats	1784009845073-499819282.webp	this is the new property	India	Uttarakhand	Kanpur	4543543	90/221	12.976,14.121	26	f	f	1784009845073-499819282.webp	{"mapUrl": "", "highlights": ["wrefwerfwefwe", "fwefwefwefwef", "fweafawefawef"], "layout2dUrl": "1784009849722-251381247.webp"pg_dump: processing data for table "public.property_categories"
pg_dump: dumping contents of table "public.property_categories"
, "layout3dUrl": "1784009852720-995943014.webp", "localityGuide": {"images": [], "description": "sfgwefrwerwewefw", "customPoints": [{"label": "efwwaefew", "value": "ygugyuyguyg"}, {"label": "lijpoijopij", "value": "poijpoijpijoij"}], "pendingLocalityImages": ["1784009855947-949376465.webp", "1784009859975-646448766.webp", "1784009860211-568949143.webp"]}, "pendingChanges": {"name": "new flats edited via test script", "description": "this is the new property description changed via test script"}, "developerImages": ["1784009888389-141133555.webp"], "pendingLayout2dUrl": "1784009849722-251381247.webp", "pendingLayout3dUrl": "1784101373767-885520913.webp", "developerDescription": "ewafwaerfwaergwergwrg", "pendingDeveloperImages": ["1784009888389-141133555.webp"]}
84	2026-07-15 07:28:59.609195	2026-07-15 08:01:14.68928	\N	3	Emerald Gulistan	1784099508718-326606271.webp	An Independent House in Emerald Gulistan	India	UttarPradesh	Kanpur	208001	J. K. Colony, Jajmau 	\N	59	f	f	\N	{"mapUrl": "", "highlights": ["537 SqFt"], "layout2dUrl": "1784099641111-491214609.webp", "layout3dUrl": "1784099745788-72160739.webp", "localityGuide": {"images": [], "description": "Emerald Gulistan is Kanpur’s first planned mega township, spanning a massive 90-acre gated community in Jajmau. Developed by Ritu Housing, it offers contemporary 3BHK independent floors, luxurious villas, and residential plots. Residents enjoy over 23 modern amenities, including landscaped parks, a clubhouse, sports courts, and 24/7 security surveillance", "customPoints": [], "pendingLocalityImages": ["1784100217541-100863208.webp", "1784100296402-143240028.webp"]}, "developerImages": ["1784101333975-398056910.webp"], "developerDescription": "Mrs. Sita Sharma is a 52-year-old property owner known for her responsible and organized approach to property management. She has owned and maintained the property for several years, ensuring it remains clean, well-maintained, and structurally sound. She is courteous, cooperative, and attentive to regular upkeep, including timely repairs and routine maintenance. Mrs. Sharma values a peaceful neighborhood and takes pride in keeping the property in excellent condition while complying with all applicable local regulations.", "pendingDeveloperImages": []}
\.


--
-- TOC entry 4166 (class 0 OID 37668)
-- Dependencies: 269
-- Data for Name: property_categories; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.property_categories (id, created_at, updated_at, deleted_at, name, image_url, space_type_id, property_document_type_id, status, is_featured) FROM stdin;
1	2026-06-08 06:10:54.063	2026-06-08 06:10:54.063	\N	Budget Flat	https://images.unsplash.com/photo-1545324418-cc1a3fa10c00	1	2	active	f
2	2026-06-08 06:11:02.231	2026-06-08 06:11:02.231	\N	Luxury Flat	https://images.unsplash.com/photo-1512917774080-9991f1c4c750	1	2	active	t
3	2026-06-08 06:11:11.585	2026-06-08 06:11:11.585	\N	Independent House	https://images.unsplash.com/photo-1580587771525-78b9dba3b914	2	2	active	t
4	2026-06-08 06:11:17.81	2026-06-08 06:11:17.81	\N	Townhouse	https://images.unsplash.com/photo-1605276374104-dee2a0ed3cd6	2	2	active	f
5	2026-06-08 06:11:25.252	2026-06-08 06:11:25.252	\N	Luxury Villa	https://images.unsplash.com/photo-1613490493576-7fde63acd811	3	2	active	t
6	2026-06-08 06:11:31.477	2026-06-08 06:11:31.477	\N	Beachfront Villa	https://images.unsplash.com/photo-1540555700478-4be289fbecef	3	2	active	t
7	2026-06-08 06:11:38.918	2026-06-08 06:11:38.918	\N	Corporate Office	https://images.unsplash.com/photo-1497366216548-37526070297c	4	3	active	t
8	2026-06-08 06:11:45.169	2026-06-08 06:11:45.169	\N	Co-working Space	https://images.unsplash.com/photo-1497215728101-856f4ea42174	4	3	active	t
9	2026-06-08 06:11:52.594	2026-06-08 06:11:52.594	\N	Agricultural Land	https://images.unsplash.com/photo-1500382017468-9049fed747ef	5	2	active	f
10	2026-06-08 06:11:56.893	2026-06-08 06:11:56.893	\N	Commercial Land	https://images.unsplash.com/photo-1500530855697-b586d89ba3ee	5	2	active	t
11	2026-06-08 06:12:02.429	2026-06-08 06:12:02.429	\N	Residential Plot	https://impg_dump: processing data for table "public.property_category_document_types"
pg_dump: dumping contents of table "public.property_category_document_types"
pg_dump: processing data for table "public.property_document_types"
pg_dump: dumping contents of table "public.property_document_types"
pg_dump: processing data for table "public.recent_searches"
pg_dump: dumping contents of table "public.recent_searches"
ages.unsplash.com/photo-1524813686514-a57563d77965	6	2	active	t
12	2026-06-08 06:12:06.973	2026-06-08 06:12:06.973	\N	Student PG	https://images.unsplash.com/photo-1555854877-bab0e564b8d5	7	4	active	t
13	2026-06-08 06:12:13.205	2026-06-08 06:12:13.205	\N	Working Professionals PG	https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf	7	4	active	t
14	2026-06-08 06:12:20.618	2026-06-08 06:12:20.618	\N	Standard Apartment	https://images.unsplash.com/photo-1560448204-e02f11c3d0e2	8	2	active	t
15	2026-06-08 06:12:26.225	2026-06-08 06:12:26.225	\N	Countryside Farmhouse	https://images.unsplash.com/photo-1500076656116-558758c991c1	9	2	active	t
16	2026-06-08 06:12:31.756	2026-06-08 06:12:31.756	\N	Premium Co-living Space	https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af	10	4	active	t
17	2026-06-08 06:12:37.272	2026-06-08 06:12:37.272	\N	Student Hostel	https://images.unsplash.com/photo-1555854877-bab0e564b8d5	11	4	active	t
18	2026-06-08 06:12:41.575	2026-06-08 06:12:41.575	\N	Backpacker Hostel	https://images.unsplash.com/photo-1626125345510-4603468eedfb	11	4	active	f
\.


--
-- TOC entry 4168 (class 0 OID 37684)
-- Dependencies: 271
-- Data for Name: property_category_document_types; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.property_category_document_types (property_category_id, property_document_type_id) FROM stdin;
1	2
1	4
2	2
2	4
3	2
3	4
4	2
4	4
5	1
5	2
6	1
6	2
7	3
7	5
8	3
8	5
9	2
10	2
10	5
11	1
11	2
12	4
13	4
14	2
14	4
15	2
16	4
17	4
18	4
\.


--
-- TOC entry 4169 (class 0 OID 37689)
-- Dependencies: 272
-- Data for Name: property_document_types; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.property_document_types (id, created_at, updated_at, deleted_at, name, type, is_required, status) FROM stdin;
1	2026-06-08 06:10:47.815	2026-06-08 06:10:47.815	\N	RERA Registration Certificate	file	t	active
2	2026-06-08 06:10:48.782	2026-06-08 06:10:48.782	\N	Property Deed	file	t	active
3	2026-06-08 06:10:49.74	2026-06-08 06:10:49.74	\N	Commercial Occupancy Certificate	file	f	active
4	2026-06-08 06:10:50.702	2026-06-08 06:10:50.702	\N	Owner Identification Proof	text	t	active
5	2026-06-08 06:10:51.659	2026-06-08 06:10:51.659	\N	No Objection Certificate (NOC)	file	f	active
\.


--
-- TOC entry 4171 (class 0 OID 37704)
-- Dependencies: 274
-- Data for Name: recent_searches; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.recent_searches (id, created_at, updated_at, deleted_at, user_id, query, "rawFilters") FROM stdin;
1	2026-07-03 09:33:07.011593	2026-07-03 09:33:07.011593	\N	38	In Mumbai • For rent	tab=rent
2	2026-07-03 09:33:25.109397	2026-07-03 09:33:25.109397	\N	38	In Mumbai • For buy	location=New+Delhi
3	2026-07-04 05:43:05.58619	2026-07-04 05:43:05.58619	\N	43	In Mumbai • For buy	
4	2026-07-04 05:43:13.863547	2026-07-04 05:43:13.863547	\N	43	In Kanpur • For buy	city=Kanpur
5	2026-07-04 06:35:59.192914	2026-07-04 06:35:59.192914	\N	3	In Mumbai • For buy	location=Kanpur
6	2026-07-04 06:36:04.608047	2026-07-04 06:36:04.608047	\N	3	In Kanpur • For buy	location=Kanpur&city=Kanpur
7	2026-07-04 15:48:03.699016	2026-07-04 15:48:03.699016	\N	44	In Near Me • For buy	tab=buy&subMode=buy&city=Near+Me&locations=Near+Me
8	2026-07-08 12:02:44.153966	2026-07-08 12:02:44.153966	\N	26	In Mumbai • For buy	tab=buy&subMode=buy
9	2026-07-08 12:02:57.500297	2026-07-08 12:02:57.500297	\N	26	In Kanpur • For buy	tab=buy&subMode=buy&city=Kanpur
10	2026-07-08 13:26:43.340466	2026-07-08 13:26:43.340466	\N	26	In all-india • For buy	tab=buy&subMode=buy&locations=kanpur
11	2026-07-08 13:50:50.543713	2026-07-08 13:50:50.543713	\N	38	In all-india • For buy	tab=buy&subMode=buy&locations=luxury
12	2026-07-08 13:50:53.671198	2026-07-08 13:50:53.671198	\N	38	In Kanpur • For buy	tab=buy&subMode=buy&locations=luxury&city=Kanpur
13	2026-07-08 13:55:34.425551	2026-07-08 13:55:34.425551	\N	38	In Hyderabad • For buy	tab=buy&city=Hyderabad&locations=LUXURY
14	2026-07-08 13:55:35.730884	2026-07-08 13:55:35.730884	\N	38	In Bangalore • For buy	tab=buy&city=Bangalore&locations=LUXURY
15	2026-07-08 13:5pg_dump: processing data for table "public.referrals"
pg_dump: dumping contents of table "public.referrals"
pg_dump: processing data for table "public.section_property_assignments"
pg_dump: dumping contents of table "public.section_property_assignments"
pg_dump: processing data for table "public.shortlists"
pg_dump: dumping contents of table "public.shortlists"
pg_dump: processing data for table "public.space_amenities"
pg_dump: dumping contents of table "public.space_amenities"
5:37.042007	2026-07-08 13:55:37.042007	\N	38	In Dubai • For buy	tab=buy&city=Dubai&locations=LUXURY
16	2026-07-08 13:55:40.301587	2026-07-08 13:55:40.301587	\N	38	In Lucknow • For buy	tab=buy&city=Lucknow&locations=LUXURY
17	2026-07-09 07:07:37.373808	2026-07-09 07:07:37.373808	\N	47	In all-india • For buy	tab=buy&subMode=buy&locations=pent
18	2026-07-10 15:58:43.502308	2026-07-10 15:58:43.502308	\N	3	In all-india • For buy	tab=buy&subMode=buy&locations=new+test
19	2026-07-15 07:56:59.896024	2026-07-15 07:56:59.896024	\N	5	In Kanpur • For buy	tab=buy&subMode=buy&city=Kanpur&locations=Emerald+Gulistan
\.


--
-- TOC entry 4173 (class 0 OID 37717)
-- Dependencies: 276
-- Data for Name: referrals; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.referrals (id, created_at, updated_at, deleted_at, referrer_name, referrer_phone, referrer_email, friend_name, friend_phone, friend_email, service, city, status, assigned_user_id, notes, inquiry_count, next_follow_up_at, status_history) FROM stdin;
\.


--
-- TOC entry 4175 (class 0 OID 37740)
-- Dependencies: 278
-- Data for Name: section_property_assignments; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.section_property_assignments (id, created_at, updated_at, deleted_at, section_id, listing_id, display_order) FROM stdin;
217	2026-07-09 11:51:49.840818	2026-07-09 11:51:49.840818	\N	1	69	0
218	2026-07-09 11:51:52.47399	2026-07-09 11:51:52.47399	\N	2	69	0
220	2026-07-09 11:51:56.670262	2026-07-09 11:51:56.670262	\N	4	69	0
221	2026-07-09 11:51:58.471796	2026-07-09 11:51:58.471796	\N	5	69	0
222	2026-07-09 11:52:00.224027	2026-07-09 11:52:00.224027	\N	6	69	0
223	2026-07-09 11:52:01.968105	2026-07-09 11:52:01.968105	\N	7	69	0
224	2026-07-09 11:52:03.746263	2026-07-09 11:52:03.746263	\N	8	69	0
225	2026-07-09 11:52:05.459081	2026-07-09 11:52:05.459081	\N	9	69	0
226	2026-07-09 11:52:07.191855	2026-07-09 11:52:07.191855	\N	10	69	0
227	2026-07-09 11:52:09.030845	2026-07-09 11:52:09.030845	\N	11	69	0
228	2026-07-09 11:52:10.850641	2026-07-09 11:52:10.850641	\N	12	69	0
229	2026-07-09 11:52:12.686606	2026-07-09 11:52:12.686606	\N	13	69	0
230	2026-07-09 11:52:14.619821	2026-07-09 11:52:14.619821	\N	14	69	0
232	2026-07-09 11:52:18.78649	2026-07-09 11:52:18.78649	\N	16	69	0
233	2026-07-09 11:52:20.564958	2026-07-09 11:52:20.564958	\N	17	69	0
234	2026-07-09 11:52:22.518493	2026-07-09 11:52:22.518493	\N	18	69	0
235	2026-07-09 11:52:25.180983	2026-07-09 11:52:25.180983	\N	19	69	0
236	2026-07-09 11:52:28.386447	2026-07-09 11:52:28.386447	\N	20	69	0
237	2026-07-10 15:18:23.564771	2026-07-10 15:18:23.564771	\N	1	74	0
238	2026-07-10 15:18:26.563086	2026-07-10 15:32:05.542106	\N	3	74	1
240	2026-07-10 15:35:22.760318	2026-07-10 15:35:22.760318	\N	7	74	0
239	2026-07-10 15:35:20.828735	2026-07-10 15:37:38.055818	\N	6	74	1
241	2026-07-10 15:35:24.709553	2026-07-10 15:38:09.535104	\N	9	74	1
242	2026-07-11 08:31:12.926726	2026-07-11 08:31:12.926726	\N	1	75	1
243	2026-07-11 08:31:16.580036	2026-07-11 08:31:16.580036	\N	3	75	1
244	2026-07-11 08:31:18.682829	2026-07-11 08:31:18.682829	\N	4	75	1
208	2026-07-08 13:56:53.474133	2026-07-08 13:56:53.474133	\N	13	63	4
212	2026-07-08 13:57:01.544633	2026-07-08 13:57:01.544633	\N	17	63	4
151	2026-07-04 15:21:06.363969	2026-07-04 15:21:06.363969	\N	17	52	0
245	2026-07-13 13:25:21.988624	2026-07-13 13:25:21.988624	\N	15	69	0
246	2026-07-13 13:25:51.679423	2026-07-13 13:25:51.679423	\N	15	74	1
247	2026-07-14 08:10:45.90709	2026-07-14 08:10:45.90709	\N	1	77	5
248	2026-07-14 08:10:51.606896	2026-07-14 08:10:51.606896	\N	3	77	5
\.


--
-- TOC entry 4177 (class 0 OID 37752)
-- Dependencies: 280
-- Data for Name: shortlists; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.shortlists (id, created_at, updated_at, deleted_at, buyer_id, listing_id) FROM stdin;
\.


--
-- TOC entry 4179 (class 0 OID 37763)
-- Dependencies: 282
-- Data for Name: space_amenities; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.space_amenities (space_id, amenity_id) FROM stdin;
58	5
58	6
58	7
58	8
60	5
60	6
60	8
64	5
64	6
64	7
64	8
65	5
65	6
65	7
65pg_dump: processing data for table "public.space_attribute_values"
pg_dump: dumping contents of table "public.space_attribute_values"
	8
66	1
66	2
66	3
66	4
68	5
68	6
68	7
68	8
69	5
69	6
69	7
69	8
70	5
70	6
70	7
70	8
41	5
41	8
45	15
71	5
71	6
71	8
72	5
72	6
72	7
72	8
73	9
73	11
\.


--
-- TOC entry 4180 (class 0 OID 37768)
-- Dependencies: 283
-- Data for Name: space_attribute_values; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.space_attribute_values (id, created_at, updated_at, deleted_at, space_id, space_attribute_id, value) FROM stdin;
340	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	1	3
341	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	2	3
342	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	3	3
343	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	4	3
344	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	5	3
345	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	6	3
346	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	7	3
368	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	1	6
369	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	2	3
370	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	3	Under Construction
371	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	4	150
372	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	5	GZ
373	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	6	5
374	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	69	7	5
375	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	1	5
376	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	2	1
377	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	3	Fully Furnished
378	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	4	500
379	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	5	GZ
380	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	6	5
381	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	7	3
312	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	1	4
313	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	2	2
314	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	3	UNDER CONSUTRUCTION
315	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	4	1350
316	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	5	SQFT
317	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	6	2
318	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	7	3
326	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	1	4
327	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	2	4
328	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	3	Furnished
329	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	4	128
330	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	5	gz
331	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	6	4
332	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	60	7	3
227	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	1	3
228	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	2	3
229	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	4	4
230	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	5	45
231	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	6	1
232	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	7	3
233	2026-06-19 13:20:55.775968	2026-06-19 13:20:55.775968	\N	42	1	3
234	2026-06-19 13:20:55.775968	2026-06-19 13:20:55.775968	\N	42	4	400
235	2026-06-19 13:20:55.775968	2026-06-19 13:20:55.775968	\N	42	5	sqft
236	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	43	40	3
237	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	43	43	1222
238	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	43	44	sqft
239	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	43	46	2
240	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	43	42	Semi-Furnished
241	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	43	41	3
242	2026-06-23 14:59:23.196613	2026-06-23 14:59:23.196613	\N	44	40	1
243	2026-06-23 14:59:23.196613	2026-06-23 14:59:23.196613	\N	44	43	100
244	2026-06-23 14:59:23.196613	2026-06-23pg_dump: processing data for table "public.space_attributes"
pg_dump: dumping contents of table "public.space_attributes"
 14:59:23.196613	\N	44	44	sqft
245	2026-06-23 14:59:23.196613	2026-06-23 14:59:23.196613	\N	44	46	2
246	2026-06-23 14:59:23.196613	2026-06-23 14:59:23.196613	\N	44	42	Semi-Furnished
247	2026-06-23 14:59:23.196613	2026-06-23 14:59:23.196613	\N	44	41	3
248	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	45	40	1
249	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	45	43	1200
250	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	45	44	sqft
251	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	45	46	2
252	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	45	42	Semi-Furnished
253	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	45	41	3
300	2026-07-04 13:01:55.078246	2026-07-04 13:01:55.078246	\N	48	8	3
301	2026-07-04 13:01:55.078246	2026-07-04 13:01:55.078246	\N	48	10	Semi-Furnished
302	2026-07-04 13:01:55.078246	2026-07-04 13:01:55.078246	\N	48	11	1315
303	2026-07-04 13:01:55.078246	2026-07-04 13:01:55.078246	\N	48	12	sqft
304	2026-07-04 13:01:55.078246	2026-07-04 13:01:55.078246	\N	48	14	2
382	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	1	3
383	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	2	3
384	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	3	3
385	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	4	3
386	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	5	3
387	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	6	3
388	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	7	3
403	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	1	2
404	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	2	1
405	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	3	furnished
406	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	4	100
407	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	5	GZ
408	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	6	2
409	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	72	7	2
445	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	8	2
446	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	9	2
447	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	10	Semi-furnish
448	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	11	537
449	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	12	SqFt
450	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	13	80
451	2026-07-15 08:54:45.50948	2026-07-15 08:54:45.50948	\N	73	14	2
459	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	1	3
460	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	2	3
461	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	3	3
462	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	4	3
463	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	5	3
464	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	6	3
465	2026-07-15 09:06:38.280077	2026-07-15 09:06:38.280077	\N	71	7	3
466	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	1	3
467	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	2	2
468	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	3	FURNUISHED
469	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	4	1000
470	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	5	SQFT
471	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	6	3
472	2026-07-15 09:34:27.751174	2026-07-15 09:34:27.751174	\N	66	7	2
\.


--
-- TOC entry 4182 (class 0 OID 37782)
-- Dependencies: 285
-- Data for Name: space_attributes; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.space_attributes (id, created_at, updated_at, deleted_at, space_type_id, field_key, label, field_type, is_required, sort_order, status) FROM stdin;
1	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	bhk	BHK Count	number	t	1	active
2	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	floor_number	Floor Number	number	f	2	active
3	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	furnishing	Furnishing Status	text	f	3	active
4	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	size_value	Size	number	t	4	active
5	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	size_unit	Size Unit	text	t	5	active
6	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	balconies	Balconies Count	number	f	6	active
7	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	1	bathrooms	Bathrooms Count	number	f	7	active
8	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	bhk	BHK Count	number	t	1	active
9	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	floors	Total Floors	number	f	2	active
10	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	furnishing	Furnishing Status	text	f	3	active
11	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	size_value	Plot/Built Area size	number	t	4	active
12	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	size_unit	Size Unit	text	t	5	active
13	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	garden_area	Garden Area (sqft)	number	f	6	active
14	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	2	bathrooms	Bathrooms Count	number	f	7	active
15	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	bhk	BHK Count	number	t	1	active
16	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	furnishing	Furnishing Status	text	f	2	active
17	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	size_value	Total Area size	number	t	3	active
18	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	size_unit	Size Unit	text	t	4	active
19	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	private_pool	Private Pool Count	number	f	5	active
20	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	lawn_area	Lawn Area (sqft)	number	f	6	active
21	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	3	bathrooms	Bathrooms Count	number	f	7	active
22	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	4	cabin_count	Cabin Count	number	f	1	active
23	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	4	workstations	Workstation Count	number	f	2	active
24	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	4	floor_number	Floor Number	number	f	3	active
25	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	4	size_value	Carpet Area size	number	t	4	active
26	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	4	size_unit	Size Unit	text	t	5	active
27	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	4	conference_rooms	Conference Rooms Count	number	f	6	active
28	2026-06-08 06:11:51.159	2026-06-08 06:11:51.159	\N	5	size_value	Plot Area size	number	t	1	active
29	2026-06-08 06:11:51.159	2026-06-08 06:11:51.159	\N	5	size_unit	Size Unit	text	t	2	active
30	2026-06-08 06:11:51.159	2026-06-08 06:11:51.159	\N	5	zoning_type	Zoning Type	text	t	3	active
31	2026-06-08 06:11:51.159	2026-06-08 06:11:51.159	\N	5	boundary_wall	Boundary Wall Status	text	f	4	active
32	2026-06-08 06:12:00.988	2026-06-08 06:12:00.988	\N	6	size_value	Plot Area size	number	t	1	active
33	2026-06-08 06:12:00.988	2026-06-08 06:12:00.988	\N	6	size_unit	Size Unit	text	t	2	active
34	2026-06-08 06:12:00.988	2026-06-08 06:12:00.988	\N	6	zoning_type	Zoning Type	text	t	3	active
35	2026-06-08 06:12:00.988	2026-06-08 06:12:00.988	\N	6	boundary_wall	Boundary Wall Status	text	f	4	active
36	2026-06-08 06:12:05.537	2026-06-08 06:12:05.537	\N	7	occupancy_type	Occupancy Type	text	t	1	active
37	2026-06-08 06:12:05.537	2026-06-08 06:12:05.537	\N	7	gender_allowed	Gender Allowed	text	t	2	active
38	2026-06-08 06:12:05.537	2026-06-08 06:12:05.537	\N	7	food_included	Food Included	text	t	3	active
39	2026-06-08 06:12:05.537	2026-06-08 06:12:05.537	\N	7	bathrooms	Bathrooms Count	number	f	4	active
40	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	bhk	BHK Count	number	t	1	active
41	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	floor_number	Floor Number	number	f	2	active
42	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	furnishing	Furnishing Status	text	f	3	active
43	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	size_value	Size	number	t	4	active
44	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	size_unit	Size Unit	text	t	5	active
45	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	balconies	Balconies Count	number	f	6	active
46	2026-pg_dump: processing data for table "public.space_facilities"
pg_dump: dumping contents of table "public.space_facilities"
pg_dump: processing data for table "public.space_images"
pg_dump: dumping contents of table "public.space_images"
06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	8	bathrooms	Bathrooms Count	number	f	7	active
47	2026-06-08 06:12:24.793	2026-06-08 06:12:24.793	\N	9	bhk	BHK Count	number	t	1	active
48	2026-06-08 06:12:24.793	2026-06-08 06:12:24.793	\N	9	size_value	Total Farm Area	number	t	2	active
49	2026-06-08 06:12:24.793	2026-06-08 06:12:24.793	\N	9	size_unit	Size Unit	text	t	3	active
50	2026-06-08 06:12:24.793	2026-06-08 06:12:24.793	\N	9	garden_area	Garden/Lawn Area	number	f	4	active
51	2026-06-08 06:12:24.793	2026-06-08 06:12:24.793	\N	9	bedrooms	Bedrooms Count	number	f	5	active
52	2026-06-08 06:12:30.314	2026-06-08 06:12:30.314	\N	10	occupancy_type	Occupancy Type	text	t	1	active
53	2026-06-08 06:12:30.314	2026-06-08 06:12:30.314	\N	10	gender_allowed	Gender Allowed	text	t	2	active
54	2026-06-08 06:12:30.314	2026-06-08 06:12:30.314	\N	10	food_included	Food Included	text	t	3	active
55	2026-06-08 06:12:30.314	2026-06-08 06:12:30.314	\N	10	bathrooms	Bathrooms Count	number	f	4	active
56	2026-06-08 06:12:35.832	2026-06-08 06:12:35.832	\N	11	occupancy_type	Occupancy Type	text	t	1	active
57	2026-06-08 06:12:35.832	2026-06-08 06:12:35.832	\N	11	gender_allowed	Gender Allowed	text	t	2	active
58	2026-06-08 06:12:35.832	2026-06-08 06:12:35.832	\N	11	food_included	Food Included	text	t	3	active
59	2026-06-08 06:12:35.832	2026-06-08 06:12:35.832	\N	11	bathrooms	Bathrooms Count	number	f	4	active
\.


--
-- TOC entry 4184 (class 0 OID 37801)
-- Dependencies: 287
-- Data for Name: space_facilities; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.space_facilities (space_id, facility_id) FROM stdin;
58	4
58	5
58	6
60	4
60	5
60	6
64	4
64	5
64	6
65	4
65	5
65	6
66	1
66	2
66	3
68	4
68	5
68	6
69	4
69	5
69	6
70	4
70	5
70	6
41	5
41	6
71	4
71	5
71	6
72	4
72	5
72	6
73	7
73	8
\.


--
-- TOC entry 4185 (class 0 OID 37806)
-- Dependencies: 288
-- Data for Name: space_images; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.space_images (id, created_at, updated_at, deleted_at, space_id, url, is_primary, sort_order, approval_status) FROM stdin;
110	2026-07-08 13:35:31.150343	2026-07-08 13:50:36.797066	\N	58	1783517690844-102190883.webp	f	1	approved
109	2026-07-08 13:35:31.150343	2026-07-08 13:50:36.797066	\N	58	1783517691636-118248313.webp	t	0	approved
114	2026-07-08 13:35:31.150343	2026-07-08 13:50:36.797066	\N	58	1783517690805-605876995.webp	f	5	approved
112	2026-07-08 13:35:31.150343	2026-07-08 13:50:36.797066	\N	58	1783517690458-681695268.webp	f	3	approved
111	2026-07-08 13:35:31.150343	2026-07-08 13:50:36.797066	\N	58	1783517690405-599840336.webp	f	2	approved
113	2026-07-08 13:35:31.150343	2026-07-08 13:50:36.797066	\N	58	1783517690476-757016685.webp	f	4	approved
121	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580523135-66997040.webp	t	0	approved
42	2026-06-19 13:20:55.775968	2026-07-04 06:13:47.391584	\N	42	1781875204933-966898812.webp	t	0	approved
122	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580530150-14106305.webp	f	1	approved
123	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580529477-130203370.webp	f	2	approved
124	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580531243-750139907.webp	f	3	approved
125	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580528836-97224798.webp	f	4	approved
126	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580528515-96850942.webp	f	5	approved
127	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580531391-267729658.webp	f	6	approved
128	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580529053-168246681.webp	f	7	approved
129	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580527165-100337933.webp	f	8	approved
130	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580530706-127310588.webp	f	9	approved
131	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580530571-518609623.webp	f	10	approved
132	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580528963-805711663.webp	f	11	approved
133	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580527508-499596362.webp	f	12	approved
134	2026-07-09 07:02:24.17065	2026-07-09 07:05:57.687053	\N	60	1783580514601-806313680.webp	f	13	approved
67	2026-07-04 13:01:55.078246	2026-07-04 13:02:28.174616	\N	48	1783170077515-515181961.webp	f	0	approved
68	2026-07-04 13:01:55.078246	2026-07-04 13:02:32.613019	\N	48	1783170081601-138614268.webp	f	1	approved
69	2026-07-04 13:01:55.078246	2026-07-04 13:02:40.067857	\N	48	1783170085463-982200912.webp	f	2	approved
70	2026-07-04 13:01:55.078246	2026-07-04 13:02:44.236906	\N	48	1783170089217-939876920.webp	f	3	approved
71	2026-07-04 13:01:55.078246	2026-07-04 13:02:52.196801	\N	48	1783170092276-79022178.webp	f	4	approved
205	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597588443-364704812.webp	f	1	pending
206	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597594540-254372948.webp	f	2	pending
207	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597200-592882090.webp	f	3	pending
208	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597598367-394291825.webp	f	4	pending
209	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597598353-677656381.webp	f	5	pending
210	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597598095-63393614.webp	f	6	pending
211	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597407-990577339.webp	f	7	pending
212	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597739-852603450.webp	f	8	pending
213	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597154-643934818.webp	f	9	pending
214	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597735-820057130.webp	f	10	pending
215	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597596642-198456537.webp	f	11	pending
216	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597596720-572452900.webp	f	12	pending
217	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597595278-944387120.webp	f	13	pending
204	2026-07-09 11:46:55.062049	2026-07-09 11:50:41.270418	\N	64	1783597597061-986966350.webp	t	0	approved
218	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597598234-341381115.webp	f	14	pending
220	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597670-38790785.webp	f	16	pending
221	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597746-578118157.webp	f	17	pending
222	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597524-603308986.webp	f	18	pending
223	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597449-424008851.webp	f	19	pending
225	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597598397-325047081.webp	f	21	pending
226	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597814-922956051.webp	f	22	pending
227	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597598541-121198724.webp	f	23	pending
228	2026-07-09 11:46:55.062049	2026-07-09 11:46:55.062049	\N	64	1783597597035-36689214.webp	f	24	pending
224	2026-07-09 11:46:55.062049	2026-07-09 11:50:48.450347	\N	64	1783597597418-586916447.webp	f	20	approved
219	2026-07-09 11:46:55.062049	2026-07-09 11:50:54.043567	\N	64	1783597597939-517339031.webp	f	15	approved
229	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	1783674544919-655546883.webp	t	0	pending
230	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	1783674544914-613756735.webp	f	1	pending
232	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	1783674544958-552024927.webp	f	3	pending
235	2026-07-10 09:10:11.811714	2026-07-10 09:10:11.811714	\N	65	1783674545035-172193459.webp	f	6	pending
266	2026-07-11 08:13:12.988253	2026-07-11 08:25:54.840506	\N	70	1783757576559-27971904.webp	f	2	approved
269	2026-07-11 08:13:12.988253	2026-07-11 08:26:09.794736	\N	70	1783757578490-186348254.webp	f	5	approved
270	2026-07-11 08:13:12.988253	2026-07-11 08:26:14.276681	\N	70	1783757577097-661342600.webp	f	6	approved
268	2026-07-11 08:13:12.9pg_dump: processing data for table "public.space_types"
pg_dump: dumping contents of table "public.space_types"
pg_dump: processing data for table "public.spaces"
pg_dump: dumping contents of table "public.spaces"
88253	2026-07-11 08:26:18.097594	\N	70	1783757577172-618549359.webp	f	4	approved
264	2026-07-11 08:13:12.988253	2026-07-11 08:26:22.179149	\N	70	1783757579509-573453044.webp	t	0	approved
233	2026-07-10 09:10:11.811714	2026-07-14 06:24:05.559715	\N	65	1783674544982-940749270.webp	f	4	approved
234	2026-07-10 09:10:11.811714	2026-07-14 06:24:09.341517	\N	65	1783674545006-689007378.webp	f	5	approved
231	2026-07-10 09:10:11.811714	2026-07-15 10:30:31.629746	\N	65	1783674545346-12403443.webp	f	2	approved
259	2026-07-10 15:11:55.896917	2026-07-10 15:21:12.041265	\N	69	1783696189159-914920088.webp	t	0	approved
263	2026-07-10 15:11:55.896917	2026-07-10 15:21:22.799511	\N	69	1783696185560-358973623.webp	f	4	approved
260	2026-07-10 15:11:55.896917	2026-07-10 15:21:29.099634	\N	69	1783696186526-29807925.webp	f	1	approved
261	2026-07-10 15:11:55.896917	2026-07-10 15:22:12.633477	\N	69	1783696188644-325984914.webp	f	2	approved
262	2026-07-10 15:11:55.896917	2026-07-10 15:22:19.748439	\N	69	1783696190486-370700303.webp	f	3	approved
267	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	70	1783757575783-363591937.webp	f	3	pending
274	2026-07-13 13:38:15.690972	2026-07-13 13:38:15.690972	\N	68	1783690762336-957760051.webp	t	3	pending
281	2026-07-14 07:55:42.980804	2026-07-14 08:03:18.40571	\N	72	1784015700342-666861637.webp	f	1	approved
282	2026-07-14 07:55:42.980804	2026-07-14 08:04:00.013599	\N	72	1784015700255-15161075.webp	f	2	approved
280	2026-07-14 07:55:42.980804	2026-07-14 08:04:08.969961	\N	72	1784015700550-62976243.webp	t	0	approved
283	2026-07-14 07:55:42.980804	2026-07-14 08:04:13.764276	\N	72	1784015699898-580326524.webp	f	3	approved
271	2026-07-13 13:38:15.690972	2026-07-15 06:41:40.547401	\N	68	1783690762369-802045219.webp	f	0	approved
272	2026-07-13 13:38:15.690972	2026-07-15 06:41:45.955128	\N	68	1783690762343-308109093.webp	f	1	approved
273	2026-07-13 13:38:15.690972	2026-07-15 06:41:47.350823	\N	68	1783690762333-930759927.webp	f	2	approved
275	2026-07-13 13:38:15.690972	2026-07-15 08:00:47.735838	\N	68	1783690762365-450789318.webp	f	4	approved
288	2026-07-15 08:54:45.50948	2026-07-15 08:55:25.180063	\N	73	1784105655137-340803900.webp	f	1	approved
289	2026-07-15 08:54:45.50948	2026-07-15 08:55:33.83853	\N	73	1784105672052-351995662.webp	f	2	approved
287	2026-07-15 08:54:45.50948	2026-07-15 08:55:38.798584	\N	73	1784105643099-119124279.webp	t	0	approved
\.


--
-- TOC entry 4187 (class 0 OID 37823)
-- Dependencies: 290
-- Data for Name: space_types; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.space_types (id, created_at, updated_at, deleted_at, name, status, description) FROM stdin;
1	2026-06-08 06:10:52.618	2026-06-08 06:10:52.618	\N	Flat	active	Residential flat units
2	2026-06-08 06:11:10.148	2026-06-08 06:11:10.148	\N	House	active	Independent residential houses
3	2026-06-08 06:11:23.816	2026-06-08 06:11:23.816	\N	Villa	active	Luxurious standalone villas
4	2026-06-08 06:11:37.475	2026-06-08 06:11:37.475	\N	Office	active	Commercial office spaces
5	2026-06-08 06:11:51.159	2026-06-08 06:11:51.159	\N	Land	active	Vacant land properties
6	2026-06-08 06:12:00.988	2026-06-08 06:12:00.988	\N	Plots	active	Residential or commercial plots
7	2026-06-08 06:12:05.537	2026-06-08 06:12:05.537	\N	PG	active	Paying guest accommodations
8	2026-06-08 06:12:19.182	2026-06-08 06:12:19.182	\N	Apartment	active	Residential apartments
9	2026-06-08 06:12:24.793	2026-06-08 06:12:24.793	\N	Farm-house	active	Spacious rural or vacation farmhouses
10	2026-06-08 06:12:30.314	2026-06-08 06:12:30.314	\N	Co-living	active	Shared co-living spaces
11	2026-06-08 06:12:35.832	2026-06-08 06:12:35.832	\N	Hostel	active	Backpacker or student hostel rooms
\.


--
-- TOC entry 4189 (class 0 OID 37837)
-- Dependencies: 292
-- Data for Name: spaces; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.spaces (id, created_at, updated_at, deleted_at, property_id, space_type_id, code, video_url, pending_video_url) FROM stdin;
66	2026-07-10 11:40:59.970482	2026-07-10 11:40:59.970482	\N	76	1	FLAT-829	\N	\N
68	2026-07-10 13:40:11.127955	2026-07-10 pg_dump: processing data for table "public.subscriptions"
pg_dump: dumping contents of table "public.subscriptions"
pg_dump: processing data for table "public.tenant_details"
pg_dump: dumping contents of table "public.tenant_details"
13:42:21.841544	\N	79	1	FLAT-154	1783690766680-287832135.mp4	\N
69	2026-07-10 15:11:55.896917	2026-07-10 15:11:55.896917	\N	80	1	FLAT-838	\N	\N
70	2026-07-11 08:13:12.988253	2026-07-11 08:13:12.988253	\N	81	1	FLAT-347	\N	\N
41	2026-06-15 10:10:08.335127	2026-06-15 10:10:08.335127	\N	41	1	FLAT-799	\N	\N
42	2026-06-19 13:20:55.775968	2026-06-19 13:20:55.775968	\N	41	1	FLAT-292	\N	\N
43	2026-06-23 14:43:34.650714	2026-06-23 14:43:34.650714	\N	42	8	APA-102	\N	\N
44	2026-06-23 14:59:23.196613	2026-06-23 14:59:23.196613	\N	43	8	APA-974	\N	\N
45	2026-06-23 14:59:50.267934	2026-06-23 14:59:50.267934	\N	44	8	APA-423	\N	\N
48	2026-07-04 05:42:52.548188	2026-07-04 05:42:52.548188	\N	47	2	IND-873	\N	\N
55	2026-07-08 12:10:30.907175	2026-07-08 12:10:30.907175	\N	45	1	FLAT-45	\N	\N
56	2026-07-08 12:10:33.505246	2026-07-08 12:10:33.505246	\N	50	1	FLAT-50	\N	\N
58	2026-07-08 13:35:31.150343	2026-07-08 13:35:31.150343	\N	58	1	FLAT-469	\N	\N
60	2026-07-09 07:02:24.17065	2026-07-09 07:02:24.17065	\N	61	1	FLAT-253	\N	\N
64	2026-07-09 11:31:06.81041	2026-07-09 11:31:06.81041	\N	69	1	FLAT-296	\N	\N
65	2026-07-10 09:10:11.811714	2026-07-13 13:34:41.46095	\N	74	1	FLAT-302	\N	\N
71	2026-07-14 06:18:47.333236	2026-07-14 06:18:47.333236	\N	82	1	FLAT-380	\N	\N
72	2026-07-14 07:55:42.980804	2026-07-14 07:55:42.980804	\N	83	1	FLAT-622	\N	\N
73	2026-07-15 07:51:38.204261	2026-07-15 07:51:38.204261	\N	84	2	HOUSE-520	\N	\N
\.


--
-- TOC entry 4191 (class 0 OID 37851)
-- Dependencies: 294
-- Data for Name: subscriptions; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.subscriptions (id, created_at, updated_at, deleted_at, user_id, listings_used, plan_ids) FROM stdin;
9	2026-07-03 09:48:49.130765	2026-07-03 10:45:42.334577	\N	21	0	{1}
11	2026-07-03 09:48:49.138147	2026-07-03 10:45:42.334577	\N	16	0	{1}
10	2026-07-03 09:48:49.134935	2026-07-03 10:45:42.334577	\N	10	0	{1}
12	2026-07-03 09:48:50.575744	2026-07-03 10:45:42.334577	\N	40	0	{1}
13	2026-07-03 09:48:50.593884	2026-07-03 10:45:42.334577	\N	37	0	{1}
5	2026-06-27 08:39:50.495128	2026-07-03 10:45:42.334577	\N	3	1	{1}
3	2026-06-24 14:47:19.273966	2026-07-03 10:45:42.334577	\N	31	0	{1}
8	2026-06-30 04:10:27.994196	2026-07-03 10:45:42.334577	\N	39	1	{1}
14	2026-07-04 05:38:11.118265	2026-07-04 13:05:15.796874	\N	43	2	{1}
15	2026-07-04 15:39:41.420768	2026-07-04 15:47:16.808596	\N	44	1	{1}
16	2026-07-08 12:47:47.030236	2026-07-08 12:47:47.894905	\N	45	0	{1}
17	2026-07-08 13:30:16.923675	2026-07-08 13:37:30.011399	\N	46	1	{1}
19	2026-07-09 11:17:23.464374	2026-07-09 11:17:23.464374	\N	5	0	{}
18	2026-07-09 06:33:23.265839	2026-07-09 11:32:22.079189	\N	47	2	{1}
20	2026-07-10 06:10:59.719205	2026-07-10 06:10:59.719205	\N	49	0	{}
21	2026-07-10 06:20:33.371185	2026-07-10 06:20:34.118894	\N	50	0	{1}
22	2026-07-10 14:41:28.75889	2026-07-10 15:12:40.454876	\N	51	1	{1}
23	2026-07-11 08:01:15.788419	2026-07-11 08:13:36.809844	\N	52	1	{1}
24	2026-07-13 14:26:49.668108	2026-07-13 14:26:49.668108	\N	53	0	{}
7	2026-06-29 06:33:25.683458	2026-07-14 06:19:03.104684	\N	26	14	{1,3,4,2}
25	2026-07-14 07:40:07.564527	2026-07-14 07:55:50.611488	\N	54	1	{1}
26	2026-07-14 10:39:20.503431	2026-07-14 10:39:21.368412	\N	55	0	{1}
27	2026-07-14 14:22:28.375856	2026-07-14 14:22:28.375856	\N	38	0	{}
28	2026-07-15 05:26:18.541935	2026-07-15 05:26:19.357532	\N	56	0	{1}
29	2026-07-15 07:06:49.315133	2026-07-15 07:52:11.989036	\N	59	1	{1}
\.


--
-- TOC entry 4193 (class 0 OID 37867)
-- Dependencies: 296
-- Data for Name: tenant_details; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.tenant_details (id, created_at, updated_at, deleted_at, user_id, gender, date_of_birth, blood_group, occupation, nid, religion, alt_phone, country, state, city, zip_code, address) FROM stdin;
1	2026-06-09 00:53:23.092	2026-06-09 00:53:23.092	\N	6	male	2004-06-10	A+	freelancer	123456789012	Islam		India	Dhaka	Kolkata	208001	Dada Miyan Hata\nBenonganj\nParade
2	2026-06-09 03:36:39.666	2026-06-09 03:36:39.666	\N	7	male	2026-06-08	A+	freelancer	123456785678	Islam	6672767727	India	West Bengal	Kolkata	208001	Dada Miyan Hata\nBenonganj\nParade
pg_dump: processing data for table "public.users"
pg_dump: dumping contents of table "public.users"
3	2026-06-15 11:06:05.589258	2026-06-15 11:06:05.589258	\N	20	female	2006-07-26	O+	Buisness	4421	Islam	9182347650	India	West Bengal	Kolkata	208001	101/60colonel ganj , Kolkata 
\.


--
-- TOC entry 4195 (class 0 OID 37879)
-- Dependencies: 298
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.users (id, created_at, updated_at, deleted_at, "firstName", "lastName", email, phone, password, role, status, "optOutDealerResponse", "optOutReason", parent_id, ai_voice_url, ai_introduction_text, ai_card_design) FROM stdin;
3	2026-06-08 06:34:19.217	2026-06-08 06:34:19.217	\N	alok	ranjan	admin@itspricey.com	1234567890	$2b$10$DS1TI4k4Li68274Wg1kame.fbWhP.cXcXyEIT6pMEFWbPui3/9zhq	admin	approved	f	\N	\N	\N	\N	\N
4	2026-06-08 06:35:14.507	2026-06-08 06:35:14.507	\N	Alok	Ranjan	alokranjan0jan@gmail.com	7499828295	$2b$10$mxy/50wWFGLcZzPgucMcOeyoeiCS72bVvASXiAtVQalMCJxG/z1mq	builder	approved	f	\N	\N	\N	\N	\N
5	2026-06-08 06:38:36.728	2026-06-08 06:38:36.728	\N	super	admin	superadmin@itspricey.com	1234567890	$2b$10$JRhdauHeVRQv0BZ6gOTO0OnJXuS.mqvkIwFQxdVzNccZUtJBV02/q	super-admin	approved	f	\N	\N	\N	\N	\N
6	2026-06-09 00:53:22.239	2026-06-09 00:53:22.239	\N	Aman		aman@gmail.com	8795412712	$2b$10$M6DMPkk20ukKlMLAehZYIeJN/Gi31UtAB9IMms1DxLOyrjCYQv9fy	tenant	approved	f	\N	\N	\N	\N	\N
7	2026-06-09 03:36:38.701	2026-06-09 03:36:38.701	\N	faizan		faizan@gmail.com	8795412721	$2b$10$oxQtmefIRPxCXGD3S03kSOyz8Wa/HkbV0b0qwf/.4chL5KcfJlT/6	tenant	approved	f	\N	\N	\N	\N	\N
8	2026-06-09 06:00:24.229	2026-06-09 06:00:24.229	\N	Rikit	Gautam	ritik@gmail.com	9999999999	$2b$10$ADXZ/BpML/knx7AGRW6dnuhfOFKdPBqhD00.EOtzWXZC2xfQBARqG	tenant	approved	f	\N	\N	\N	\N	\N
9	2026-06-09 07:44:36.398	2026-06-09 07:44:36.398	\N	John	Doe	tenant@itspricey.com	123456789	$2b$10$YGtoQeMdEF/vkho9ftx7OO3eLtdUr7kpBs8QqVwlk6T4YscBcnmpS	tenant	approved	f	\N	\N	\N	\N	\N
10	2026-06-13 11:11:03.285989	2026-06-13 11:11:03.285989	\N	Alok	Ranjan	alok016jan@gmail.com	7499828295	$2b$10$y63SDBa8ntia0SQ.o/IojunYRJRkdaeJBb79uozxCHZceU.0J7lbq	property-owner	approved	f	\N	\N	\N	\N	\N
15	2026-06-15 09:35:55.697495	2026-06-15 09:35:55.697495	\N	Tazeen	Akhtar	tazeenakhtar032@gmail.com	9555326690	$2b$10$uHyvHFDMujPFLwC3te2uKuyhI0M2/Tdz7TFig2366dEtsExnT.TTC	buyer	approved	f	\N	\N	\N	\N	\N
16	2026-06-15 09:47:17.181284	2026-06-15 09:47:17.181284	\N	abc	xyz	abc032@gmail.com	8840407572	$2b$10$Qk1.Hc6iT1WF9XjuklQ6l.8Dm9vzhuyw.umxOPAOScIKb4xwkARvy	property-owner	approved	f	\N	\N	\N	\N	\N
17	2026-06-15 10:31:07.341111	2026-06-15 10:31:07.341111	\N	xyz	abc	xyz@gmail.com	9555884040	$2b$10$WMBCdpzJHzpAe2CxekWmCOI/tEPIp6kl8X6mvk3LNpLHXnFVQlDdq	dealer	approved	f	\N	\N	\N	\N	\N
18	2026-06-15 10:42:37.072946	2026-06-15 10:44:25.55295	\N	user	builder	user@gmail.com	9876896541	$2b$10$dI0NnNeAhfw3MCDFauGzMOCfqqywGsUyVk5euanXsrJveX9eiAurK	user	approved	f	\N	\N	\N	\N	\N
20	2026-06-15 11:06:04.967226	2026-06-15 11:06:04.967226	\N	riya		riya@gmail.com	9876543210	$2b$10$ftpwyNLE1T8QIgbeksCwMOvpp9ln.5RLpOk2EezWI9JzgdpA/HUMq	tenant	approved	f	\N	\N	\N	\N	\N
21	2026-06-22 09:19:38.957783	2026-06-22 09:19:38.957783	\N	Anil	Kumar	anils9692@gmail.com	8173062426	$2b$10$uPYfRJmA71Zaz/k3dRnrRuD1GPdZ09BCWar4W3QciFDMVQB4qeRMK	property-owner	approved	f	\N	\N	\N	\N	\N
23	2026-06-22 09:26:16.450829	2026-06-22 09:26:16.450829	\N	Pnkaj	Kumar	anilss9692@gmail.com	7686888888	$2b$10$vtoHHwqdQDs.dpfdDJMD0ugQ5xHK/T.kLfh88cpC86hj68L5mOZSm	buyer	approved	f	\N	\N	\N	\N	\N
25	2026-06-23 11:51:38.850984	2026-06-23 11:51:38.850984	\N	Mohd	Saqlain	saqlaintenant@gmail.com	6392888095	$2b$10$./xkHGIcFu20nbiDxeRl3eB9EAUt.Wqslg7L7n7f0ZjbmDIA0fs5O	tenant	approved	f	\N	\N	\N	\N	\N
28	2026-06-24 05:07:05.868889	2026-06-24 05:07:05.868889	\N	Unn	ttt	an9692@gmail.com	1111111111	$2b$10$.6wDKZ2Y9FtHzUp2I9ryMOWFLIzCvxpu/zoHB1dtgAJBJ6HL5ENqa	builder	approved	f	\N	\N	\N	\N	\N
36	2026-06-27 06:30:32.114753	2026-06-27 06:30:32.114753	\N	Mohd	Saqlain	a@gmail.com	6392888095	$2b$10$2b/FM1EFG2OYxgkHefN.xuihp20lL4j9sKVVpKEeyU0qdmX3HIChu	buyer	approved	f	\N	\N	\N	\N	\N
37	2026-06-29 05:30:30.656738	2026-06-29 05:30:30.656738	\N	io	io	io@gmail.com	8888888888	$2b$10$.oBDFPUcWLTTzsk2Si1vt.osjsWJVj2hdgggVjPmystpm8UUTy9ky	property-owner	approved	f	\N	\N	\N	\N	\N
38	2026-06-29 11:22:14.342825	2026-06-29 11:22:14.342825	\N	mohammad	ahmad	mohammad@gmail.com	1234567890	$2b$10$dgcZKl8snsT6w.Xd93x5/.MwTmXjD2v8Ym7uYUx3EgHhWJ4xmoxDe	buyer	approved	f	\N	\N	\N	\N	\N
31	2026-06-24 14:44:08.807167	2026-06-29 15:04:28.403009	\N	Mohd	Saqlain	saqlainbuilder@gmail.com	6392888095	$2b$10$gbDtKrWwgYB7nG9K/yPWWuZyPdxO0VDPvoOH0u7Yf5kq6VespnQKa	builder	approved	f	\N	\N	\N	\N	\N
30	2026-06-24 14:41:46.583304	2026-06-29 15:04:41.212072	\N	Mohd	Saqlain	saqlainagent@gmail.com	6392888095	$2b$10$67kGH.IqH/c5KRIMVyKtQeyMVVq.HIgIeKCpOrfqV77sxkCnyvezm	dealer	approved	f	\N	\N	\N	\N	\N
39	2026-06-30 03:53:43.213379	2026-06-30 03:53:43.213379	\N	agent	ag	agent@gmail.com	9999999999	$2b$10$Ye.tC4jJjNGEWFGfcRHZvOsAITWOimuitbmctoMSPEA/GV.wCkFnm	dealer	approved	f	\N	\N	\N	\N	\N
40	2026-06-30 16:04:23.18064	2026-06-30 16:04:23.18064	\N	test	test	test@gmail.com	7878787878	$2b$10$lbWmxsFJivIRev8ng3K8ZuK4K45aFaQWkWfrpJCmCje..aQMsTUbW	property-owner	approved	f	\N	\N	\N	\N	\N
26	2026-06-23 11:53:27.996895	2026-07-01 08:38:38.65287	\N	Mohd	Saqlain	saqlainowner@gmail.com	6392888095	$2b$10$1YddwmsZz4xpFi.lZCHkyeYSLvpJAdCChjH0E3AC9M404bWmZOmcy	property-owner	approved	f	\N	\N	\N	\N	\N
41	2026-07-01 13:09:33.040115	2026-07-01 13:09:33.040115	\N	ItsMe	Hi	Hi@gmail.com	8989898989	$2b$10$JnsrJ/Fc2ra87i9QfjgfIe/ObJU5lo7ohKRUulXdIw8r9mmEzjIS2	builder	approved	f	\N	\N	\N	\N	\N
42	2026-07-02 05:37:42.903017	2026-07-02 05:37:42.903017	\N	Builder	B	B@gmail.com	1234567890	$2b$10$dKg5xouWOLdZ9x2/c48JzOM7hdK.Bx8D.cDdFnYBRzzvjSlM45r06	builder	approved	f	\N	\N	\N	\N	\N
43	2026-07-04 05:38:09.807086	2026-07-04 05:38:09.807086	\N	Palak	Khanna	iifainstitute01@gmail.com	7499828295	$2b$10$leW5Bniq27M/JITQt4jwMe5gN2BBO8uQgpsxvdABg10MPRuPrPKjS	property-owner	approved	f	\N	\N	\N	\N	\N
44	2026-07-04 15:39:39.749556	2026-07-04 15:39:39.749556	\N	Raksha	Bhandari	raksha@gmail.com	7275525818	$2b$10$AMlbYcty3eAj7ldRcYqvx.AxwmFFNoEPtcw8eLwJe.1N7eeooM4Pu	property-owner	approved	f	\N	\N	\N	\N	\N
45	2026-07-08 12:47:45.622596	2026-07-08 12:47:45.622596	\N	priya	p	priya@gmail.com	6666666666	$2b$10$NAPjz5H63gXXkl1FdbtixOblr7tm4u/wL5EuaYdHvoBeLZLpAZI56	property-owner	approved	f	\N	\N	\N	\N	\N
46	2026-07-08 13:30:15.61623	2026-07-08 13:30:15.61623	\N	QWE	RT	A@GMAIL.COM	4545555555	$2b$10$TCmU8GeDi1T0GoTZayDeiexepK0x4nxBwhYSWNg5U6ImnS.IFob5G	property-owner	approved	f	\N	\N	\N	\N	\N
47	2026-07-09 06:33:21.974222	2026-07-09 06:33:21.974222	\N	ANUJ	SHUKLA	fairlinks.infraventure1111@gmail.com	7881111458	$2b$10$HOSJYqGzCw0hRotH2T8Gy.bSQZx4zD3B1WFTG5iPxqJcykEkgk74K	property-owner	approved	f	\N	\N	\N	\N	\N
49	2026-07-10 06:01:16.325945	2026-07-10 06:01:16.325945	\N	Buy	Buy	Buy@gmail.com	7777777777	$2b$10$p5x10HjKoAsZ9bdl.Zl3o.GeYmy5qQ9b7hgwfQFh6uTj1m/QT1f6y	buyer	approved	f	\N	\N	\N	\N	\N
50	2026-07-10 06:20:32.16047	2026-07-10 06:20:32.16047	\N	Own	Own	Own@gmail.com	0909090909	$2b$10$621M2tttVJwLGsM2uA/deuNPtqKkmS4VZqBRtTXF6sPM6Pmr3Rq3y	property-owner	approved	f	\N	\N	\N	\N	\N
51	2026-07-10 14:41:27.521913	2026-07-10 14:41:27.521913	\N	ost	O	o@gmail.com	8888877777	$2b$10$CYX2AIqDeZ48/K34L7Itme556Dl8lmBRoE/FborfM0R1BgyIuCfX.	property-owner	approved	f	\N	\N	\N	\N	\N
52	2026-07-11 08:01:14.48223	2026-07-11 08:01:14.48223	\N	ownerr	own	own@gmail.com	6565656565	$2b$10$IGfslc5KKtz57IUt0wqX7eaNMHjpfXUfUR0Vg200UgTJRLfXOqXke	property-owner	approved	f	\N	\N	\N	\N	\N
53	2026-07-13 14:26:42.034653	2026-07-13 14:26:42.034653	\N	agent	agent	mohammad-agent@gmail.com	1234567890	$2b$10$MQsirARGOmQaAyxTMbab1.qIrqgMYYb5qpAJMvrRUKGZ8oTKQkz7S	dealer	approved	f	\N	\N	\N	\N	\N
54	2026-07-14 07:40:06.187366	2026-07-14 07:40:06.187366	\N	Tarun	singh	Tarun@gmail.com	1111111110	$2b$10$FXio5fPmm7WX0gUym48h2eIEf5RW5UCK2qNlABlRXlDUlYxBdGZ32	property-owner	approved	f	\N	\N	\N	\N	\N
55	2026-07-14 10:39:19.132472	2026-07-14 10:39:19.132472	\N	mohammad	mohammad	mohammadowner@gmail.com	1234567890	$2b$10$KBSaVBJ5r6uHgMzm4e1lP.vupELZjCLYqJnwIru.XJ09JVs5.IH.y	property-owner	approved	f	\N	pg_dump: processing data for table "public.viewed_properties"
pg_dump: dumping contents of table "public.viewed_properties"
pg_dump: executing SEQUENCE SET ad_performance_id_seq
pg_dump: executing SEQUENCE SET agreements_id_seq
pg_dump: executing SEQUENCE SET amenities_id_seq
pg_dump: executing SEQUENCE SET badges_id_seq
pg_dump: executing SEQUENCE SET bookings_id_seq
\N	\N	\N	\N
56	2026-07-15 05:26:17.243932	2026-07-15 05:26:17.243932	\N	Sumit	Kumar	Sumit@gmail.com	1111111112	$2b$10$kUGaZuXqF0kwgDy9QCz9cOhxJAZ1FSaSk1rt7GdDXqhCv/5Zc82Qu	property-owner	approved	f	\N	\N	\N	\N	\N
57	2026-07-15 06:44:50.898075	2026-07-15 06:44:50.898075	\N	Buyer	Buy	Buys@gmail.com	0000000005	$2b$10$GLW.kJeQrcJBGHYXDh543O.Rb1iZTNIqRv3OCYsn0lCe.Ud9yWusu	buyer	approved	f	\N	\N	\N	\N	\N
58	2026-07-15 06:57:30.579569	2026-07-15 06:57:30.579569	\N	owner	mail	owner1234@gmail.com	9876543210	$2b$10$Rt2APeR1sPhvO6hVexbxe.OfSPUCNPMH9mgrb3f7Kmxm/dR.rTR4a	buyer	approved	f	\N	\N	\N	\N	\N
59	2026-07-15 07:06:48.05525	2026-07-15 07:06:48.05525	\N	sita	sharma	sitaowner@gmail.com	8765432190	$2b$10$rEgK5sFq0whBeH4jo9pQWe05jICxFy5f6cZNiOPeXBPPdwBr2TLvS	property-owner	approved	f	\N	\N	\N	\N	\N
\.


--
-- TOC entry 4197 (class 0 OID 37901)
-- Dependencies: 300
-- Data for Name: viewed_properties; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.viewed_properties (id, created_at, updated_at, deleted_at, user_id, property_id) FROM stdin;
4	2026-06-29 13:32:31.771595	2026-06-29 13:32:31.771595	\N	26	44
6	2026-07-04 06:14:50.786873	2026-07-04 06:14:50.786873	\N	43	47
7	2026-07-04 06:36:56.143273	2026-07-04 06:36:56.143273	\N	3	47
10	2026-07-04 15:53:18.93753	2026-07-04 15:53:18.93753	\N	44	47
11	2026-07-06 10:13:02.060513	2026-07-06 10:13:02.060513	\N	38	47
16	2026-07-08 13:57:52.26823	2026-07-08 13:57:52.26823	\N	3	58
17	2026-07-08 14:22:21.883666	2026-07-08 14:22:21.883666	\N	38	58
18	2026-07-08 14:28:32.575618	2026-07-08 14:28:32.575618	\N	26	58
19	2026-07-08 14:28:32.69446	2026-07-08 14:28:32.69446	\N	26	58
21	2026-07-09 07:07:44.498892	2026-07-09 07:07:44.498892	\N	47	61
22	2026-07-09 07:15:54.32743	2026-07-09 07:15:54.32743	\N	47	47
23	2026-07-09 08:22:12.231918	2026-07-09 08:22:12.231918	\N	38	61
25	2026-07-09 11:50:03.425459	2026-07-09 11:50:03.425459	\N	47	69
26	2026-07-10 06:45:30.549518	2026-07-10 06:45:30.549518	\N	26	69
27	2026-07-10 07:06:10.096164	2026-07-10 07:06:10.096164	\N	5	69
28	2026-07-10 09:20:19.673503	2026-07-10 09:20:19.673503	\N	26	74
29	2026-07-10 10:55:17.927474	2026-07-10 10:55:17.927474	\N	50	69
30	2026-07-10 11:10:44.522652	2026-07-10 11:10:44.522652	\N	3	69
31	2026-07-10 11:43:26.855276	2026-07-10 11:43:26.855276	\N	26	76
32	2026-07-10 12:52:43.098586	2026-07-10 12:52:43.098586	\N	38	69
33	2026-07-10 15:39:31.240026	2026-07-10 15:39:31.240026	\N	3	80
34	2026-07-12 12:25:46.57822	2026-07-12 12:25:46.57822	\N	3	81
35	2026-07-13 14:20:31.647886	2026-07-13 14:20:31.647886	\N	26	80
36	2026-07-14 08:11:53.027997	2026-07-14 08:11:53.027997	\N	53	83
37	2026-07-14 11:17:50.738754	2026-07-14 11:17:50.738754	\N	55	80
38	2026-07-14 11:18:18.382043	2026-07-14 11:18:18.382043	\N	55	61
39	2026-07-14 11:39:12.012785	2026-07-14 11:39:12.012785	\N	5	80
40	2026-07-14 13:03:14.161444	2026-07-14 13:03:14.161444	\N	38	82
41	2026-07-14 14:24:45.909929	2026-07-14 14:24:45.909929	\N	38	83
42	2026-07-15 07:57:24.959633	2026-07-15 07:57:24.959633	\N	5	84
43	2026-07-15 08:57:00.114396	2026-07-15 08:57:00.114396	\N	3	84
44	2026-07-15 10:23:30.036435	2026-07-15 10:23:30.036435	\N	3	76
\.


--
-- TOC entry 4251 (class 0 OID 0)
-- Dependencies: 220
-- Name: ad_performance_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.ad_performance_id_seq', 20, true);


--
-- TOC entry 4252 (class 0 OID 0)
-- Dependencies: 222
-- Name: agreements_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.agreements_id_seq', 7, true);


--
-- TOC entry 4253 (class 0 OID 0)
-- Dependencies: 224
-- Name: amenities_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.amenities_id_seq', 47, true);


--
-- TOC entry 4254 (class 0 OID 0)
-- Dependencies: 226
-- Name: badges_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.badges_id_seq', 9, true);


--
-- TOC entry 4255 (class 0 OID 0)
-- Dependencies: 228
-- Name: bookings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catpg_dump: executing SEQUENCE SET contacted_properties_id_seq
pg_dump: executing SEQUENCE SET expenses_id_seq
pg_dump: executing SEQUENCE SET facilities_id_seq
pg_dump: executing SEQUENCE SET faqs_id_seq
pg_dump: executing SEQUENCE SET fsl_bookings_id_seq
pg_dump: executing SEQUENCE SET homepage_sections_id_seq
pg_dump: executing SEQUENCE SET incomes_id_seq
pg_dump: executing SEQUENCE SET invest_config_id_seq
pg_dump: executing SEQUENCE SET invoices_id_seq
pg_dump: executing SEQUENCE SET job_applications_id_seq
pg_dump: executing SEQUENCE SET jobs_id_seq
pg_dump: executing SEQUENCE SET landing_page_featured_properties_id_seq
pg_dump: executing SEQUENCE SET listing_edits_id_seq
pg_dump: executing SEQUENCE SET listing_pricing_periods_id_seq
pg_dump: executing SEQUENCE SET listings_id_seq
pg_dump: executing SEQUENCE SET loan_inquiries_id_seq
pg_dump: executing SEQUENCE SET migrations_id_seq
pg_dump: executing SEQUENCE SET partner_quotes_id_seq
pg_dump: executing SEQUENCE SET payments_id_seq
pg_dump: executing SEQUENCE SET plan_requests_id_seq
alog.setval('public.bookings_id_seq', 2, true);


--
-- TOC entry 4256 (class 0 OID 0)
-- Dependencies: 230
-- Name: contacted_properties_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.contacted_properties_id_seq', 8, true);


--
-- TOC entry 4257 (class 0 OID 0)
-- Dependencies: 232
-- Name: expenses_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.expenses_id_seq', 10, true);


--
-- TOC entry 4258 (class 0 OID 0)
-- Dependencies: 234
-- Name: facilities_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.facilities_id_seq', 30, true);


--
-- TOC entry 4259 (class 0 OID 0)
-- Dependencies: 302
-- Name: faqs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.faqs_id_seq', 1, false);


--
-- TOC entry 4260 (class 0 OID 0)
-- Dependencies: 236
-- Name: fsl_bookings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.fsl_bookings_id_seq', 7, true);


--
-- TOC entry 4261 (class 0 OID 0)
-- Dependencies: 238
-- Name: homepage_sections_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.homepage_sections_id_seq', 20, true);


--
-- TOC entry 4262 (class 0 OID 0)
-- Dependencies: 240
-- Name: incomes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.incomes_id_seq', 10, true);


--
-- TOC entry 4263 (class 0 OID 0)
-- Dependencies: 242
-- Name: invest_config_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.invest_config_id_seq', 1, false);


--
-- TOC entry 4264 (class 0 OID 0)
-- Dependencies: 244
-- Name: invoices_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.invoices_id_seq', 6, true);


--
-- TOC entry 4265 (class 0 OID 0)
-- Dependencies: 246
-- Name: job_applications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.job_applications_id_seq', 2, true);


--
-- TOC entry 4266 (class 0 OID 0)
-- Dependencies: 248
-- Name: jobs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.jobs_id_seq', 6, true);


--
-- TOC entry 4267 (class 0 OID 0)
-- Dependencies: 250
-- Name: landing_page_featured_properties_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.landing_page_featured_properties_id_seq', 1, false);


--
-- TOC entry 4268 (class 0 OID 0)
-- Dependencies: 304
-- Name: listing_edits_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.listing_edits_id_seq', 1, false);


--
-- TOC entry 4269 (class 0 OID 0)
-- Dependencies: 252
-- Name: listing_pricing_periods_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.listing_pricing_periods_id_seq', 103, true);


--
-- TOC entry 4270 (class 0 OID 0)
-- Dependencies: 254
-- Name: listings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.listings_id_seq', 78, true);


--
-- TOC entry 4271 (class 0 OID 0)
-- Dependencies: 256
-- Name: loan_inquiries_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.loan_inquiries_id_seq', 3, true);


--
-- TOC entry 4272 (class 0 OID 0)
-- Dependencies: 258
-- Name: migrations_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.migrations_id_seq', 21, true);


--
-- TOC entry 4273 (class 0 OID 0)
-- Dependencies: 260
-- Name: partner_quotes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.partner_quotes_id_seq', 4, true);


--
-- TOC entry 4274 (class 0 OID 0)
-- Dependencies: 262
-- Name: payments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.payments_id_seq', 1, true);


--
-- TOC entry 4275 (class 0 OID 0)
-- Dependencies: 264
-- Name: plan_requests_id_seq; Type: SEQUENCE SET; Schema: public; Owner: pg_dump: executing SEQUENCE SET plans_id_seq
pg_dump: executing SEQUENCE SET properties_id_seq
pg_dump: executing SEQUENCE SET property_categories_id_seq
pg_dump: executing SEQUENCE SET property_document_types_id_seq
pg_dump: executing SEQUENCE SET recent_searches_id_seq
pg_dump: executing SEQUENCE SET referrals_id_seq
pg_dump: executing SEQUENCE SET section_property_assignments_id_seq
pg_dump: executing SEQUENCE SET shortlists_id_seq
pg_dump: executing SEQUENCE SET space_attribute_values_id_seq
pg_dump: executing SEQUENCE SET space_attributes_id_seq
pg_dump: executing SEQUENCE SET space_images_id_seq
pg_dump: executing SEQUENCE SET space_types_id_seq
pg_dump: executing SEQUENCE SET spaces_id_seq
pg_dump: executing SEQUENCE SET subscriptions_id_seq
pg_dump: executing SEQUENCE SET tenant_details_id_seq
pg_dump: executing SEQUENCE SET users_id_seq
pg_dump: executing SEQUENCE SET viewed_properties_id_seq
pg_dump: creating CONSTRAINT "public.property_category_document_types PK_010d615aa2e6bbc735f36984f82"
pg_dump: creating CONSTRAINT "public.agreements PK_01532f6c999d44c776e3d1fa4c8"
-
--

SELECT pg_catalog.setval('public.plan_requests_id_seq', 4, true);


--
-- TOC entry 4276 (class 0 OID 0)
-- Dependencies: 266
-- Name: plans_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.plans_id_seq', 6, true);


--
-- TOC entry 4277 (class 0 OID 0)
-- Dependencies: 268
-- Name: properties_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.properties_id_seq', 84, true);


--
-- TOC entry 4278 (class 0 OID 0)
-- Dependencies: 270
-- Name: property_categories_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.property_categories_id_seq', 19, true);


--
-- TOC entry 4279 (class 0 OID 0)
-- Dependencies: 273
-- Name: property_document_types_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.property_document_types_id_seq', 5, true);


--
-- TOC entry 4280 (class 0 OID 0)
-- Dependencies: 275
-- Name: recent_searches_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.recent_searches_id_seq', 19, true);


--
-- TOC entry 4281 (class 0 OID 0)
-- Dependencies: 277
-- Name: referrals_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.referrals_id_seq', 1, false);


--
-- TOC entry 4282 (class 0 OID 0)
-- Dependencies: 279
-- Name: section_property_assignments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.section_property_assignments_id_seq', 248, true);


--
-- TOC entry 4283 (class 0 OID 0)
-- Dependencies: 281
-- Name: shortlists_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.shortlists_id_seq', 1, true);


--
-- TOC entry 4284 (class 0 OID 0)
-- Dependencies: 284
-- Name: space_attribute_values_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.space_attribute_values_id_seq', 472, true);


--
-- TOC entry 4285 (class 0 OID 0)
-- Dependencies: 286
-- Name: space_attributes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.space_attributes_id_seq', 59, true);


--
-- TOC entry 4286 (class 0 OID 0)
-- Dependencies: 289
-- Name: space_images_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.space_images_id_seq', 289, true);


--
-- TOC entry 4287 (class 0 OID 0)
-- Dependencies: 291
-- Name: space_types_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.space_types_id_seq', 11, true);


--
-- TOC entry 4288 (class 0 OID 0)
-- Dependencies: 293
-- Name: spaces_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.spaces_id_seq', 73, true);


--
-- TOC entry 4289 (class 0 OID 0)
-- Dependencies: 295
-- Name: subscriptions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.subscriptions_id_seq', 29, true);


--
-- TOC entry 4290 (class 0 OID 0)
-- Dependencies: 297
-- Name: tenant_details_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tenant_details_id_seq', 3, true);


--
-- TOC entry 4291 (class 0 OID 0)
-- Dependencies: 299
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.users_id_seq', 59, true);


--
-- TOC entry 4292 (class 0 OID 0)
-- Dependencies: 301
-- Name: viewed_properties_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.viewed_properties_id_seq', 44, true);


--
-- TOC entry 3864 (class 2606 OID 37954)
-- Name: property_category_document_types PK_010d615aa2e6bbc735f36984f82; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_category_document_types
    ADD CONSTRAINT "PK_010d615aa2e6bbc735f36984f82" PRIMARY KEY (property_category_id, property_document_type_id);


--
-- TOC entry 3785 (class 2606 OID 37956)
-- Name: agreements PK_01532f6c999d44c776e3d1fa4c8; Type: CONSTRAINT; Schema: public; Owner: pg_dump: creating CONSTRAINT "public.property_document_types PK_0a89af5002b53f9b5eb15bd19aa"
pg_dump: creating CONSTRAINT "public.listing_edits PK_0bee96c27e7867b2e225ca7bf6e"
pg_dump: creating CONSTRAINT "public.ad_performance PK_13cae65b6147d0904ce5ad1055e"
pg_dump: creating CONSTRAINT "public.payments PK_197ab7af18c93fbb0c9b28b4a59"
pg_dump: creating CONSTRAINT "public.listing_pricing_periods PK_23b0a21cab29f5a65e25e7165ba"
pg_dump: creating CONSTRAINT "public.properties PK_2d83bfa0b9fcd45dee1785af44d"
pg_dump: creating CONSTRAINT "public.faqs PK_2ddf4f2c910f8e8fa2663a67bf0"
pg_dump: creating CONSTRAINT "public.facilities PK_2e6c685b2e1195e6d6394a22bc7"
pg_dump: creating CONSTRAINT "public.loan_inquiries PK_48431f071038b928a9f6622da53"
pg_dump: creating CONSTRAINT "public.listings PK_520ecac6c99ec90bcf5a603cdcb"
pg_dump: creating CONSTRAINT "public.space_attribute_values PK_57832712751f422bbdc33a252fe"
pg_dump: creating CONSTRAINT "public.contacted_properties PK_5c27c9bf57c66b1e33442896f91"
pg_dump: creating CONSTRAINT "public.invoices PK_668cef7c22a427fd822cc1be3ce"
pg_dump: creating CONSTRAINT "public.space_facilities PK_66dc9909990027c28fce8ea5c65"
pg_dump: creating CONSTRAINT "public.homepage_sections PK_80efd4c6dd84d3710d298fbde61"
pg_dump: creating CONSTRAINT "public.landing_page_featured_properties PK_86eb00ac2cf84bb24c193efd98a"
-
--

ALTER TABLE ONLY public.agreements
    ADD CONSTRAINT "PK_01532f6c999d44c776e3d1fa4c8" PRIMARY KEY (id);


--
-- TOC entry 3866 (class 2606 OID 37958)
-- Name: property_document_types PK_0a89af5002b53f9b5eb15bd19aa; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_document_types
    ADD CONSTRAINT "PK_0a89af5002b53f9b5eb15bd19aa" PRIMARY KEY (id);


--
-- TOC entry 3918 (class 2606 OID 57359)
-- Name: listing_edits PK_0bee96c27e7867b2e225ca7bf6e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_edits
    ADD CONSTRAINT "PK_0bee96c27e7867b2e225ca7bf6e" PRIMARY KEY (id);


--
-- TOC entry 3782 (class 2606 OID 37960)
-- Name: ad_performance PK_13cae65b6147d0904ce5ad1055e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ad_performance
    ADD CONSTRAINT "PK_13cae65b6147d0904ce5ad1055e" PRIMARY KEY (id);


--
-- TOC entry 3840 (class 2606 OID 37962)
-- Name: payments PK_197ab7af18c93fbb0c9b28b4a59; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT "PK_197ab7af18c93fbb0c9b28b4a59" PRIMARY KEY (id);


--
-- TOC entry 3825 (class 2606 OID 37964)
-- Name: listing_pricing_periods PK_23b0a21cab29f5a65e25e7165ba; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_pricing_periods
    ADD CONSTRAINT "PK_23b0a21cab29f5a65e25e7165ba" PRIMARY KEY (id);


--
-- TOC entry 3858 (class 2606 OID 37966)
-- Name: properties PK_2d83bfa0b9fcd45dee1785af44d; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.properties
    ADD CONSTRAINT "PK_2d83bfa0b9fcd45dee1785af44d" PRIMARY KEY (id);


--
-- TOC entry 3915 (class 2606 OID 40975)
-- Name: faqs PK_2ddf4f2c910f8e8fa2663a67bf0; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.faqs
    ADD CONSTRAINT "PK_2ddf4f2c910f8e8fa2663a67bf0" PRIMARY KEY (id);


--
-- TOC entry 3798 (class 2606 OID 37968)
-- Name: facilities PK_2e6c685b2e1195e6d6394a22bc7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facilities
    ADD CONSTRAINT "PK_2e6c685b2e1195e6d6394a22bc7" PRIMARY KEY (id);


--
-- TOC entry 3831 (class 2606 OID 37970)
-- Name: loan_inquiries PK_48431f071038b928a9f6622da53; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.loan_inquiries
    ADD CONSTRAINT "PK_48431f071038b928a9f6622da53" PRIMARY KEY (id);


--
-- TOC entry 3829 (class 2606 OID 37972)
-- Name: listings PK_520ecac6c99ec90bcf5a603cdcb; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listings
    ADD CONSTRAINT "PK_520ecac6c99ec90bcf5a603cdcb" PRIMARY KEY (id);


--
-- TOC entry 3886 (class 2606 OID 37974)
-- Name: space_attribute_values PK_57832712751f422bbdc33a252fe; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_attribute_values
    ADD CONSTRAINT "PK_57832712751f422bbdc33a252fe" PRIMARY KEY (id);


--
-- TOC entry 3794 (class 2606 OID 37976)
-- Name: contacted_properties PK_5c27c9bf57c66b1e33442896f91; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contacted_properties
    ADD CONSTRAINT "PK_5c27c9bf57c66b1e33442896f91" PRIMARY KEY (id);


--
-- TOC entry 3814 (class 2606 OID 37978)
-- Name: invoices PK_668cef7c22a427fd822cc1be3ce; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invoices
    ADD CONSTRAINT "PK_668cef7c22a427fd822cc1be3ce" PRIMARY KEY (id);


--
-- TOC entry 3892 (class 2606 OID 37980)
-- Name: space_facilities PK_66dc9909990027c28fce8ea5c65; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_facilities
    ADD CONSTRAINT "PK_66dc9909990027c28fce8ea5c65" PRIMARY KEY (space_id, facility_id);


--
-- TOC entry 3803 (class 2606 OID 37982)
-- Name: homepage_sections PK_80efd4c6dd84d3710d298fbde61; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.homepage_sections
    ADD CONSTRAINT "PK_80efd4c6dd84d3710d298fbde61" PRIMARY KEY (id);


--
-- TOC entry 3823 (class 2606 OID 37984)
-- Name: landing_page_featured_properties PK_86eb0pg_dump: creating CONSTRAINT "public.migrations PK_8c82d7f526340ab734260ea46be"
pg_dump: creating CONSTRAINT "public.expenses PK_94c3ceb17e3140abc9282c20610"
pg_dump: creating CONSTRAINT "public.space_amenities PK_97c5c2192ed093c09bad2df66cd"
pg_dump: creating CONSTRAINT "public.viewed_properties PK_9c49261fe66868ce4a84390fdc3"
pg_dump: creating CONSTRAINT "public.users PK_a3ffb1c0c8416b9fc6f907b7433"
pg_dump: creating CONSTRAINT "public.subscriptions PK_a87248d73155605cf782be9ee5e"
pg_dump: creating CONSTRAINT "public.fsl_bookings PK_ac7b7f5351a6de359cb1a7b3400"
pg_dump: creating CONSTRAINT "public.partner_quotes PK_bccf8c2fb1abd60ce092f655854"
pg_dump: creating CONSTRAINT "public.recent_searches PK_be062c120d505d479cb3113f1cc"
pg_dump: creating CONSTRAINT "public.bookings PK_bee6805982cc1e248e94ce94957"
pg_dump: creating CONSTRAINT "public.amenities PK_c0777308847b3556086f2fb233e"
pg_dump: creating CONSTRAINT "public.tenant_details PK_cccea00ca09a9ceb912609cbc9d"
pg_dump: creating CONSTRAINT "public.shortlists PK_cef7d8cee850bbdd9205a9dcd46"
pg_dump: creating CONSTRAINT "public.incomes PK_d737b3d0314c1f0da5461a55e5e"
pg_dump: creating CONSTRAINT "public.spaces PK_dbe542974aca57afcb60709d4c8"
pg_dump: creating CONSTRAINT "public.space_types PK_dd992465a5fed9ab079194bc04d"
0ac2cf84bb24c193efd98a; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.landing_page_featured_properties
    ADD CONSTRAINT "PK_86eb00ac2cf84bb24c193efd98a" PRIMARY KEY (id);


--
-- TOC entry 3833 (class 2606 OID 37986)
-- Name: migrations PK_8c82d7f526340ab734260ea46be; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.migrations
    ADD CONSTRAINT "PK_8c82d7f526340ab734260ea46be" PRIMARY KEY (id);


--
-- TOC entry 3796 (class 2606 OID 37988)
-- Name: expenses PK_94c3ceb17e3140abc9282c20610; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.expenses
    ADD CONSTRAINT "PK_94c3ceb17e3140abc9282c20610" PRIMARY KEY (id);


--
-- TOC entry 3884 (class 2606 OID 37990)
-- Name: space_amenities PK_97c5c2192ed093c09bad2df66cd; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_amenities
    ADD CONSTRAINT "PK_97c5c2192ed093c09bad2df66cd" PRIMARY KEY (space_id, amenity_id);


--
-- TOC entry 3913 (class 2606 OID 37992)
-- Name: viewed_properties PK_9c49261fe66868ce4a84390fdc3; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.viewed_properties
    ADD CONSTRAINT "PK_9c49261fe66868ce4a84390fdc3" PRIMARY KEY (id);


--
-- TOC entry 3909 (class 2606 OID 37994)
-- Name: users PK_a3ffb1c0c8416b9fc6f907b7433; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT "PK_a3ffb1c0c8416b9fc6f907b7433" PRIMARY KEY (id);


--
-- TOC entry 3901 (class 2606 OID 37996)
-- Name: subscriptions PK_a87248d73155605cf782be9ee5e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subscriptions
    ADD CONSTRAINT "PK_a87248d73155605cf782be9ee5e" PRIMARY KEY (id);


--
-- TOC entry 3801 (class 2606 OID 37998)
-- Name: fsl_bookings PK_ac7b7f5351a6de359cb1a7b3400; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fsl_bookings
    ADD CONSTRAINT "PK_ac7b7f5351a6de359cb1a7b3400" PRIMARY KEY (id);


--
-- TOC entry 3837 (class 2606 OID 38000)
-- Name: partner_quotes PK_bccf8c2fb1abd60ce092f655854; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partner_quotes
    ADD CONSTRAINT "PK_bccf8c2fb1abd60ce092f655854" PRIMARY KEY (id);


--
-- TOC entry 3868 (class 2606 OID 38002)
-- Name: recent_searches PK_be062c120d505d479cb3113f1cc; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recent_searches
    ADD CONSTRAINT "PK_be062c120d505d479cb3113f1cc" PRIMARY KEY (id);


--
-- TOC entry 3792 (class 2606 OID 38004)
-- Name: bookings PK_bee6805982cc1e248e94ce94957; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT "PK_bee6805982cc1e248e94ce94957" PRIMARY KEY (id);


--
-- TOC entry 3787 (class 2606 OID 38006)
-- Name: amenities PK_c0777308847b3556086f2fb233e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.amenities
    ADD CONSTRAINT "PK_c0777308847b3556086f2fb233e" PRIMARY KEY (id);


--
-- TOC entry 3905 (class 2606 OID 38008)
-- Name: tenant_details PK_cccea00ca09a9ceb912609cbc9d; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tenant_details
    ADD CONSTRAINT "PK_cccea00ca09a9ceb912609cbc9d" PRIMARY KEY (id);


--
-- TOC entry 3880 (class 2606 OID 38010)
-- Name: shortlists PK_cef7d8cee850bbdd9205a9dcd46; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shortlists
    ADD CONSTRAINT "PK_cef7d8cee850bbdd9205a9dcd46" PRIMARY KEY (id);


--
-- TOC entry 3807 (class 2606 OID 38012)
-- Name: incomes PK_d737b3d0314c1f0da5461a55e5e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.incomes
    ADD CONSTRAINT "PK_d737b3d0314c1f0da5461a55e5e" PRIMARY KEY (id);


--
-- TOC entry 3898 (class 2606 OID 38014)
-- Name: spaces PK_dbe542974aca57afcb60709d4c8; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.spaces
    ADD CONSTRAINT "PK_dbe542974aca57afcb60709d4c8" PRIMARY KEY (id);


--
-- TOC entry 3896 (class 2606 OID 38016)
-- Name: space_types PK_dd992465a5fed9ab079194bc04d; Type:pg_dump: creating CONSTRAINT "public.space_attributes PK_de200dca621f4412f5e8623d55f"
pg_dump: creating CONSTRAINT "public.space_images PK_de373fe7e75645d9f194b4be810"
pg_dump: creating CONSTRAINT "public.property_categories PK_e2e81290f4e7323c6980e46ab6e"
pg_dump: creating CONSTRAINT "public.section_property_assignments PK_ee9506db8a381f11a2d2d4d19bd"
pg_dump: creating CONSTRAINT "public.invest_config PK_invest_config"
pg_dump: creating CONSTRAINT "public.tenant_details REL_cff65b57dc8096af216697f2b7"
pg_dump: creating CONSTRAINT "public.listing_edits REL_f1f0a6ca53dd7a5ffed4b2deb7"
pg_dump: creating CONSTRAINT "public.users UQ_97672ac88f789774dd47f7c8be3"
pg_dump: creating CONSTRAINT "public.homepage_sections UQ_cd2321f5978fdf8b19cdacae0a8"
pg_dump: creating CONSTRAINT "public.invest_config UQ_invest_config_key"
pg_dump: creating CONSTRAINT "public.plans UQ_plans_name"
pg_dump: creating CONSTRAINT "public.plans UQ_plans_slug"
pg_dump: creating CONSTRAINT "public.subscriptions UQ_subscriptions_user_id"
pg_dump: creating CONSTRAINT "public.badges badges_pkey"
pg_dump: creating CONSTRAINT "public.job_applications job_applications_pkey"
pg_dump: creating CONSTRAINT "public.jobs jobs_pkey"
pg_dump: creating CONSTRAINT "public.plan_requests plan_requests_pkey"
 CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_types
    ADD CONSTRAINT "PK_dd992465a5fed9ab079194bc04d" PRIMARY KEY (id);


--
-- TOC entry 3888 (class 2606 OID 38018)
-- Name: space_attributes PK_de200dca621f4412f5e8623d55f; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_attributes
    ADD CONSTRAINT "PK_de200dca621f4412f5e8623d55f" PRIMARY KEY (id);


--
-- TOC entry 3894 (class 2606 OID 38020)
-- Name: space_images PK_de373fe7e75645d9f194b4be810; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_images
    ADD CONSTRAINT "PK_de373fe7e75645d9f194b4be810" PRIMARY KEY (id);


--
-- TOC entry 3860 (class 2606 OID 38022)
-- Name: property_categories PK_e2e81290f4e7323c6980e46ab6e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_categories
    ADD CONSTRAINT "PK_e2e81290f4e7323c6980e46ab6e" PRIMARY KEY (id);


--
-- TOC entry 3877 (class 2606 OID 38024)
-- Name: section_property_assignments PK_ee9506db8a381f11a2d2d4d19bd; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.section_property_assignments
    ADD CONSTRAINT "PK_ee9506db8a381f11a2d2d4d19bd" PRIMARY KEY (id);


--
-- TOC entry 3809 (class 2606 OID 38026)
-- Name: invest_config PK_invest_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invest_config
    ADD CONSTRAINT "PK_invest_config" PRIMARY KEY (id);


--
-- TOC entry 3907 (class 2606 OID 38028)
-- Name: tenant_details REL_cff65b57dc8096af216697f2b7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tenant_details
    ADD CONSTRAINT "REL_cff65b57dc8096af216697f2b7" UNIQUE (user_id);


--
-- TOC entry 3920 (class 2606 OID 57361)
-- Name: listing_edits REL_f1f0a6ca53dd7a5ffed4b2deb7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_edits
    ADD CONSTRAINT "REL_f1f0a6ca53dd7a5ffed4b2deb7" UNIQUE (listing_id);


--
-- TOC entry 3911 (class 2606 OID 38030)
-- Name: users UQ_97672ac88f789774dd47f7c8be3; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT "UQ_97672ac88f789774dd47f7c8be3" UNIQUE (email);


--
-- TOC entry 3805 (class 2606 OID 38032)
-- Name: homepage_sections UQ_cd2321f5978fdf8b19cdacae0a8; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.homepage_sections
    ADD CONSTRAINT "UQ_cd2321f5978fdf8b19cdacae0a8" UNIQUE (type);


--
-- TOC entry 3811 (class 2606 OID 38034)
-- Name: invest_config UQ_invest_config_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invest_config
    ADD CONSTRAINT "UQ_invest_config_key" UNIQUE (key);


--
-- TOC entry 3846 (class 2606 OID 38036)
-- Name: plans UQ_plans_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plans
    ADD CONSTRAINT "UQ_plans_name" UNIQUE (name);


--
-- TOC entry 3848 (class 2606 OID 38038)
-- Name: plans UQ_plans_slug; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plans
    ADD CONSTRAINT "UQ_plans_slug" UNIQUE (slug);


--
-- TOC entry 3903 (class 2606 OID 38040)
-- Name: subscriptions UQ_subscriptions_user_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.subscriptions
    ADD CONSTRAINT "UQ_subscriptions_user_id" UNIQUE (user_id);


--
-- TOC entry 3789 (class 2606 OID 38042)
-- Name: badges badges_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.badges
    ADD CONSTRAINT badges_pkey PRIMARY KEY (id);


--
-- TOC entry 3817 (class 2606 OID 38044)
-- Name: job_applications job_applications_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.job_applications
    ADD CONSTRAINT job_applications_pkey PRIMARY KEY (id);


--
-- TOC entry 3819 (class 2606 OID 38046)
-- Name: jobs jobs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jobs
    ADD CONSTRAINT jobs_pkey PRIMARY KEY (id);


--
-- TOC entry 3844 (class 2606 OID 38048)
-- Name: plan_requests plan_requests_pkey; Type: CONSTRAINT; Schema:pg_dump: creating CONSTRAINT "public.plans plans_pkey"
pg_dump: creating CONSTRAINT "public.referrals referrals_pkey"
pg_dump: creating INDEX "public.IDX_068c00f8f761bd34c963e968ad"
pg_dump: creating INDEX "public.IDX_0e67cc4e2020b893e703a24dae"
pg_dump: creating INDEX "public.IDX_1dc4ea19265cfb3bad70d37a70"
pg_dump: creating INDEX "public.IDX_29df355eba5e9794dd30a27078"
pg_dump: creating INDEX "public.IDX_2f2d5f25a87c7f6a6ab3e5f4dc"
pg_dump: creating INDEX "public.IDX_37669c562a2525929927d9d691"
pg_dump: creating INDEX "public.IDX_379b4ca7829c7f39108210523f"
pg_dump: creating INDEX "public.IDX_44e763a3efe6272dd3fa435c8e"
pg_dump: creating INDEX "public.IDX_4cc3365ea0d784b471c6cdb21e"
pg_dump: creating INDEX "public.IDX_5045e0830b933a6796f6963198"
pg_dump: creating INDEX "public.IDX_547c9456eb1f191b8487901d1f"
pg_dump: creating INDEX "public.IDX_737549163bc9d5bdf2c0f2a20c"
pg_dump: creating INDEX "public.IDX_73f0375dff0d229bc8c239fdcf"
pg_dump: creating INDEX "public.IDX_74beca274bc860a306fefccb7a"
pg_dump: creating INDEX "public.IDX_84347f9cfac443270f7d8f0d93"
pg_dump: creating INDEX "public.IDX_8aaa54db3d9827cba0999b7fb2"
 public; Owner: -
--

ALTER TABLE ONLY public.plan_requests
    ADD CONSTRAINT plan_requests_pkey PRIMARY KEY (id);


--
-- TOC entry 3850 (class 2606 OID 38050)
-- Name: plans plans_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plans
    ADD CONSTRAINT plans_pkey PRIMARY KEY (id);


--
-- TOC entry 3873 (class 2606 OID 38052)
-- Name: referrals referrals_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.referrals
    ADD CONSTRAINT referrals_pkey PRIMARY KEY (id);


--
-- TOC entry 3799 (class 1259 OID 38053)
-- Name: IDX_068c00f8f761bd34c963e968ad; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_068c00f8f761bd34c963e968ad" ON public.fsl_bookings USING btree (user_id);


--
-- TOC entry 3869 (class 1259 OID 38054)
-- Name: IDX_0e67cc4e2020b893e703a24dae; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_0e67cc4e2020b893e703a24dae" ON public.referrals USING btree (referrer_phone);


--
-- TOC entry 3889 (class 1259 OID 38055)
-- Name: IDX_1dc4ea19265cfb3bad70d37a70; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_1dc4ea19265cfb3bad70d37a70" ON public.space_facilities USING btree (space_id);


--
-- TOC entry 3851 (class 1259 OID 38056)
-- Name: IDX_29df355eba5e9794dd30a27078; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_29df355eba5e9794dd30a27078" ON public.properties USING btree (is_verified);


--
-- TOC entry 3815 (class 1259 OID 38057)
-- Name: IDX_2f2d5f25a87c7f6a6ab3e5f4dc; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_2f2d5f25a87c7f6a6ab3e5f4dc" ON public.job_applications USING btree (status);


--
-- TOC entry 3812 (class 1259 OID 38058)
-- Name: IDX_37669c562a2525929927d9d691; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX "IDX_37669c562a2525929927d9d691" ON public.invoices USING btree (invoice_no);


--
-- TOC entry 3870 (class 1259 OID 38059)
-- Name: IDX_379b4ca7829c7f39108210523f; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_379b4ca7829c7f39108210523f" ON public.referrals USING btree (friend_phone);


--
-- TOC entry 3783 (class 1259 OID 38060)
-- Name: IDX_44e763a3efe6272dd3fa435c8e; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX "IDX_44e763a3efe6272dd3fa435c8e" ON public.agreements USING btree (agreement_no);


--
-- TOC entry 3820 (class 1259 OID 38061)
-- Name: IDX_4cc3365ea0d784b471c6cdb21e; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_4cc3365ea0d784b471c6cdb21e" ON public.landing_page_featured_properties USING btree (section_key);


--
-- TOC entry 3874 (class 1259 OID 38062)
-- Name: IDX_5045e0830b933a6796f6963198; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_5045e0830b933a6796f6963198" ON public.section_property_assignments USING btree (section_id);


--
-- TOC entry 3826 (class 1259 OID 38063)
-- Name: IDX_547c9456eb1f191b8487901d1f; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_547c9456eb1f191b8487901d1f" ON public.listings USING btree (approval_status);


--
-- TOC entry 3878 (class 1259 OID 38064)
-- Name: IDX_737549163bc9d5bdf2c0f2a20c; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_737549163bc9d5bdf2c0f2a20c" ON public.shortlists USING btree (buyer_id);


--
-- TOC entry 3881 (class 1259 OID 38065)
-- Name: IDX_73f0375dff0d229bc8c239fdcf; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_73f0375dff0d229bc8c239fdcf" ON public.space_amenities USING btree (space_id);


--
-- TOC entry 3834 (class 1259 OID 38066)
-- Name: IDX_74beca274bc860a306fefccb7a; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_74beca274bc860a306fefccb7a" ON public.partner_quotes USING btree (status);


--
-- TOC entry 3827 (class 1259 OID 38067)
-- Name: IDX_84347f9cfac443270f7d8f0d93; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_84347f9cfac443270f7d8f0d93" ON public.listings USING btree (plan_id);


--
-- TOC entry 3838 (class 1259 OID 38068)
-- Name: IDX_8aaa54db3d9827cba0999b7fb2; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX "IDX_8aaa54db3d9827cba099pg_dump: creating INDEX "public.IDX_9325f07ed515cc41d037690797"
pg_dump: creating INDEX "public.IDX_a0ede22e4dd3fae97b312ad140"
pg_dump: creating INDEX "public.IDX_a88676c7070820e2a9b1beccea"
pg_dump: creating INDEX "public.IDX_aaad1f1a0a66a307c3fb02e519"
pg_dump: creating INDEX "public.IDX_b2beb2737efb8e8c618705341d"
pg_dump: creating INDEX "public.IDX_be9fcfa5e61ae344470d77972f"
pg_dump: creating INDEX "public.IDX_c179e8739d913b10ffc49dd1c1"
pg_dump: creating INDEX "public.IDX_c2ea4262719c2cb9378e9a697d"
pg_dump: creating INDEX "public.IDX_c7aea7f222acdb48e3422361f8"
pg_dump: creating INDEX "public.IDX_cb805657bf9d974863e3b80537"
pg_dump: creating INDEX "public.IDX_d0a95ef8a28188364c546eb65c"
pg_dump: creating INDEX "public.IDX_d4c7ca59135e39ed78710af75b"
pg_dump: creating INDEX "public.IDX_d54538902757fb21be9d18d29d"
pg_dump: creating INDEX "public.IDX_df2b9a6c0d3ccdd2efaaffe0e0"
pg_dump: creating INDEX "public.IDX_e0c7c1c9988c7c4f37368536dc"
pg_dump: creating INDEX "public.IDX_e1fdb875fdfdf44d9d180b2eb8"
pg_dump: creating INDEX "public.IDX_f1f0a6ca53dd7a5ffed4b2deb7"
pg_dump: creating INDEX "public.IDX_f34c62d07a5c714f02eafbbd66"
9b7fb2" ON public.payments USING btree (payment_no);


--
-- TOC entry 3835 (class 1259 OID 38069)
-- Name: IDX_9325f07ed515cc41d037690797; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_9325f07ed515cc41d037690797" ON public.partner_quotes USING btree (phone);


--
-- TOC entry 3875 (class 1259 OID 38070)
-- Name: IDX_a0ede22e4dd3fae97b312ad140; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_a0ede22e4dd3fae97b312ad140" ON public.section_property_assignments USING btree (listing_id);


--
-- TOC entry 3890 (class 1259 OID 38071)
-- Name: IDX_a88676c7070820e2a9b1beccea; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_a88676c7070820e2a9b1beccea" ON public.space_facilities USING btree (facility_id);


--
-- TOC entry 3852 (class 1259 OID 38072)
-- Name: IDX_aaad1f1a0a66a307c3fb02e519; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_aaad1f1a0a66a307c3fb02e519" ON public.properties USING btree (state);


--
-- TOC entry 3841 (class 1259 OID 38073)
-- Name: IDX_b2beb2737efb8e8c618705341d; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_b2beb2737efb8e8c618705341d" ON public.plan_requests USING btree (user_id);


--
-- TOC entry 3790 (class 1259 OID 38074)
-- Name: IDX_be9fcfa5e61ae344470d77972f; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX "IDX_be9fcfa5e61ae344470d77972f" ON public.bookings USING btree (booking_no);


--
-- TOC entry 3853 (class 1259 OID 38075)
-- Name: IDX_c179e8739d913b10ffc49dd1c1; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_c179e8739d913b10ffc49dd1c1" ON public.properties USING btree (property_category_id);


--
-- TOC entry 3871 (class 1259 OID 38076)
-- Name: IDX_c2ea4262719c2cb9378e9a697d; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_c2ea4262719c2cb9378e9a697d" ON public.referrals USING btree (status);


--
-- TOC entry 3854 (class 1259 OID 38077)
-- Name: IDX_c7aea7f222acdb48e3422361f8; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_c7aea7f222acdb48e3422361f8" ON public.properties USING btree (city);


--
-- TOC entry 3855 (class 1259 OID 38078)
-- Name: IDX_cb805657bf9d974863e3b80537; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_cb805657bf9d974863e3b80537" ON public.properties USING btree (is_listed);


--
-- TOC entry 3899 (class 1259 OID 38079)
-- Name: IDX_d0a95ef8a28188364c546eb65c; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_d0a95ef8a28188364c546eb65c" ON public.subscriptions USING btree (user_id);


--
-- TOC entry 3856 (class 1259 OID 38080)
-- Name: IDX_d4c7ca59135e39ed78710af75b; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_d4c7ca59135e39ed78710af75b" ON public.properties USING btree (country);


--
-- TOC entry 3780 (class 1259 OID 38081)
-- Name: IDX_d54538902757fb21be9d18d29d; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_d54538902757fb21be9d18d29d" ON public.ad_performance USING btree (user_id);


--
-- TOC entry 3882 (class 1259 OID 38082)
-- Name: IDX_df2b9a6c0d3ccdd2efaaffe0e0; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_df2b9a6c0d3ccdd2efaaffe0e0" ON public.space_amenities USING btree (amenity_id);


--
-- TOC entry 3842 (class 1259 OID 38083)
-- Name: IDX_e0c7c1c9988c7c4f37368536dc; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_e0c7c1c9988c7c4f37368536dc" ON public.plan_requests USING btree (status);


--
-- TOC entry 3861 (class 1259 OID 38084)
-- Name: IDX_e1fdb875fdfdf44d9d180b2eb8; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_e1fdb875fdfdf44d9d180b2eb8" ON public.property_category_document_types USING btree (property_document_type_id);


--
-- TOC entry 3916 (class 1259 OID 57362)
-- Name: IDX_f1f0a6ca53dd7a5ffed4b2deb7; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_f1f0a6ca53dd7a5ffed4b2deb7" ON public.listing_edits USING btree (listing_id);


--
-- TOC entry 3862 (class 1259 OID 38085)
-- Name: IDX_f34c62d07a5c714f02eafbbd66; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_f34c62d07a5c714f02eafbbd66" ON public.property_category_dopg_dump: creating INDEX "public.IDX_f74a81ffdfcd995b8fd5991573"
pg_dump: creating FK CONSTRAINT "public.bookings FK_0c41823fa6a879a6aeba1774657"
pg_dump: creating FK CONSTRAINT "public.space_attribute_values FK_178f5fcfa0e64ba412d379ce32a"
pg_dump: creating FK CONSTRAINT "public.space_facilities FK_1dc4ea19265cfb3bad70d37a70b"
pg_dump: creating FK CONSTRAINT "public.spaces FK_1e59c1a0e990098c9659834c03d"
pg_dump: creating FK CONSTRAINT "public.viewed_properties FK_307fc98a1dae1132a2ef998c1c0"
pg_dump: creating FK CONSTRAINT "public.recent_searches FK_40e066371156ac8b5fed746b439"
pg_dump: creating FK CONSTRAINT "public.payments FK_50161f0ba3bb9852464ef985769"
pg_dump: creating FK CONSTRAINT "public.section_property_assignments FK_5045e0830b933a6796f69631983"
pg_dump: creating FK CONSTRAINT "public.payments FK_563a5e248518c623eebd987d43e"
pg_dump: creating FK CONSTRAINT "public.listing_pricing_periods FK_5715412e91c404eb576f4f2b14f"
pg_dump: creating FK CONSTRAINT "public.property_categories FK_5f2492ed19d53f6053c41caf7c6"
pg_dump: creating FK CONSTRAINT "public.loan_inquiries FK_63c3a2e54a394428325c1bf5715"
cument_types USING btree (property_category_id);


--
-- TOC entry 3821 (class 1259 OID 38086)
-- Name: IDX_f74a81ffdfcd995b8fd5991573; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX "IDX_f74a81ffdfcd995b8fd5991573" ON public.landing_page_featured_properties USING btree (property_id);


--
-- TOC entry 3925 (class 2606 OID 38087)
-- Name: bookings FK_0c41823fa6a879a6aeba1774657; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT "FK_0c41823fa6a879a6aeba1774657" FOREIGN KEY (tenant_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3957 (class 2606 OID 38092)
-- Name: space_attribute_values FK_178f5fcfa0e64ba412d379ce32a; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_attribute_values
    ADD CONSTRAINT "FK_178f5fcfa0e64ba412d379ce32a" FOREIGN KEY (space_attribute_id) REFERENCES public.space_attributes(id) ON DELETE CASCADE;


--
-- TOC entry 3960 (class 2606 OID 38097)
-- Name: space_facilities FK_1dc4ea19265cfb3bad70d37a70b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_facilities
    ADD CONSTRAINT "FK_1dc4ea19265cfb3bad70d37a70b" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- TOC entry 3963 (class 2606 OID 38102)
-- Name: spaces FK_1e59c1a0e990098c9659834c03d; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.spaces
    ADD CONSTRAINT "FK_1e59c1a0e990098c9659834c03d" FOREIGN KEY (property_id) REFERENCES public.properties(id) ON DELETE CASCADE;


--
-- TOC entry 3966 (class 2606 OID 38107)
-- Name: viewed_properties FK_307fc98a1dae1132a2ef998c1c0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.viewed_properties
    ADD CONSTRAINT "FK_307fc98a1dae1132a2ef998c1c0" FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3949 (class 2606 OID 38112)
-- Name: recent_searches FK_40e066371156ac8b5fed746b439; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recent_searches
    ADD CONSTRAINT "FK_40e066371156ac8b5fed746b439" FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3939 (class 2606 OID 38117)
-- Name: payments FK_50161f0ba3bb9852464ef985769; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT "FK_50161f0ba3bb9852464ef985769" FOREIGN KEY (agreement_id) REFERENCES public.agreements(id) ON DELETE CASCADE;


--
-- TOC entry 3951 (class 2606 OID 38122)
-- Name: section_property_assignments FK_5045e0830b933a6796f69631983; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.section_property_assignments
    ADD CONSTRAINT "FK_5045e0830b933a6796f69631983" FOREIGN KEY (section_id) REFERENCES public.homepage_sections(id) ON DELETE CASCADE;


--
-- TOC entry 3940 (class 2606 OID 38127)
-- Name: payments FK_563a5e248518c623eebd987d43e; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT "FK_563a5e248518c623eebd987d43e" FOREIGN KEY (invoice_id) REFERENCES public.invoices(id) ON DELETE CASCADE;


--
-- TOC entry 3933 (class 2606 OID 38132)
-- Name: listing_pricing_periods FK_5715412e91c404eb576f4f2b14f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_pricing_periods
    ADD CONSTRAINT "FK_5715412e91c404eb576f4f2b14f" FOREIGN KEY (listing_id) REFERENCES public.listings(id) ON DELETE CASCADE;


--
-- TOC entry 3945 (class 2606 OID 38137)
-- Name: property_categories FK_5f2492ed19d53f6053c41caf7c6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_categories
    ADD CONSTRAINT "FK_5f2492ed19d53f6053c41caf7c6" FOREIGN KEY (space_type_id) REFERENCES public.space_types(id) ON DELETE RESTRICT;


--
-- TOC entry 3937 (class 2606 OID 38142)
-- Name: loan_inquiries FK_63c3a2e54a394428325c1bf5715; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.loan_inquiries
    ADD CONSTRAINT "FK_63c3a2e54a394428325c1pg_dump: creating FK CONSTRAINT "public.shortlists FK_737549163bc9d5bdf2c0f2a20ca"
pg_dump: creating FK CONSTRAINT "public.space_amenities FK_73f0375dff0d229bc8c239fdcfd"
pg_dump: creating FK CONSTRAINT "public.space_images FK_7900f5eba7aceb534a88628ec6b"
pg_dump: creating FK CONSTRAINT "public.spaces FK_7960d1d13af2cc9049cd1959cd8"
pg_dump: creating FK CONSTRAINT "public.properties FK_797b76e2d11a5bf755127d1aa67"
pg_dump: creating FK CONSTRAINT "public.amenities FK_7ed2ea8f1f329d9da45677fec3c"
pg_dump: creating FK CONSTRAINT "public.shortlists FK_831752a2c0551eac04717106a33"
pg_dump: creating FK CONSTRAINT "public.listings FK_84347f9cfac443270f7d8f0d933"
pg_dump: creating FK CONSTRAINT "public.agreements FK_85469938105f22af3fc9cbf101f"
pg_dump: creating FK CONSTRAINT "public.facilities FK_8834b5fef7a9a96c70fa92d24cb"
pg_dump: creating FK CONSTRAINT "public.contacted_properties FK_93bbbe61ea16bc95def7003ca93"
pg_dump: creating FK CONSTRAINT "public.job_applications FK_99292c6cd0ed428e8f5b4e22958"
pg_dump: creating FK CONSTRAINT "public.listings FK_9eef913a9013d6e3d09a92ec075"
bf5715" FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3953 (class 2606 OID 38147)
-- Name: shortlists FK_737549163bc9d5bdf2c0f2a20ca; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shortlists
    ADD CONSTRAINT "FK_737549163bc9d5bdf2c0f2a20ca" FOREIGN KEY (buyer_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3955 (class 2606 OID 38152)
-- Name: space_amenities FK_73f0375dff0d229bc8c239fdcfd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_amenities
    ADD CONSTRAINT "FK_73f0375dff0d229bc8c239fdcfd" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- TOC entry 3962 (class 2606 OID 38157)
-- Name: space_images FK_7900f5eba7aceb534a88628ec6b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_images
    ADD CONSTRAINT "FK_7900f5eba7aceb534a88628ec6b" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON DELETE CASCADE;


--
-- TOC entry 3964 (class 2606 OID 38162)
-- Name: spaces FK_7960d1d13af2cc9049cd1959cd8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.spaces
    ADD CONSTRAINT "FK_7960d1d13af2cc9049cd1959cd8" FOREIGN KEY (space_type_id) REFERENCES public.space_types(id) ON DELETE RESTRICT;


--
-- TOC entry 3943 (class 2606 OID 38167)
-- Name: properties FK_797b76e2d11a5bf755127d1aa67; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.properties
    ADD CONSTRAINT "FK_797b76e2d11a5bf755127d1aa67" FOREIGN KEY (owner_id) REFERENCES public.users(id) ON DELETE SET NULL;


--
-- TOC entry 3924 (class 2606 OID 38172)
-- Name: amenities FK_7ed2ea8f1f329d9da45677fec3c; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.amenities
    ADD CONSTRAINT "FK_7ed2ea8f1f329d9da45677fec3c" FOREIGN KEY (property_category_id) REFERENCES public.property_categories(id) ON DELETE SET NULL;


--
-- TOC entry 3954 (class 2606 OID 38177)
-- Name: shortlists FK_831752a2c0551eac04717106a33; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shortlists
    ADD CONSTRAINT "FK_831752a2c0551eac04717106a33" FOREIGN KEY (listing_id) REFERENCES public.listings(id) ON DELETE CASCADE;


--
-- TOC entry 3934 (class 2606 OID 38182)
-- Name: listings FK_84347f9cfac443270f7d8f0d933; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listings
    ADD CONSTRAINT "FK_84347f9cfac443270f7d8f0d933" FOREIGN KEY (plan_id) REFERENCES public.plans(id) ON DELETE RESTRICT;


--
-- TOC entry 3921 (class 2606 OID 38187)
-- Name: agreements FK_85469938105f22af3fc9cbf101f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.agreements
    ADD CONSTRAINT "FK_85469938105f22af3fc9cbf101f" FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE SET NULL;


--
-- TOC entry 3929 (class 2606 OID 38192)
-- Name: facilities FK_8834b5fef7a9a96c70fa92d24cb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facilities
    ADD CONSTRAINT "FK_8834b5fef7a9a96c70fa92d24cb" FOREIGN KEY (property_category_id) REFERENCES public.property_categories(id) ON DELETE SET NULL;


--
-- TOC entry 3927 (class 2606 OID 38197)
-- Name: contacted_properties FK_93bbbe61ea16bc95def7003ca93; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contacted_properties
    ADD CONSTRAINT "FK_93bbbe61ea16bc95def7003ca93" FOREIGN KEY (property_id) REFERENCES public.properties(id) ON DELETE CASCADE;


--
-- TOC entry 3931 (class 2606 OID 38202)
-- Name: job_applications FK_99292c6cd0ed428e8f5b4e22958; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.job_applications
    ADD CONSTRAINT "FK_99292c6cd0ed428e8f5b4e22958" FOREIGN KEY (job_id) REFERENCES public.jobs(id) ON DELETE CASCADE;


--
-- TOC entry 3935 (class 2606 OID 38207)
-- Name: listings FK_9eef913a9013d6e3d09a92ec075; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listings
    ADD CONSTRAINT "FK_9eef913a9013d6e3d09a92pg_dump: creating FK CONSTRAINT "public.section_property_assignments FK_a0ede22e4dd3fae97b312ad1402"
pg_dump: creating FK CONSTRAINT "public.space_facilities FK_a88676c7070820e2a9b1beccead"
pg_dump: creating FK CONSTRAINT "public.listings FK_b13410007f3ca727a8b727456ac"
pg_dump: creating FK CONSTRAINT "public.plan_requests FK_b2beb2737efb8e8c618705341d5"
pg_dump: creating FK CONSTRAINT "public.referrals FK_b62e5c2ab399b3323e7acb6861a"
pg_dump: creating FK CONSTRAINT "public.plan_requests FK_bb08088ad6e2d96b10096aa01e5"
pg_dump: creating FK CONSTRAINT "public.properties FK_c179e8739d913b10ffc49dd1c1e"
pg_dump: creating FK CONSTRAINT "public.invoices FK_c490f1736715ebebb50356b2d6f"
pg_dump: creating FK CONSTRAINT "public.property_categories FK_c8e2b32a1e0fa431a1835f76f5d"
pg_dump: creating FK CONSTRAINT "public.tenant_details FK_cff65b57dc8096af216697f2b70"
pg_dump: creating FK CONSTRAINT "public.space_attributes FK_d0414877126bde664c220fc84f1"
pg_dump: creating FK CONSTRAINT "public.agreements FK_d77930909ff55ee2276869a44d9"
pg_dump: creating FK CONSTRAINT "public.agreements FK_d8ef8b3d1b3b6ac3d6616d5704f"
ec075" FOREIGN KEY (property_id) REFERENCES public.properties(id) ON DELETE CASCADE;


--
-- TOC entry 3952 (class 2606 OID 38212)
-- Name: section_property_assignments FK_a0ede22e4dd3fae97b312ad1402; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.section_property_assignments
    ADD CONSTRAINT "FK_a0ede22e4dd3fae97b312ad1402" FOREIGN KEY (listing_id) REFERENCES public.listings(id) ON DELETE CASCADE;


--
-- TOC entry 3961 (class 2606 OID 38217)
-- Name: space_facilities FK_a88676c7070820e2a9b1beccead; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_facilities
    ADD CONSTRAINT "FK_a88676c7070820e2a9b1beccead" FOREIGN KEY (facility_id) REFERENCES public.facilities(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- TOC entry 3936 (class 2606 OID 38222)
-- Name: listings FK_b13410007f3ca727a8b727456ac; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listings
    ADD CONSTRAINT "FK_b13410007f3ca727a8b727456ac" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON DELETE CASCADE;


--
-- TOC entry 3941 (class 2606 OID 38227)
-- Name: plan_requests FK_b2beb2737efb8e8c618705341d5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plan_requests
    ADD CONSTRAINT "FK_b2beb2737efb8e8c618705341d5" FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3950 (class 2606 OID 38232)
-- Name: referrals FK_b62e5c2ab399b3323e7acb6861a; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.referrals
    ADD CONSTRAINT "FK_b62e5c2ab399b3323e7acb6861a" FOREIGN KEY (assigned_user_id) REFERENCES public.users(id) ON DELETE SET NULL;


--
-- TOC entry 3942 (class 2606 OID 38237)
-- Name: plan_requests FK_bb08088ad6e2d96b10096aa01e5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.plan_requests
    ADD CONSTRAINT "FK_bb08088ad6e2d96b10096aa01e5" FOREIGN KEY (plan_id) REFERENCES public.plans(id) ON DELETE CASCADE;


--
-- TOC entry 3944 (class 2606 OID 38242)
-- Name: properties FK_c179e8739d913b10ffc49dd1c1e; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.properties
    ADD CONSTRAINT "FK_c179e8739d913b10ffc49dd1c1e" FOREIGN KEY (property_category_id) REFERENCES public.property_categories(id) ON DELETE RESTRICT;


--
-- TOC entry 3930 (class 2606 OID 38247)
-- Name: invoices FK_c490f1736715ebebb50356b2d6f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invoices
    ADD CONSTRAINT "FK_c490f1736715ebebb50356b2d6f" FOREIGN KEY (agreement_id) REFERENCES public.agreements(id) ON DELETE CASCADE;


--
-- TOC entry 3946 (class 2606 OID 38252)
-- Name: property_categories FK_c8e2b32a1e0fa431a1835f76f5d; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_categories
    ADD CONSTRAINT "FK_c8e2b32a1e0fa431a1835f76f5d" FOREIGN KEY (property_document_type_id) REFERENCES public.property_document_types(id) ON DELETE SET NULL;


--
-- TOC entry 3965 (class 2606 OID 38257)
-- Name: tenant_details FK_cff65b57dc8096af216697f2b70; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tenant_details
    ADD CONSTRAINT "FK_cff65b57dc8096af216697f2b70" FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3959 (class 2606 OID 38262)
-- Name: space_attributes FK_d0414877126bde664c220fc84f1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_attributes
    ADD CONSTRAINT "FK_d0414877126bde664c220fc84f1" FOREIGN KEY (space_type_id) REFERENCES public.space_types(id) ON DELETE CASCADE;


--
-- TOC entry 3922 (class 2606 OID 38267)
-- Name: agreements FK_d77930909ff55ee2276869a44d9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.agreements
    ADD CONSTRAINT "FK_d77930909ff55ee2276869a44d9" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON DELETE CASCADE;


--
-- TOC entry 3923 (class 2606 OID 38272)
-- Name: agreements FK_d8ef8b3d1b3b6ac3d6616d5704f; Type: FK CONSTRAINT; Schema: public; Owner:pg_dump: creating FK CONSTRAINT "public.space_amenities FK_df2b9a6c0d3ccdd2efaaffe0e0b"
pg_dump: creating FK CONSTRAINT "public.property_category_document_types FK_e1fdb875fdfdf44d9d180b2eb8f"
pg_dump: creating FK CONSTRAINT "public.partner_quotes FK_eb7b23a570315ec30fefef75a20"
pg_dump: creating FK CONSTRAINT "public.viewed_properties FK_f11c179e0daacb10de420336aa8"
pg_dump: creating FK CONSTRAINT "public.listing_edits FK_f1f0a6ca53dd7a5ffed4b2deb70"
pg_dump: creating FK CONSTRAINT "public.property_category_document_types FK_f34c62d07a5c714f02eafbbd66f"
pg_dump: creating FK CONSTRAINT "public.space_attribute_values FK_f584ca0fb23bd87d7fe02c25b00"
pg_dump: creating FK CONSTRAINT "public.bookings FK_f6e66086711569d5090d330f3fb"
pg_dump: creating FK CONSTRAINT "public.landing_page_featured_properties FK_f74a81ffdfcd995b8fd59915730"
pg_dump: creating FK CONSTRAINT "public.contacted_properties FK_faa002d191ae5f880c56b61d962"
 -
--

ALTER TABLE ONLY public.agreements
    ADD CONSTRAINT "FK_d8ef8b3d1b3b6ac3d6616d5704f" FOREIGN KEY (tenant_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- TOC entry 3956 (class 2606 OID 38277)
-- Name: space_amenities FK_df2b9a6c0d3ccdd2efaaffe0e0b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_amenities
    ADD CONSTRAINT "FK_df2b9a6c0d3ccdd2efaaffe0e0b" FOREIGN KEY (amenity_id) REFERENCES public.amenities(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- TOC entry 3947 (class 2606 OID 38282)
-- Name: property_category_document_types FK_e1fdb875fdfdf44d9d180b2eb8f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_category_document_types
    ADD CONSTRAINT "FK_e1fdb875fdfdf44d9d180b2eb8f" FOREIGN KEY (property_document_type_id) REFERENCES public.property_document_types(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- TOC entry 3938 (class 2606 OID 38287)
-- Name: partner_quotes FK_eb7b23a570315ec30fefef75a20; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partner_quotes
    ADD CONSTRAINT "FK_eb7b23a570315ec30fefef75a20" FOREIGN KEY (assigned_user_id) REFERENCES public.users(id) ON DELETE SET NULL;


--
-- TOC entry 3967 (class 2606 OID 38292)
-- Name: viewed_properties FK_f11c179e0daacb10de420336aa8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.viewed_properties
    ADD CONSTRAINT "FK_f11c179e0daacb10de420336aa8" FOREIGN KEY (property_id) REFERENCES public.properties(id) ON DELETE CASCADE;


--
-- TOC entry 3968 (class 2606 OID 57363)
-- Name: listing_edits FK_f1f0a6ca53dd7a5ffed4b2deb70; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.listing_edits
    ADD CONSTRAINT "FK_f1f0a6ca53dd7a5ffed4b2deb70" FOREIGN KEY (listing_id) REFERENCES public.listings(id) ON DELETE CASCADE;


--
-- TOC entry 3948 (class 2606 OID 38297)
-- Name: property_category_document_types FK_f34c62d07a5c714f02eafbbd66f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.property_category_document_types
    ADD CONSTRAINT "FK_f34c62d07a5c714f02eafbbd66f" FOREIGN KEY (property_category_id) REFERENCES public.property_categories(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- TOC entry 3958 (class 2606 OID 38302)
-- Name: space_attribute_values FK_f584ca0fb23bd87d7fe02c25b00; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.space_attribute_values
    ADD CONSTRAINT "FK_f584ca0fb23bd87d7fe02c25b00" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON DELETE CASCADE;


--
-- TOC entry 3926 (class 2606 OID 38307)
-- Name: bookings FK_f6e66086711569d5090d330f3fb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT "FK_f6e66086711569d5090d330f3fb" FOREIGN KEY (space_id) REFERENCES public.spaces(id) ON DELETE CASCADE;


--
-- TOC entry 3932 (class 2606 OID 38312)
-- Name: landing_page_featured_properties FK_f74a81ffdfcd995b8fd59915730; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.landing_page_featured_properties
    ADD CONSTRAINT "FK_f74a81ffdfcd995b8fd59915730" FOREIGN KEY (property_id) REFERENCES public.properties(id) ON DELETE CASCADE;


--
-- TOC entry 3928 (class 2606 OID 38317)
-- Name: contacted_properties FK_faa002d191ae5f880c56b61d962; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.contacted_properties
    ADD CONSTRAINT "FK_faa002d191ae5f880c56b61d962" FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


-- Completed on 2026-07-15 16:50:55 IST

--
-- PostgreSQL database dump complete
--

\unrestrict 3FTaBgTkMcS91ZwxzIQG9HqJ13H5RP4x8erJI6D4QcLojT0dXNdgN4K0w2CEwTN

