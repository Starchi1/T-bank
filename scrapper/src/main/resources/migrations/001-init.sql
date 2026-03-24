CREATE TABLE chats (
                       id BIGINT PRIMARY KEY,
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE links (
                       id BIGSERIAL PRIMARY KEY,
                       url TEXT NOT NULL UNIQUE,
                       last_updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT TIMESTAMP WITH TIME ZONE '1970-01-01 00:00:00+00',
                       last_checked_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT TIMESTAMP WITH TIME ZONE '1970-01-01 00:00:00+00'
);

CREATE TABLE subscriptions (
                               id BIGSERIAL PRIMARY KEY,
                               chat_id BIGINT NOT NULL REFERENCES chats(id) ON DELETE CASCADE,
                               link_id BIGINT NOT NULL REFERENCES links(id) ON DELETE CASCADE,
                               created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
                               CONSTRAINT uq_subscriptions_chat_link UNIQUE (chat_id, link_id)
);

CREATE TABLE tags (
                      id BIGSERIAL PRIMARY KEY,
                      name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE filters (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE subscription_tags (
                                   subscription_id BIGINT NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
                                   tag_id BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
                                   PRIMARY KEY (subscription_id, tag_id)
);

CREATE TABLE subscription_filters (
                                      subscription_id BIGINT NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
                                      filter_id BIGINT NOT NULL REFERENCES filters(id) ON DELETE CASCADE,
                                      PRIMARY KEY (subscription_id, filter_id)
);

CREATE INDEX ix_subscriptions_chat_id ON subscriptions(chat_id);
CREATE INDEX ix_subscriptions_link_id ON subscriptions(link_id);
CREATE INDEX ix_links_last_updated_at ON links(last_updated_at);
CREATE INDEX ix_links_last_checked_at ON links(last_checked_at);
CREATE INDEX ix_subscription_tags_subscription_id ON subscription_tags(subscription_id);
CREATE INDEX ix_subscription_tags_tag_id ON subscription_tags(tag_id);
CREATE INDEX ix_subscription_filters_subscription_id ON subscription_filters(subscription_id);
CREATE INDEX ix_subscription_filters_filter_id ON subscription_filters(filter_id);
