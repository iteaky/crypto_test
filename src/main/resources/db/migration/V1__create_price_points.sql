create table if not exists price_points (
    id bigserial primary key,
    symbol varchar(12) not null,
    ts timestamp with time zone not null,
    price numeric(18,8) not null
);

create index if not exists idx_price_points_symbol_ts on price_points(symbol, ts);
create index if not exists idx_price_points_ts on price_points(ts);
