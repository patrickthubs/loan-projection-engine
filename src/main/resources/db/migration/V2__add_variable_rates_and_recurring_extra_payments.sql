alter table loan_projection
    add column total_fees numeric(19, 2) not null default 0.00;

alter table loan_projection
    add column total_extra_payments numeric(19, 2) not null default 0.00;

alter table schedule_entry
    add column applied_annual_interest_rate numeric(7, 4) not null default 0.0000;

create table recurring_extra_payment (
    id uuid primary key,
    projection_id uuid not null references loan_projection (id) on delete cascade,
    amount numeric(19, 2) not null,
    start_date date not null,
    end_date date,
    recurrence_frequency varchar(32) not null,
    description varchar(120)
);

create table interest_rate_adjustment (
    id uuid primary key,
    projection_id uuid not null references loan_projection (id) on delete cascade,
    effective_date date not null,
    annual_interest_rate numeric(7, 4) not null
);

create index idx_recurring_extra_payment_projection_id on recurring_extra_payment (projection_id);
create index idx_recurring_extra_payment_start_date on recurring_extra_payment (start_date);
create index idx_interest_rate_adjustment_projection_id on interest_rate_adjustment (projection_id);
create index idx_interest_rate_adjustment_effective_date on interest_rate_adjustment (effective_date);
