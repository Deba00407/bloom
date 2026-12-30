CREATE TABLE IF NOT EXISTS usernames (
     name VARCHAR(30) PRIMARY KEY
);

CREATE TEMP TABLE staging_usernames (name TEXT);

\copy staging_usernames(name) FROM '/data/usernames.txt' WITH (FORMAT text);

INSERT INTO usernames (name)
SELECT DISTINCT name
FROM staging_usernames
WHERE name IS NOT NULL
  AND name <> ''
  AND length(name) <= 30
    ON CONFLICT (name) DO NOTHING;

DROP TABLE staging_usernames;