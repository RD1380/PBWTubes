Create Database snapi
use snapi
Go

CREATE TABLE Pengguna(
	-- Id_Pengguna int identity (1,1) not null primary key,
	Email varchar(100)primary key,
	Username varchar (100) not null unique,
	Fullname varchar(100) not null,
	Password varchar(255)not null,
	-- role char(1) not null check(role IN('0','1'))
	-- 0 artinya user public, 1 berarti admin
);

create table Admin(
	Id_admin int identity(1,1) not null primary key,
	Username  varchar(100) foreign key references Pengguna(Username)
);

create table Publik(
	Id_Publik int identity(1,1) primary key not null,
	username varchar(100) foreign key references Pengguna(Username)
);

create table Foto(
	Id_Foto int identity (1,1) primary key,
	Nama_Foto varchar(50) not null,
);

create table Postingan(
	Id_Postingan int identity(1,1) primary key,
	Id_Publik int foreign key references Publik(Id_Publik) not null,
	Id_Foto int foreign key references Foto(Id_Foto) not null,
	Deskripsi varchar(120) null,
	Id_Tag int
);

Create table liked(
	Id_Postingan int foreign key references Postingan(Id_Postingan) not null,
	Id_Publik int foreign key references Publik(Id_Publik) not null
);

create table tag(
	Id_Tag int identity(1,1) primary key,
	Nama varchar
);

