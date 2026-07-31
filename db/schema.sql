-- MovieBacklog Supabase Schema
-- Last updated: 2026-07-31

CREATE TABLE media_items (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    tmdb_id       INTEGER NOT NULL,
    type          TEXT NOT NULL,           -- 'movie' | 'tv'
    title         TEXT NOT NULL,
    poster_path   TEXT,
    backdrop_path TEXT,
    overview      TEXT,
    year          TEXT,
    status        TEXT NOT NULL,           -- 'WATCHLIST' | 'WATCHING' | 'WATCHED' | 'STOPPED'
    is_favorite   BOOLEAN DEFAULT FALSE,
    added_at      TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (user_id, tmdb_id, type)
);

CREATE TABLE watched_episodes (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    show_id        INTEGER NOT NULL,
    season_number  INTEGER NOT NULL,
    episode_number INTEGER NOT NULL,
    watched_at     TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (user_id, show_id, season_number, episode_number)
);
