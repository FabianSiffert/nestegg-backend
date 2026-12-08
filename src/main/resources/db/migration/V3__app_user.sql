create table app_user (
    id           uuid primary key,
    firebase_uid varchar(128) not null unique,
    created_at   timestamptz  not null default now()
);
