DROP TABLE IF EXISTS data;

create table data
(
    date        timestamp primary key default now(),
    temperature double precision not null,
    humidity    double precision not null
);