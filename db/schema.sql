-- creating a table for locker 

create DATABASE if not exists parcel_locker;
use parcel_locker;

-- locker
create table locker(
    id bigint auto_increment primary key,
    size enum('small','medium','large') not null,
    status enum('available','occupied') not null default 'available'
);

-- tables for parcels 

create table parcels(
    parcel_id bigint auto_increment primary key,
    locker_id bigint not null,
    foreign key (locker_id) references locker(id),
    status enum('pending','delivered') not null default 'pending',
    created_at timestamp default current_timestamp
       
);

