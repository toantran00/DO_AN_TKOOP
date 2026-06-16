-- ============================================================
--  MOCK DATA: 16 books with real ISBNs for Open Library covers
--  Run this script in SQL Server Management Studio (SSMS)
--  against the LibraryDB1 database
-- ============================================================

-- Only insert if Books table is empty or has fewer than 5 books
IF (SELECT COUNT(*) FROM Books) < 5
BEGIN

INSERT INTO Books (bookId, title, author, isbn, publisher, publishYear, quantity, availableQuantity, price, category, location, description, status, createdAt)
VALUES
-- ── Lập trình / Công nghệ ──────────────────────────────────
('SACH0001', N'Clean Code: A Handbook of Agile Software Craftsmanship', N'Robert C. Martin', '9780132350884', N'Prentice Hall', 2008, 5, 5, 285000, N'Lập Trình', N'A1-01', N'Cuốn sách kinh điển dạy cách viết code sạch, dễ đọc và dễ bảo trì. Tác giả Robert Martin (Uncle Bob) chia sẻ các nguyên tắc, patterns và best practices giúp lập trình viên viết code tốt hơn.', 'AVAILABLE', GETDATE()),

('SACH0002', N'The Pragmatic Programmer: Your Journey to Mastery', N'David Thomas, Andrew Hunt', '9780135957059', N'Addison-Wesley', 2019, 4, 4, 320000, N'Lập Trình', N'A1-02', N'Cuốn sách hướng dẫn toàn diện cho lập trình viên muốn trở thành một pragmatic programmer chuyên nghiệp. Bao gồm các kỹ năng từ debugging đến project management.', 'AVAILABLE', GETDATE()),

('SACH0003', N'Design Patterns: Elements of Reusable Object-Oriented Software', N'Erich Gamma, Richard Helm', '9780201633610', N'Addison-Wesley', 1994, 3, 2, 350000, N'Lập Trình', N'A1-03', N'Cuốn sách kinh điển về Design Patterns - 23 mẫu thiết kế phần mềm hướng đối tượng. Đây là cuốn sách gối đầu giường của mọi lập trình viên OOP.', 'AVAILABLE', GETDATE()),

('SACH0004', N'Introduction to Algorithms', N'Thomas H. Cormen, Charles E. Leiserson', '9780262033848', N'MIT Press', 2009, 6, 6, 420000, N'Lập Trình', N'A1-04', N'Sách giáo khoa hàng đầu về thuật toán và cấu trúc dữ liệu. CLRS là tài liệu tham khảo không thể thiếu cho sinh viên khoa học máy tính.', 'AVAILABLE', GETDATE()),

-- ── Toán học / Khoa học ───────────────────────────────────
('SACH0005', N'Thinking, Fast and Slow', N'Daniel Kahneman', '9780374533557', N'Farrar, Straus and Giroux', 2011, 4, 3, 195000, N'Tâm Lý Học', N'B2-01', N'Cuốn sách về hai hệ thống tư duy của con người: hệ thống nhanh (trực giác) và hệ thống chậm (lý trí). Daniel Kahneman - nhà khoa học nhận giải Nobel Kinh tế - giải thích cách chúng ta ra quyết định.', 'AVAILABLE', GETDATE()),

('SACH0006', N'Sapiens: A Brief History of Humankind', N'Yuval Noah Harari', '9780062316097', N'Harper', 2015, 5, 5, 175000, N'Lịch Sử', N'B2-02', N'Từ thời kỳ Đồ đá đến thế kỷ 21, Sapiens khám phá hành trình loài người từ góc nhìn độc đáo. Harari phân tích cách Homo Sapiens chinh phục trái đất và định hình lịch sử nhân loại.', 'AVAILABLE', GETDATE()),

('SACH0007', N'A Brief History of Time', N'Stephen Hawking', '9780553380163', N'Bantam Books', 1988, 3, 3, 145000, N'Khoa Học', N'B3-01', N'Cuốn sách khoa học phổ biến nhất mọi thời đại của Stephen Hawking. Giải thích vũ trụ học, lỗ đen, và Big Bang theo cách dễ hiểu nhất cho đại chúng.', 'AVAILABLE', GETDATE()),

('SACH0008', N'The Great Gatsby', N'F. Scott Fitzgerald', '9780743273565', N'Scribner', 1925, 4, 4, 95000, N'Văn Học', N'C1-01', N'Tiểu thuyết kinh điển của văn học Mỹ thế kỷ 20, kể về cuộc đời hào nhoáng nhưng bi kịch của Jay Gatsby trong thời đại Roaring Twenties.', 'AVAILABLE', GETDATE()),

