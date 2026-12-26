-- creating a table for locker 

create DATABASE if not exists parcel_locker;
use parcel_locker;

-- locker
create table if not exists locker(
    id bigint auto_increment primary key,
    size enum('small','medium','large') not null,
    status enum('available','occupied') not null default 'available'
);



-- users


create table if not exists users(
    id bigint auto_increment primary key,
    name varchar(255) not null,
    email varchar(255) not null unique,
    phone varchar(15) not null unique,
    role enum('agent','resident','admin') not null default 'resident'
);

