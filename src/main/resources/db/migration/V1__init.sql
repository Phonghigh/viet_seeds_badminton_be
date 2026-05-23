-- Players
CREATE TABLE players (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    nick        VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    level       INTEGER      NOT NULL DEFAULT 1,
    xp          INTEGER      NOT NULL DEFAULT 0,
    xp_max      INTEGER      NOT NULL DEFAULT 500,
    streak      INTEGER      NOT NULL DEFAULT 0,
    wins        INTEGER      NOT NULL DEFAULT 0,
    attendance  INTEGER      NOT NULL DEFAULT 0,
    role        VARCHAR(10)  NOT NULL DEFAULT 'PLAYER' CHECK (role IN ('ADMIN', 'PLAYER'))
);

-- Courts
CREATE TABLE courts (
    id         VARCHAR(50) PRIMARY KEY,
    name       VARCHAR(200) NOT NULL,
    short_name VARCHAR(100) NOT NULL,
    area       VARCHAR(100) NOT NULL,
    price      INTEGER      NOT NULL
);

-- Sessions
CREATE TABLE sessions (
    id           VARCHAR(50) PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    date         DATE         NOT NULL,
    start_time   TIME         NOT NULL,
    end_time     TIME,
    court_id     VARCHAR(50)  NOT NULL REFERENCES courts(id),
    status       VARCHAR(10)  NOT NULL DEFAULT 'UPCOMING' CHECK (status IN ('UPCOMING', 'LIVE', 'PAST')),
    capacity     INTEGER      NOT NULL DEFAULT 12,
    shuttles_used INTEGER     NOT NULL DEFAULT 0
);

-- RSVPs
CREATE TABLE rsvps (
    id         BIGSERIAL PRIMARY KEY,
    player_id  BIGINT      NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    session_id VARCHAR(50) NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
    status     VARCHAR(10) NOT NULL CHECK (status IN ('GOING', 'MAYBE', 'NOT_GOING')),
    UNIQUE (player_id, session_id)
);

-- Matches
CREATE TABLE matches (
    id           VARCHAR(50) PRIMARY KEY,
    session_id   VARCHAR(50) NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
    court_label  VARCHAR(10),
    score1       INTEGER,
    score2       INTEGER,
    started_at   TIMESTAMP,
    completed_at TIMESTAMP
);

-- Match participants
CREATE TABLE match_participants (
    id        BIGSERIAL PRIMARY KEY,
    match_id  VARCHAR(50) NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    player_id BIGINT      NOT NULL REFERENCES players(id),
    team      INTEGER     NOT NULL CHECK (team IN (1, 2)),
    is_winner BOOLEAN     NOT NULL DEFAULT FALSE,
    UNIQUE (match_id, player_id)
);

-- Achievements
CREATE TABLE achievements (
    id          VARCHAR(50) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT         NOT NULL,
    color       VARCHAR(20)  NOT NULL,
    icon        VARCHAR(50)  NOT NULL,
    rarity      VARCHAR(10)  NOT NULL CHECK (rarity IN ('COMMON', 'RARE', 'EPIC', 'LEGEND')),
    xp_reward   INTEGER      NOT NULL DEFAULT 100
);

-- Player achievements
CREATE TABLE player_achievements (
    id             BIGSERIAL   PRIMARY KEY,
    player_id      BIGINT      NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    achievement_id VARCHAR(50) NOT NULL REFERENCES achievements(id),
    earned_at      TIMESTAMP   NOT NULL DEFAULT NOW(),
    UNIQUE (player_id, achievement_id)
);

-- Polls
CREATE TABLE polls (
    id         VARCHAR(50) PRIMARY KEY,
    session_id VARCHAR(50) NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
    type       VARCHAR(10) NOT NULL CHECK (type IN ('COURT', 'TIME')),
    question   TEXT        NOT NULL,
    status     VARCHAR(10) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'CLOSED')),
    xp_reward  INTEGER     NOT NULL DEFAULT 25,
    closed_at  TIMESTAMP
);

-- Poll options
CREATE TABLE poll_options (
    id        VARCHAR(50) PRIMARY KEY,
    poll_id   VARCHAR(50)  NOT NULL REFERENCES polls(id) ON DELETE CASCADE,
    label     VARCHAR(200) NOT NULL,
    court_id  VARCHAR(50)  REFERENCES courts(id),
    time_slot VARCHAR(50)
);