-- ── Kinh doanh / Quản lý ─────────────────────────────────
('SACH0009', N'The Lean Startup', N'Eric Ries', '9780307887894', N'Crown Business', 2011, 5, 4, 215000, N'Kinh Doanh', N'D1-01', N'Phương pháp luận Lean Startup giúp các startups xây dựng sản phẩm thành công bằng cách học hỏi liên tục từ phản hồi của khách hàng với chi phí tối thiểu.', 'AVAILABLE', GETDATE()),

('SACH0010', N'Zero to One: Notes on Startups, or How to Build the Future', N'Peter Thiel, Blake Masters', '9780804139021', N'Crown Business', 2014, 4, 4, 195000, N'Kinh Doanh', N'D1-02', N'Peter Thiel - đồng sáng lập PayPal và nhà đầu tư đầu tiên của Facebook - chia sẻ triết lý kinh doanh đột phá: Làm thế nào để tạo ra giá trị mới thực sự, không chỉ copy từ những gì đã tồn tại.', 'AVAILABLE', GETDATE()),

('SACH0011', N'Good to Great: Why Some Companies Make the Leap and Others Do Not', N'Jim Collins', '9780066620992', N'HarperBusiness', 2001, 3, 2, 230000, N'Kinh Doanh', N'D1-03', N'Jim Collins và nhóm nghiên cứu của ông khám phá ra những yếu tố giúp một số công ty bình thường trở thành vĩ đại, dựa trên nghiên cứu 5 năm với hàng nghìn dữ liệu.', 'AVAILABLE', GETDATE()),

-- ── Tâm lý / Kỹ năng sống ────────────────────────────────
('SACH0012', N'Atomic Habits: An Easy and Proven Way to Build Good Habits', N'James Clear', '9780735211292', N'Avery', 2018, 6, 6, 185000, N'Kỹ Năng Sống', N'E1-01', N'Hướng dẫn thiết thực về cách hình thành thói quen tốt và loại bỏ thói quen xấu. James Clear tổng hợp kiến thức từ sinh học, tâm lý học và khoa học thần kinh để tạo ra framework thực tế.', 'AVAILABLE', GETDATE()),

('SACH0013', N'The 7 Habits of Highly Effective People', N'Stephen R. Covey', '9781982137274', N'Simon & Schuster', 1989, 5, 5, 175000, N'Kỹ Năng Sống', N'E1-02', N'Cuốn sách về phát triển cá nhân bán chạy nhất mọi thời đại với hơn 40 triệu bản. Covey trình bày 7 thói quen nền tảng của những người thực sự hiệu quả trong cuộc sống và công việc.', 'AVAILABLE', GETDATE()),

-- ── Văn học Việt Nam / Nước ngoài ─────────────────────────
('SACH0014', N'Đắc Nhân Tâm', N'Dale Carnegie', '9786041001848', N'NXB Tổng hợp TP.HCM', 1936, 8, 7, 85000, N'Kỹ Năng Sống', N'E2-01', N'Cuốn sách kinh điển về nghệ thuật giao tiếp và đối nhân xử thế, được dịch ra hơn 50 thứ tiếng và đã giúp đỡ hàng triệu người trên thế giới thành công hơn trong cuộc sống.', 'AVAILABLE', GETDATE()),

('SACH0015', N'Nhà Giả Kim', N'Paulo Coelho', '9786041126534', N'NXB Văn học', 1988, 7, 7, 75000, N'Văn Học', N'C1-02', N'Tiểu thuyết nổi tiếng nhất của Paulo Coelho kể về Santiago - một cậu bé chăn cừu người Tây Ban Nha trong hành trình tìm kiếm kho báu và khám phá ra ý nghĩa cuộc đời mình.', 'AVAILABLE', GETDATE()),

('SACH0016', N'Artificial Intelligence: A Modern Approach', N'Stuart Russell, Peter Norvig', '9780134610993', N'Pearson', 2020, 4, 3, 580000, N'Lập Trình', N'A2-01', N'Sách giáo khoa hàng đầu về Trí tuệ nhân tạo, được sử dụng tại hơn 1500 trường đại học trên thế giới. Bao gồm toàn bộ các lĩnh vực của AI từ search algorithms đến machine learning và deep learning.', 'AVAILABLE', GETDATE());

PRINT N'Mock data inserted successfully: 16 books added.';
END
ELSE
BEGIN
    PRINT N'Books table already has data. Skipping mock data insertion.';
END
