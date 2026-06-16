-- ============================================================
--  LIBRARY MANAGEMENT SYSTEM - SQL Server (SSMS) Script
--  Chạy script này trong SSMS để tạo database LibraryDB
--  JPA (ddl-auto=update) sẽ tự tạo bảng khi khởi động app
-- ============================================================

-- 1. Tạo database
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'LibraryDB')
BEGIN
    CREATE DATABASE LibraryDB;
    PRINT 'Database LibraryDB created.';
END
GO

USE LibraryDB;
GO

-- 2. (Tuỳ chọn) Xóa bảng nếu muốn reset hoàn toàn
/*
DROP TABLE IF EXISTS Waitlist;
DROP TABLE IF EXISTS InventoryRecords;
DROP TABLE IF EXISTS InventorySessions;
DROP TABLE IF EXISTS Penalties;
DROP TABLE IF EXISTS Reservations;
DROP TABLE IF EXISTS BorrowTickets;
DROP TABLE IF EXISTS Books;
DROP TABLE IF EXISTS Readers;
DROP TABLE IF EXISTS Users;
*/

-- ============================================================
-- NOTE: Khi chạy ứng dụng Spring Boot lần đầu với
--       spring.jpa.hibernate.ddl-auto=update
--       Hibernate sẽ tự động tạo tất cả các bảng bên dưới
--       và DataInitializer.java sẽ chèn dữ liệu mẫu.
-- ============================================================

-- Cấu trúc bảng (để tham khảo, Hibernate sẽ tự tạo):
/*
CREATE TABLE Users (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    username    NVARCHAR(50)  NOT NULL UNIQUE,
    password    NVARCHAR(255) NOT NULL,
    email       NVARCHAR(100),
    full_name   NVARCHAR(150),
    phone       NVARCHAR(20),
    role        NVARCHAR(20)  NOT NULL DEFAULT 'USER',
    enabled     BIT           NOT NULL DEFAULT 1,
    created_at  DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE Readers (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    reader_id       NVARCHAR(20)  NOT NULL UNIQUE,
    full_name       NVARCHAR(150) NOT NULL,
    email           NVARCHAR(100),
    phone           NVARCHAR(20),
    address         NVARCHAR(255),
    card_status     NVARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    debt            DECIMAL(18,2) NOT NULL DEFAULT 0,
    card_expiry_date DATE,
    created_at      DATETIME2     DEFAULT GETDATE(),
    user_id         BIGINT        REFERENCES Users(id)
);

CREATE TABLE Books (
    id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    book_id             NVARCHAR(20)  NOT NULL UNIQUE,
    title               NVARCHAR(255) NOT NULL,
    author              NVARCHAR(150),
    isbn                NVARCHAR(50)  UNIQUE,
    publisher           NVARCHAR(150),
    publish_year        INT,
    quantity            INT           NOT NULL DEFAULT 0,
    available_quantity  INT           NOT NULL DEFAULT 0,
    price               DECIMAL(18,2),
    category            NVARCHAR(100),
    location            NVARCHAR(100),
    description         NVARCHAR(MAX),
    cover_image         NVARCHAR(255),
    status              NVARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    created_at          DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE BorrowTickets (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    borrow_ticket_id NVARCHAR(20)  NOT NULL UNIQUE,
    reader_id       BIGINT        REFERENCES Readers(id),
    book_id         BIGINT        REFERENCES Books(id),
    librarian_id    BIGINT        REFERENCES Users(id),
    borrow_date     DATE          NOT NULL,
    due_date        DATE          NOT NULL,
    return_date     DATE,
    status          NVARCHAR(20)  NOT NULL DEFAULT 'BORROWING',
    notes           NVARCHAR(500),
    created_at      DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE Reservations (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    reservation_id  NVARCHAR(20)  NOT NULL UNIQUE,
    reader_id       BIGINT        REFERENCES Readers(id),
    book_id         BIGINT        REFERENCES Books(id),
    reservation_date DATE         NOT NULL,
    expiry_date     DATE,
    status          NVARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    notes           NVARCHAR(500),
    processed_by    BIGINT        REFERENCES Users(id),
    created_at      DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE Penalties (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    penalty_id      NVARCHAR(20)  NOT NULL UNIQUE,
    borrow_ticket_id BIGINT       REFERENCES BorrowTickets(id),
    reader_id       BIGINT        REFERENCES Readers(id),
    book_id         BIGINT        REFERENCES Books(id),
    overdue_days    INT           NOT NULL DEFAULT 0,
    overdue_rate    DECIMAL(18,2) NOT NULL DEFAULT 2000,
    overdue_fine    DECIMAL(18,2) NOT NULL DEFAULT 0,
    damage_level    NVARCHAR(20)  NOT NULL DEFAULT 'NONE',
    compensation_fee DECIMAL(18,2) NOT NULL DEFAULT 0,
    total_fine      DECIMAL(18,2) NOT NULL DEFAULT 0,
    status          NVARCHAR(20)  NOT NULL DEFAULT 'UNPAID',
    reason          NVARCHAR(500),
    penalty_date    DATE,
    confirmed_by    BIGINT        REFERENCES Users(id),
    created_at      DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE InventorySessions (
    id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    session_id          NVARCHAR(20)  NOT NULL UNIQUE,
    session_name        NVARCHAR(255),
    start_date          DATETIME2,
    end_date            DATETIME2,
    status              NVARCHAR(20)  NOT NULL DEFAULT 'IN_PROGRESS',
    is_draft            BIT           DEFAULT 0,
    notes               NVARCHAR(500),
    total_books_checked INT           DEFAULT 0,
    discrepancy_count   INT           DEFAULT 0,
    created_by          BIGINT        REFERENCES Users(id),
    created_at          DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE InventoryRecords (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    inventory_id    NVARCHAR(20)  NOT NULL UNIQUE,
    session_id      BIGINT        REFERENCES InventorySessions(id),
    book_id         BIGINT        REFERENCES Books(id),
    check_status    NVARCHAR(20)  NOT NULL DEFAULT 'FOUND',
    location        NVARCHAR(100),
    new_location    NVARCHAR(100),
    damage_notes    NVARCHAR(500),
    discrepancy_type NVARCHAR(20) NOT NULL DEFAULT 'NONE',
    checked_by      BIGINT        REFERENCES Users(id),
    checked_at      DATETIME2     DEFAULT GETDATE()
);

CREATE TABLE Waitlist (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    waitlist_id NVARCHAR(20)  NOT NULL UNIQUE,
    reader_id   BIGINT        REFERENCES Readers(id),
    book_id     BIGINT        REFERENCES Books(id),
    request_date DATE         NOT NULL,
    position    INT           DEFAULT 0,
    status      NVARCHAR(20)  NOT NULL DEFAULT 'WAITING',
    created_at  DATETIME2     DEFAULT GETDATE()
);
*/

PRINT 'LibraryDB is ready. Run the Spring Boot application to auto-create tables and seed data.';
GO
