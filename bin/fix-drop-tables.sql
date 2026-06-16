-- ============================================================
--  FIX SCRIPT: Chạy trong SSMS trước khi khởi động lại app
--  Database: Data-libra (hoặc LibraryDB tùy bạn đặt)
-- ============================================================

USE [Data-libra];  -- Đổi tên nếu bạn dùng tên khác
GO

-- 1. Xóa tất cả bảng cũ (theo đúng thứ tự khóa ngoại)
IF OBJECT_ID('dbo.Waitlist', 'U')          IS NOT NULL DROP TABLE dbo.Waitlist;
IF OBJECT_ID('dbo.InventoryRecords', 'U')  IS NOT NULL DROP TABLE dbo.InventoryRecords;
IF OBJECT_ID('dbo.InventorySessions', 'U') IS NOT NULL DROP TABLE dbo.InventorySessions;
IF OBJECT_ID('dbo.Penalties', 'U')         IS NOT NULL DROP TABLE dbo.Penalties;
IF OBJECT_ID('dbo.Reservations', 'U')      IS NOT NULL DROP TABLE dbo.Reservations;
IF OBJECT_ID('dbo.BorrowTickets', 'U')     IS NOT NULL DROP TABLE dbo.BorrowTickets;
IF OBJECT_ID('dbo.Books', 'U')             IS NOT NULL DROP TABLE dbo.Books;
IF OBJECT_ID('dbo.Readers', 'U')           IS NOT NULL DROP TABLE dbo.Readers;
IF OBJECT_ID('dbo.Users', 'U')             IS NOT NULL DROP TABLE dbo.Users;

PRINT 'Đã xóa tất cả bảng cũ. Khởi động lại app để Hibernate tạo lại.';
GO
