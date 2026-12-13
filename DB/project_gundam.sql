USE master;
GO

IF DB_ID(N'project_gundam') IS NOT NULL
BEGIN
    ALTER DATABASE project_gundam SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE project_gundam;
END
GO

CREATE DATABASE project_gundam;
GO

USE project_gundam;
GO

CREATE TABLE Categories (
    Id NVARCHAR(20) NOT NULL PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL,
    Description NVARCHAR(255) NULL
);
GO

CREATE TABLE Products (
    Id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    Name NVARCHAR(150) NOT NULL,
    Image NVARCHAR(255) NULL,
    Price FLOAT NOT NULL,
    StockQuantity INT NOT NULL CONSTRAINT DF_Products_StockQuantity DEFAULT 10,
    Description NVARCHAR(500) NULL,
    Active BIT NOT NULL CONSTRAINT DF_Products_Active DEFAULT 1,
    CategoryId NVARCHAR(20) NOT NULL,
    CONSTRAINT FK_Products_Categories FOREIGN KEY (CategoryId) REFERENCES Categories(Id)
);
GO

CREATE TABLE Staffs (
    Id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    FullName NVARCHAR(100) NOT NULL,
    Email NVARCHAR(100) NOT NULL,
    Specialty NVARCHAR(100) NOT NULL,
    Active BIT NOT NULL CONSTRAINT DF_Staffs_Active DEFAULT 1
);
GO

CREATE TABLE Accounts (
    Id INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    Username NVARCHAR(50) NOT NULL UNIQUE,
    Password NVARCHAR(100) NOT NULL,
    Fullname NVARCHAR(100) NOT NULL,
    Email NVARCHAR(100) NOT NULL UNIQUE,
    Phone NVARCHAR(20) NULL,
    Role NVARCHAR(20) NOT NULL,
    Active BIT NOT NULL CONSTRAINT DF_Accounts_Active DEFAULT 1
);
GO

CREATE TABLE Invoices (
    Id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    AccountId INT NOT NULL,
    Username NVARCHAR(50) NOT NULL,
    InvoiceDate DATE NOT NULL CONSTRAINT DF_Invoices_InvoiceDate DEFAULT (GETDATE()),
    Status NVARCHAR(30) NOT NULL CONSTRAINT DF_Invoices_Status DEFAULT N'NEW',
    ShippingAddress NVARCHAR(255) NULL,
    Note NVARCHAR(255) NULL,
    CONSTRAINT FK_Invoices_Accounts FOREIGN KEY (AccountId) REFERENCES Accounts(Id)
);
GO

CREATE TABLE InvoiceDetails (
    Id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    InvoiceId BIGINT NOT NULL,
    ProductId INT NOT NULL,
    StaffId INT NOT NULL,
    Price FLOAT NOT NULL,
    Quantity INT NOT NULL CONSTRAINT DF_InvoiceDetails_Quantity DEFAULT 1,
    DeliveryDate DATE NOT NULL,
    DeliverySlot NVARCHAR(20) NOT NULL,
    Paid BIT NOT NULL CONSTRAINT DF_InvoiceDetails_Paid DEFAULT 0,
    CONSTRAINT FK_InvoiceDetails_Invoices FOREIGN KEY (InvoiceId) REFERENCES Invoices(Id) ON DELETE CASCADE,
    CONSTRAINT FK_InvoiceDetails_Products FOREIGN KEY (ProductId) REFERENCES Products(Id),
    CONSTRAINT FK_InvoiceDetails_Staffs FOREIGN KEY (StaffId) REFERENCES Staffs(Id)
);
GO

-- Dữ liệu mẫu
INSERT INTO Categories (Id, Name, Description) VALUES
(N'BANDAI', N'Bandai Gunpla & Model Kit', N'Mô hình lắp ráp chính hãng Bandai (HG, RG, MG, PG)'),
(N'3RD_PARTY', N'Third-Party & Mecha', N'Mô hình cơ giáp hãng thứ ba: Motor Nuclear, SNAA, Moshow...'),
(N'TOKUSATSU', N'Tokusatsu & Collectibles', N'DX / CSM Driver, figure và phụ kiện Tokusatsu'),
(N'TOOLS', N'Dụng cụ & Sơn mô hình', N'Kềm cắt, nhám, sơn Mr. Hobby, Tamiya, Gaia...');
GO

