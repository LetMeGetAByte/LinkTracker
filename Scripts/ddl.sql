create table if not exists users(
	id bigint generated always as identity primary key,
	username text unique not null,
	password_hash text not null
);

create table if not exists slugs(
	id bigint generated always as identity primary key,
	slug text unique not null,
	url text not null,
	created_by bigint not null references users(id) on delete cascade,
	created_at timestamptz not null default now()
);

create table if not exists clicks(
	id bigint generated always as identity primary key,
	slug_id bigint not null references slugs(id) on delete cascade,
	
	-- net and geo
	ip text,
	country text,
	region text,
	city text,
	zip text,
	ip_timezone text,
	isp text,
	org text,
	mobile boolean,
	proxy boolean,
	hosting boolean,
	
	-- request headers
	user_agent text,
	browser text,
	os text,
	browser_version text,
	os_version text,
	
	referer_domain text,
	referer_url text,
	
	lang text,
	
	-- extrapolated from headers
	device_class text,
	is_bot boolean not null default false,
	
	-- HMAC ip + user_agent + lang
	visitor_hash bytea,
	
	clicked_at timestamptz not null default now()
);

create table if not exists telemetry(
	click_id bigint primary key references clicks(id) on delete cascade,
	
	-- collected with JS
	js_timezone text,
	utc_offset smallint,
	screen_width smallint,
	screen_height smallint,
	webdriver_flag boolean,
	hardware_hints jsonb,
	
	fingerprint_hash bytea
);

-- 1. "List slugs created by user X" + fast FK check when deleting a user
create index if not exists idx_slugs_created_by
    on slugs (created_by);

-- 2. Main analytics query: clicks for one slug, newest first / over a time window.
--    Also covers "WHERE slug_id = X" alone AND fast slug deletes via leftmost prefix.
create index if not exists idx_clicks_slug_time
    on clicks (slug_id, clicked_at desc);

-- 3. Returning-visitor lookup across IP changes (skips NULLs to stay tiny).
--    Only add this once you actually query by fingerprint_hash.
create index if not exists idx_telemetry_fingerprint
    on telemetry (fingerprint_hash)
    where fingerprint_hash is not null;