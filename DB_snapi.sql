create database snapi;

CREATE TABLE Users(
	Id_User serial not null primary key,
	Email varchar(100) not null unique,
	Username varchar (100) not null unique,
	Fullname varchar(100) not null,
	Password varchar(255)not null,
	Role char(1) not null check(role IN('0','1'))
	-- 0 artinya user public, 1 berarti admin
);

CREATE TABLE Tag(
	Id_Tag serial primary key,
	Nama_Tag varchar(10)not null unique
);

CREATE TABLE Postingan(
	Id_Postingan serial primary key,
	Id_User int references Users(Id_User) not null on delete cascade,
	Foto varchar(255) not null,
	Deskripsi varchar(120) null
);

CREATE TABLE Post_Tag(
	Id_Postingan int references Postingan(Id_Postingan) not null on delete cascade,
	Id_Tag int references Tag(Id_Tag)not null on delete cascade,
	Primary key (Id_Postingan, Id_Tag)
);

CREATE TABLE Liked(
	Id_Postingan int references Postingan(Id_Postingan) not null on delete cascade,
	Id_User int references Users(Id_User) not null on delete cascade,
	Primary key (Id_Postingan, Id_User)
);