-- Adds indexes missing on the join keys used by allu_report_views.tapahtumat_avoin_data.
-- Without these, queries against the view forced sequential scans on large tables,
-- causing buffer contention (LWLock/BufferMapping) under concurrent GeoServer load (ALLU-393).
-- Indexes were already applied manually to production with CREATE INDEX CONCURRENTLY to
-- avoid locking; "if not exists" here makes this migration a safe no-op there while still
-- creating the indexes on test/staging and any future production rebuild.

create index if not exists hakemuslaji_hakemus_id_idx
  on allureport.hakemuslaji (hakemus_id);

create index if not exists sijainti_hakemus_id_idx
  on allureport.sijainti (hakemus_id);

create index if not exists sijainti_kaupunginosa_id_idx
  on allureport.sijainti (kaupunginosa_id);

create index if not exists sijainti_geometria_sijainti_id_idx
  on allureport.sijainti_geometria (sijainti_id);

create index if not exists sijainti_geometria_geom_gist_idx
  on allureport.sijainti_geometria using gist (geometria);