INSERT INTO Staffs (FullName, Email, Specialty, Active) VALUES
(N'Lê Thanh Hải', N'hailtpy00430@fpt.edu.vn', N'Kiểm hàng MG/PG & Điều phối đơn', 1),
(N'Trần Minh Khoa', N'khoatm.devhobby@gmail.com', N'Đóng gói Gunpla & Chống sốc', 1),
(N'Nguyễn Hoàng Nam', N'namnh.devhobby@gmail.com', N'Hỗ trợ đơn Tokusatsu & Dụng cụ', 1);
GO

INSERT INTO Accounts (Username, Password, Fullname, Email, Phone, Role, Active) VALUES
(N'admin', N'123456', N'Quản trị DEV HOBBY', N'admin@devhobby.vn', N'0584477051', N'ADMIN', 1),
(N'customer1', N'123456', N'Nguyễn Văn Builder', N'customer1@devhobby.vn', N'0877123456', N'CUSTOMER', 1),
(N'locked_user', N'123456', N'Tài khoản bị khóa', N'locked@devhobby.vn', N'0900000000', N'CUSTOMER', 0);
GO

INSERT INTO Products (Name, Image, Price, StockQuantity, Description, Active, CategoryId) VALUES
(N'PG Unleashed RX-78-2 Gundam', N'/images/Pg_cu.webp', 6850000, 8, N'Perfect Grade Unleashed tỉ lệ 1/60 chi tiết khung xương đỉnh cao.', 1, N'BANDAI'),
(N'Motor Nuclear MNP-XH15 Lü Bu', N'/images/MNP-XH15-lubu.jpg', 1450000, 15, N'Mô hình cơ giáp kim loại tỉ lệ 1/72 kèm ngựa Xích Thố.', 1, N'3RD_PARTY'),
(N'RG 1/144 Star Build Strike Gundam', N'/images/rg-star-build-strike.webp', 890000, 20, N'Real Grade tỉ lệ 1/144 kèm Plavsky Wing hiệu ứng cực đẹp.', 1, N'BANDAI'),
(N'HGIBO 1/144 Gundam Barbatos Lupus', N'/images/hg-barbatos-lupus.jpg', 420000, 25, N'High Grade Iron-Blooded Orphans kèm kiếm Mace.', 1, N'BANDAI'),
(N'Tamiya Basic File Set & Nipper', N'/images/logo.png', 550000, 30, N'Bộ dụng cụ cắt và mài ba via hỗ trợ lắp ráp sạch sẽ.', 1, N'TOOLS'),
(N'DX Kamen Rider Belt Collector Set', N'/images/logo2.png', 2150000, 10, N'Bộ thắt lưng biến thân và phụ kiện sưu tầm Tokusatsu.', 1, N'TOKUSATSU'),
(N'MG 1/100 Strike Freedom Gundam', N'/images/LOGO.jpg', 1380000, 12, N'Master Grade tỉ lệ 1/100 với hệ thống cánh Super DRAGOON.', 1, N'BANDAI');
GO

INSERT INTO Invoices (AccountId, Username, InvoiceDate, Status, ShippingAddress, Note) VALUES
(2, N'customer1', CAST(GETDATE() AS DATE), N'CONFIRMED', N'Quy Nhơn, Gia Lai', N'Giao giờ hành chính, đóng gói kỹ hộp kit'),
(2, N'customer1', CAST(DATEADD(DAY, -2, GETDATE()) AS DATE), N'DONE', N'Phù Mỹ, Gia Lai', N'Đã thanh toán VietQR BIDV');
GO

INSERT INTO InvoiceDetails (InvoiceId, ProductId, StaffId, Price, Quantity, DeliveryDate, DeliverySlot, Paid) VALUES
(1, 3, 1, 890000, 1, CAST(DATEADD(DAY, 2, GETDATE()) AS DATE), N'09:00 - 11:00', 0),
(2, 4, 2, 420000, 2, CAST(DATEADD(DAY, -1, GETDATE()) AS DATE), N'14:00 - 16:00', 1);
GO