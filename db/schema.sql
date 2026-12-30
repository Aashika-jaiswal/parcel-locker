-- creating a table for locker 

create DATABASE if not exists parcel_locker;
use parcel_locker;

-- locker
create table if not exists locker(
    id bigint auto_increment primary key,
    size enum('small','medium','large') not null,
    status enum('available','occupied') not null default 'available',
    index idx_locker_size_status (size, status)
);



-- users


create table if not exists users(
    id bigint auto_increment primary key,
    name varchar(255) not null,
    email varchar(255) not null unique,
    phone varchar(15) not null unique,
    role enum('agent','resident','admin') not null default 'resident'
);



-- parcel
create table if not exists parcel(
    id bigint auto_increment primary key,
    recipient_id bigint not null,
    agent_id bigint not null,
    locker_id bigint not null,
    status enum('waiting','collected','expired') not null default 'waiting',
    dropped_at datetime not null,
    picked_up_at datetime null,
    foreign key (recipient_id) references users(id),
    foreign key (agent_id) references users(id),
    foreign key (locker_id) references locker(id)
);


-- pickup code

create table if not exists pickup_code(
    id bigint auto_increment primary key,
    parcel_id bigint not null unique,     -- one code per parcel
    code_hash varchar(100) not null,
    expires_at datetime not null,
    attempts int not null default 0,
    foreign key (parcel_id) references parcel(id)
);


-- payment

create table payment(
    id bigint auto_increment primary key,
    parcel_id bigint not null,
    days int not null comment 'extra days in locker',
    amount decimal(10,2)not null,
    status enum('success', 'refund_pending','refunded') not null default 'refund_pending',
    created_at datetime not null default current_timestamp,
    foreign key (parcel_id) references parcel(id)
);