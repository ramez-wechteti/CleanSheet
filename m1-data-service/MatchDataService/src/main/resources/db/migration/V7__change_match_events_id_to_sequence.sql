
-- 1. Remove IDENTITY generation.
-- PostgreSQL also removes the identity-owned sequence.
ALTER TABLE public.match_events
    ALTER COLUMN id DROP IDENTITY IF EXISTS;

-- 2. Create a regular sequence with an increment of 50.
CREATE SEQUENCE public.match_events_id_seq
    AS BIGINT
    INCREMENT BY 50
    MINVALUE 1
    START WITH 1
    CACHE 1;

-- 3. Position the sequence safely above existing IDs.
-- The next sequence value will be MAX(id) + 50.
SELECT setval(
               'public.match_events_id_seq',
               GREATEST(
                       COALESCE((SELECT MAX(id) FROM public.match_events), 0) + 50,
                       50
               ),
               false
       );

-- 4. Keep a database default for inserts outside Hibernate.
ALTER TABLE public.match_events
    ALTER COLUMN id
        SET DEFAULT nextval('public.match_events_id_seq');

-- 5. Associate the sequence with the column.
ALTER SEQUENCE public.match_events_id_seq
    OWNED BY public.match_events.id;
