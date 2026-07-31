create table if not exists users (
    id uuid primary key,
    email varchar(255) unique,
    display_name varchar(120),
    timezone varchar(64),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create table if not exists user_profiles (
    id uuid primary key,
    user_id uuid not null references users(id),
    height_cm int not null,
    initial_weight_kg numeric(6,2) not null,
    occupation varchar(120),
    primary_goal varchar(120),
    preferences jsonb not null default '{}',
    risk_flags jsonb not null default '{}'
);

create table if not exists body_metrics (
    id uuid primary key,
    user_id uuid not null references users(id),
    recorded_date date not null,
    weight_kg numeric(6,2) not null,
    body_fat_percent numeric(5,2),
    waist_cm numeric(6,2),
    bmi numeric(5,2),
    source varchar(60) not null default 'manual'
);

create table if not exists daily_tasks (
    id uuid primary key,
    user_id uuid not null references users(id),
    task_date date not null,
    title varchar(160) not null,
    task_type varchar(60) not null,
    difficulty int not null,
    status varchar(40) not null,
    metadata jsonb not null default '{}'
);

create table if not exists agent_memories (
    id uuid primary key,
    user_id uuid not null references users(id),
    memory_type varchar(80) not null,
    content text not null,
    importance numeric(4,2) not null default 0.5,
    source varchar(80) not null,
    created_at timestamp not null default now()
);

create table if not exists reports (
    id uuid primary key,
    user_id uuid not null references users(id),
    report_type varchar(40) not null,
    period_start date not null,
    period_end date not null,
    content_md text not null,
    file_url varchar(500)
);
