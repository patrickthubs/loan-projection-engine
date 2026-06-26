create table loan_projection (
    id uuid primary key,
    principal numeric(19, 2) not null,
    annual_interest_rate numeric(7, 4) not null,
    term_months integer not null,
    repayment_frequency varchar(32) not null,
    start_date date not null,
    origination_fee numeric(19, 2) not null,
    monthly_service_fee numeric(19, 2) not null,
    periodic_installment numeric(19, 2) not null,
    total_repayment numeric(19, 2) not null,
    total_interest numeric(19, 2) not null,
    projected_payoff_date date not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

create table extra_payment (
    id uuid primary key,
    projection_id uuid not null references loan_projection (id) on delete cascade,
    amount numeric(19, 2) not null,
    payment_date date not null,
    description varchar(120)
);

create table schedule_entry (
    id uuid primary key,
    projection_id uuid not null references loan_projection (id) on delete cascade,
    installment_number integer not null,
    payment_date date not null,
    opening_balance numeric(19, 2) not null,
    scheduled_payment_amount numeric(19, 2) not null,
    extra_payment_amount numeric(19, 2) not null,
    total_payment_amount numeric(19, 2) not null,
    principal_portion numeric(19, 2) not null,
    interest_portion numeric(19, 2) not null,
    closing_balance numeric(19, 2) not null
);

create index idx_extra_payment_projection_id on extra_payment (projection_id);
create index idx_extra_payment_payment_date on extra_payment (payment_date);
create index idx_schedule_entry_projection_installment on schedule_entry (projection_id, installment_number);
create index idx_loan_projection_created_at on loan_projection (created_at);

