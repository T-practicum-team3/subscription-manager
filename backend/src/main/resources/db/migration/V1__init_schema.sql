-- Пользователи системы
-- id            - уникальный идентификатор пользователя
-- email         - адрес электронной почты, используется для входа
-- password_hash - хэш пароля пользователя (bcrypt)
-- role          - роль пользователя (USER или ADMIN)
-- created_at    - дата и время регистрации

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE CHECK (btrim(email) <> ''),
    password_hash VARCHAR(100) NOT NULL CHECK (btrim(password_hash) <> ''),
    role VARCHAR(10) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- Каталог сервисов, доступных для добавления подписок
-- id                   - уникальный идентификатор сервиса
-- name                 - название сервиса
-- category             - категория сервиса (музыка, кино и т.д.)
-- default_amount       - стоимость подписки по умолчанию
-- default_currency     - трёхбуквенный код валюты по умолчанию
-- default_period_unit  - единица периода списания (день, неделя, месяц, год)
-- default_period_count - количество единиц периода между списаниями
-- is_active            - доступен ли сервис для добавления новых подписок
-- created_at           - дата и время создания записи
-- updated_at           - дата и время последнего изменения записи
--
-- При отключении сервиса существующие подписки пользователей сохраняются

CREATE TABLE catalog_services (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE CHECK (btrim(name) <> ''),
    category VARCHAR(50) NOT NULL CHECK (btrim(category) <> ''),
    default_amount NUMERIC(12,2) NOT NULL
        CHECK (default_amount >= 0 AND default_amount <> 'NaN'::numeric),
    default_currency CHAR(3) NOT NULL DEFAULT 'RUB'
        CHECK (default_currency ~ '^[A-Z]{3}$'),
    default_period_unit VARCHAR(10) NOT NULL DEFAULT 'MONTH'
        CHECK (default_period_unit IN ('DAY', 'WEEK', 'MONTH', 'YEAR')),
    default_period_count SMALLINT NOT NULL DEFAULT 1
        CHECK (default_period_count > 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- Подписки пользователей
-- id                 - уникальный идентификатор подписки
-- user_id            - идентификатор владельца подписки
-- catalog_service_id - ссылка на сервис из каталога, может отсутствовать
-- name               - название подписки
-- amount             - сумма одного списания
-- currency           - трёхбуквенный код валюты
-- period_unit        - единица периода списания (DAY, WEEK, MONTH, YEAR)
-- period_count       - количество единиц периода между списаниями
-- next_charge_date   - дата следующего предполагаемого списания
-- status             - статус подписки (ACTIVE, PAUSED, CANCELLED)
-- source             - источник добавления (MANUAL, CATALOG, IMPORT)
-- created_at         - дата и время создания подписки
-- updated_at         - дата и время последнего изменения подписки
--
-- Например, period_unit = 'MONTH' и period_count = 3
-- означают списание один раз в три месяца
--
-- При удалении пользователя все его подписки удаляются автоматически
-- Для подписок, добавленных из каталога, ссылка на сервис обязательна

CREATE TABLE subscriptions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    catalog_service_id BIGINT REFERENCES catalog_services(id) ON DELETE RESTRICT,
    name VARCHAR(100) NOT NULL CHECK (btrim(name) <> ''),
    amount NUMERIC(12,2) NOT NULL
        CHECK (amount >= 0 AND amount <> 'NaN'::numeric),
    currency CHAR(3) NOT NULL DEFAULT 'RUB'
        CHECK (currency ~ '^[A-Z]{3}$'),
    period_unit VARCHAR(10) NOT NULL DEFAULT 'MONTH'
        CHECK (period_unit IN ('DAY', 'WEEK', 'MONTH', 'YEAR')),
    period_count SMALLINT NOT NULL DEFAULT 1 CHECK (period_count > 0),
    next_charge_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELLED')),
    source VARCHAR(20) NOT NULL
        CHECK (source IN ('MANUAL', 'CATALOG', 'IMPORT')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT catalog_source_requires_service
        CHECK (source <> 'CATALOG' OR catalog_service_id IS NOT NULL)
);


-- Журнал отправки уведомлений о предстоящих списаниях
-- id              - уникальный идентификатор записи
-- subscription_id - идентификатор подписки
-- charge_date     - дата списания, о котором напоминаем пользователю
-- channel         - канал отправки уведомления (EMAIL или PUSH)
-- status          - статус отправки (PENDING - ожидает, SENT - отправлено)
-- attempts        - количество попыток отправки
-- last_error      - текст последней ошибки отправки, если она возникла
-- created_at      - дата и время создания записи
-- sent_at         - дата и время успешной отправки уведомления
--
-- Для одной подписки, даты списания и канала допускается
-- только одна запись в журнале уведомлений
-- При удалении подписки связанные записи журнала удаляются автоматически

CREATE TABLE notification_log (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    subscription_id BIGINT NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    charge_date DATE NOT NULL,
    channel VARCHAR(20) NOT NULL CHECK (channel IN ('EMAIL', 'PUSH')),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'SENT')),
    attempts INT NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    last_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at TIMESTAMPTZ,

    CONSTRAINT uq_notification_per_charge
        UNIQUE (subscription_id, charge_date, channel)
);


-- Индекс для получения подписок конкретного пользователя
-- с сортировкой и фильтрацией по дате следующего списания

CREATE INDEX idx_subscriptions_user_charge
    ON subscriptions (user_id, next_charge_date);


-- Частичный индекс для поиска активных подписок
-- с предстоящими списаниями планировщиком уведомлений.

CREATE INDEX idx_subscriptions_active_charge
    ON subscriptions (next_charge_date)
    WHERE status = 'ACTIVE';


-- Индекс для поиска подписок, связанных с конкретным сервисом каталога.

CREATE INDEX idx_subscriptions_catalog
    ON subscriptions (catalog_service_id);