-- Poll votes
CREATE TABLE poll_votes (
    id             BIGSERIAL   PRIMARY KEY,
    player_id      BIGINT      NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    poll_option_id VARCHAR(50) NOT NULL REFERENCES poll_options(id) ON DELETE CASCADE,
    created_at     TIMESTAMP   NOT NULL DEFAULT NOW(),
    UNIQUE (player_id, poll_option_id)
);

-- Quests
CREATE TABLE quests (
    id         BIGSERIAL   PRIMARY KEY,
    label      TEXT        NOT NULL,
    xp         INTEGER     NOT NULL,
    type       VARCHAR(10) NOT NULL CHECK (type IN ('ATTEND', 'VOTE', 'WIN', 'CUSTOM')),
    total      INTEGER,
    expires_at TIMESTAMP
);

-- Player quests
CREATE TABLE player_quests (
    id        BIGSERIAL PRIMARY KEY,
    player_id BIGINT    NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    quest_id  BIGINT    NOT NULL REFERENCES quests(id) ON DELETE CASCADE,
    done      BOOLEAN   NOT NULL DEFAULT FALSE,
    progress  INTEGER   NOT NULL DEFAULT 0,
    UNIQUE (player_id, quest_id)
);

-- Activity feed
CREATE TABLE activity_items (
    id               BIGSERIAL   PRIMARY KEY,
    player_id        BIGINT      NOT NULL REFERENCES players(id),
    type             VARCHAR(10) NOT NULL CHECK (type IN ('WIN', 'LEVEL', 'VOTE', 'JOIN', 'BADGE', 'PHOTO')),
    text             TEXT        NOT NULL,
    target_player_id BIGINT      REFERENCES players(id),
    xp               INTEGER,
    new_level        INTEGER,
    session_id       VARCHAR(50) REFERENCES sessions(id),
    created_at       TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- Club settings (singleton row)
CREATE TABLE club_settings (
    id                       BIGINT      PRIMARY KEY DEFAULT 1,
    club_name                VARCHAR(200) NOT NULL DEFAULT 'VietSeeds Smashers',
    default_capacity         INTEGER      NOT NULL DEFAULT 12,
    default_session_duration INTEGER      NOT NULL DEFAULT 120,
    shuttle_unit_price       INTEGER      NOT NULL DEFAULT 20000,
    xp_per_win               INTEGER      NOT NULL DEFAULT 50,
    xp_per_attendance        INTEGER      NOT NULL DEFAULT 30,
    xp_per_vote              INTEGER      NOT NULL DEFAULT 25,
    default_court_id         VARCHAR(50),
    timezone                 VARCHAR(50)  NOT NULL DEFAULT 'Asia/Ho_Chi_Minh'
);

-- Seed courts
INSERT INTO courts (id, name, short_name, area, price) VALUES
    ('a',  'Tada Bình Lợi',     'Tada BL',   'Bình Thạnh', 180000),
    ('b',  'Phan Xích Long',    'PXL',       'Phú Nhuận',  200000),
    ('c',  'Lê Văn Sỹ',        'LVS',       'Quận 3',     220000),
    ('d',  'Bạch Đằng',        'BD',        'Gò Vấp',     160000);

-- Seed achievements
INSERT INTO achievements (id, name, description, color, icon, rarity, xp_reward) VALUES
    ('smash',    'Smash King',      'Win 3 matches in a row',            '#FACC15', 'crown',   'RARE',   200),
    ('streak',   'Iron Attendance', 'Attend 5 sessions in a row',        '#22C55E', 'fire',    'COMMON', 100),
    ('social',   'Team Player',     'RSVP to 10 sessions',               '#22D3EE', 'users',   'COMMON', 100),
    ('legend',   'Club Legend',     'Reach level 20',                    '#F472B6', 'star',    'LEGEND', 500),
    ('vote',     'Decision Maker',  'Vote in 5 polls',                   '#A78BFA', 'ballot',  'COMMON', 100),
    ('newbie',   'First Smash',     'Win your first match',              '#FB923C', 'trophy',  'COMMON', 50);

-- Seed club settings
INSERT INTO club_settings (id) VALUES (1);

-- Seed admin player (password: admin123)
INSERT INTO players (name, nick, email, password, level, xp, xp_max, streak, wins, attendance, role)
VALUES ('Admin', 'Admin', 'admin@vietseeds.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        5, 120, 500, 3, 10, 90, 'ADMIN');
