-- creating a table for locker 

create DATABASE if not exists parcel_locker;
use parcel_locker;

-- locker
create table locker(
    id bigint auto_increment primary key,
    size enum('small','medium','large') not null,
    status enum('available','occupied') not null default 'available'
);


