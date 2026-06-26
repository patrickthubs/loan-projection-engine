alter table interest_rate_adjustment
    add column strategy varchar(32) not null default 'RECALCULATE_PAYMENT';

