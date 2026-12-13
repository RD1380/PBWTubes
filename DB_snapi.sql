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

INSERT INTO Users (Email, Username, Fullname, Password, Role) VALUES
('admin.snapi@gmail.com', 'admin_snapi', 'Admin Snapi', 'hash_admin123', '1'),
('budi.santoso@gmail.com', 'budisantoso', 'Budi Santoso', 'hash_budi123', '0'),
('siti.rahma@gmail.com', 'sitirahma', 'Siti Rahmawati', 'hash_siti123', '0'),
('andi.wijaya@gmail.com', 'andiwijaya', 'Andi Wijaya', 'hash_andi123', '0'),
('dewi.lestari@gmail.com', 'dewilestari', 'Dewi Lestari', 'hash_dewi123', '0');

INSERT INTO Tag (Nama_Tag) VALUES
('alam'),	--1
('kuliner'),--2
('travel'),	--3
('kopi'),	--4
('senja'),	--5
('kota'),	--6
('kucing'),	--7
('pantai'),	--8
('gunung'),	--9
('hobi'),	--10
('kota');	--11

INSERT INTO Postingan (Id_User, Foto, Deskripsi) VALUES
(2, 'img/foto_01.jpg', 'Menikmati suasana sore di pinggir pantai sambil menunggu matahari terbenam.'),
(3, 'img/foto_02.jpg', 'Secangkir kopi hangat untuk memulai hari.'),
(4, 'img/foto_03.jpg', 'Pemandangan dari puncak gunung.'),
(5, 'img/foto_04.jpg', 'Makan siang biasa tapi rasanya luar biasa.'),
(2, 'img/foto_05.jpg', 'Lampu-lampu kota di malam hari selalu memukau.'),
(3, 'img/foto_06.jpg', 'Kucing kesayangan lagi santai di teras rumah.'),
(4, 'img/foto_07.jpg', 'Jalan-jalan santai menikmati udara sejuk.'),
(5, 'img/foto_08.jpg', 'Langit senja hari ini.'),
(2, 'img/foto_09.jpg', 'Eksplorasi tempat baru di akhir pekan bareng teman-teman.'),
(3, 'img/foto_10.jpg', 'Ngopi sore ditemani gorengan');

INSERT INTO Post_Tag (Id_Postingan, Id_Tag) VALUES
(1, 1), (1, 5), (1, 8), -- Post 1: alam, senja, pantai
(2, 2), (2, 4),         -- Post 2: kuliner, kopi
(3, 1), (3, 3), (3, 9), -- Post 3: alam, travel, gunung
(4, 2),                 -- Post 4: kuliner
(5, 6),                 -- Post 5: kota
(6, 7), (6, 10),        -- Post 6: kucing, hobi
(7, 1), (7, 3),         -- Post 7: alam, travel
(8, 1), (8, 5),         -- Post 8: alam, senja
(9, 3), (9, 8),         -- Post 9: travel, pantai
(10, 4), (10, 10);      -- Post 10: kopi, hobi

INSERT INTO Liked (Id_Postingan, Id_User) VALUES
(1, 3), (1, 4), (1, 5),
(2, 2), (2, 5),
(3, 2), (3, 3), (3, 5),
(4, 2), (4, 4),
(5, 3),
(6, 2), (6, 4), (6, 5),
(7, 5),
(8, 2), (8, 3),
(9, 4),
(10, 2), (10, 4);