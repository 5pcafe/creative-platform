CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS question_sets (
                                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                             title        TEXT        NOT NULL,
                                             description  TEXT        NOT NULL,
                                             objective    TEXT        NOT NULL,
                                             status       TEXT        NOT NULL,
                                             groups       TEXT[]      NOT NULL,
                                             priority     INT         NOT NULL DEFAULT 0,
                                             created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE INDEX IF NOT EXISTS idx_qs_status_updated ON question_sets(status, updated_at DESC);

CREATE TABLE IF NOT EXISTS questions (
                                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                         question_set_id UUID NOT NULL REFERENCES question_sets(id) ON DELETE CASCADE,
    type         TEXT        NOT NULL,
    prompt       TEXT        NOT NULL,
    position     INT         NOT NULL,
    content_json TEXT        NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS submissions (
                                           id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    question_set_id UUID        NOT NULL REFERENCES question_sets(id) ON DELETE CASCADE,
    user_id         TEXT        NULL,

    state           TEXT        NOT NULL, -- STARTED | SUBMITTED | EVALUATED | FAILED
    started_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    submitted_at    TIMESTAMPTZ NULL,
    evaluated_at    TIMESTAMPTZ NULL,

    score           INT         NULL,
    feedback        TEXT        NULL,

    answers_json    TEXT        NOT NULL DEFAULT '[]',

    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT submissions_state_chk
    CHECK (state IN ('STARTED','SUBMITTED','EVALUATED','FAILED'))
    );

CREATE INDEX IF NOT EXISTS idx_questions_set ON questions(question_set_id);
CREATE INDEX IF NOT EXISTS idx_submissions_set ON submissions(question_set_id);
CREATE INDEX IF NOT EXISTS idx_submissions_user ON submissions(user_id);
CREATE INDEX IF NOT EXISTS idx_submissions_state_updated ON submissions(state, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_submissions_created ON submissions(created_at DESC);
