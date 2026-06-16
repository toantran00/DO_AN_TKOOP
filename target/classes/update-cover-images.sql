-- ============================================================
--  CẬP NHẬT ẢNH BÌA cho sách trong DB
--  Chạy script này trong SSMS trên database LibraryDB1
--  Mỗi UPDATE khớp theo từ khóa trong title
-- ============================================================

-- Java
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780596007126-L.jpg'
WHERE title LIKE N'%Java%' AND category LIKE N'%Lập%'
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Cấu Trúc Dữ Liệu / Giải Thuật / Thuật Toán
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780262033848-L.jpg'
WHERE (title LIKE N'%Cấu Trúc%' OR title LIKE N'%Giải Thuật%' OR title LIKE N'%Thuật Toán%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Spring Boot / Spring Framework
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9781617294945-L.jpg'
WHERE title LIKE N'%Spring%'
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- SQL / Cơ Sở Dữ Liệu / CSDL / Database
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780078022159-L.jpg'
WHERE (title LIKE N'%SQL%' OR title LIKE N'%Cơ Sở Dữ Liệu%' OR title LIKE N'%CSDL%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Mạng / TCP/IP / Network
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780132126953-L.jpg'
WHERE (title LIKE N'%Mạng%' OR title LIKE N'%TCP%' OR title LIKE N'%Network%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- AI / Trí Tuệ Nhân Tạo / Machine Learning / Deep Learning
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780262035613-L.jpg'
WHERE (title LIKE N'%Trí Tuệ%' OR title LIKE N'%AI%' OR title LIKE N'%Machine Learning%' OR title LIKE N'%Deep Learning%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Python
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9781593279288-L.jpg'
WHERE title LIKE N'%Python%'
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Kiến Trúc Máy Tính / Phần Cứng / Tổ Chức Máy Tính
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780124077263-L.jpg'
WHERE (title LIKE N'%Kiến Trúc%' OR title LIKE N'%Tổ Chức Máy%' OR title LIKE N'%Phần Cứng%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- OOP / Hướng Đối Tượng / C++ / Object-Oriented
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780132774598-L.jpg'
WHERE (title LIKE N'%Hướng Đối Tượng%' OR title LIKE N'%OOP%' OR title LIKE N'%C++%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Bảo Mật / An Toàn / Cryptography / Security
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780134444284-L.jpg'
WHERE (title LIKE N'%Bảo Mật%' OR title LIKE N'%An Toàn%' OR title LIKE N'%Cryptography%' OR title LIKE N'%Security%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Android / iOS / Mobile / Ứng Dụng Di Động
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780135261125-L.jpg'
WHERE (title LIKE N'%Android%' OR title LIKE N'%iOS%' OR title LIKE N'%Di Động%' OR title LIKE N'%Mobile%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Toán học / Calculus / Giải Tích / Đại Số
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9781285741550-L.jpg'
WHERE (title LIKE N'%Toán%' OR title LIKE N'%Giải Tích%' OR title LIKE N'%Đại Số%' OR title LIKE N'%Calculus%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Xác Suất / Thống Kê / Probability
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780321500465-L.jpg'
WHERE (title LIKE N'%Xác Suất%' OR title LIKE N'%Thống Kê%' OR title LIKE N'%Probability%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Hệ Điều Hành / Operating System / OS
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9780133594690-L.jpg'
WHERE (title LIKE N'%Hệ Điều Hành%' OR title LIKE N'%Operating%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Lập Trình Web / HTML / CSS / JavaScript
UPDATE Books SET cover_image = 'https://covers.openlibrary.org/b/isbn/9781491950296-L.jpg'
WHERE (title LIKE N'%Web%' OR title LIKE N'%HTML%' OR title LIKE N'%JavaScript%')
  AND (cover_image IS NULL OR LTRIM(RTRIM(cover_image)) = '');

-- Kiểm tra kết quả
SELECT bookId, title, category,
       CASE WHEN cover_image IS NOT NULL AND LTRIM(RTRIM(cover_image)) <> '' 
            THEN N'✓ Có ảnh' ELSE N'✗ Chưa có ảnh' END AS [Ảnh bìa]
FROM Books
ORDER BY category, title;
