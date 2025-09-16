
create table if not exists book (
    id uuid primary key,
    title varchar(255) not null,
    author varchar(255),
    publisher varchar(255),
    condition_label varchar(50),
    price_cents integer
    );
