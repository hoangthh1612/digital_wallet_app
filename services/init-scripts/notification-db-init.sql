-- notifications
CREATE TABLE notifications (
                               id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               user_id         UUID NOT NULL,
                               channel         VARCHAR(20) NOT NULL,          -- PUSH, SMS, EMAIL, IN_APP
                               template_code   VARCHAR(50),
                               title           VARCHAR(255),
                               content         TEXT NOT NULL,
                               data            JSONB,                         -- extra payload
                               status          VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, SENT, FAILED
                               sent_at         TIMESTAMPTZ,
                               created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- notification_templates
CREATE TABLE notification_templates (
                                        code            VARCHAR(50) PRIMARY KEY,
                                        channel         VARCHAR(20) NOT NULL,
                                        title_template  TEXT,
                                        body_template   TEXT NOT NULL,
                                        created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);