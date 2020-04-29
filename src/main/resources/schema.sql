-- =============================================
-- Library Management System - Schema Extensions
-- =============================================
-- This file contains additional schema definitions
-- that extend the auto-generated JPA schema.
-- It will be executed after Hibernate creates the base tables.

-- =============================================
-- Additional Indexes for Performance
-- =============================================

-- Index for faster book searches by title
CREATE INDEX IF NOT EXISTS idx_book_title_lower ON books (LOWER(title));

-- Index for faster book searches by status and availability
CREATE INDEX IF NOT EXISTS idx_book_status_copies ON books (status, available_copies);

-- Index for author name searches
CREATE INDEX IF NOT EXISTS idx_author_fullname ON authors (first_name, last_name);

-- Index for category hierarchy queries
CREATE INDEX IF NOT EXISTS idx_category_hierarchy ON categories (hierarchy_path);

-- =============================================
-- Views for Common Queries
-- =============================================

-- View for available books with category and publisher info
CREATE VIEW IF NOT EXISTS vw_available_books AS
SELECT 
    b.id,
    b.isbn,
    b.title,
    b.subtitle,
    b.language,
    b.page_count,
    b.publication_date,
    b.price,
    b.available_copies,
    b.total_copies,
    b.location,
    b.book_format,
    c.name AS category_name,
    c.code AS category_code,
    p.name AS publisher_name,
    p.code AS publisher_code
FROM books b
LEFT JOIN categories c ON b.category_id = c.id
LEFT JOIN publishers p ON b.publisher_id = p.id
WHERE b.status = 'AVAILABLE' 
  AND b.available_copies > 0 
  AND b.is_active = true;

-- View for book statistics by category
CREATE VIEW IF NOT EXISTS vw_category_stats AS
SELECT 
    c.id AS category_id,
    c.name AS category_name,
    c.code AS category_code,
    c.hierarchy_path,
    COUNT(b.id) AS total_books,
    SUM(b.total_copies) AS total_copies,
    SUM(b.available_copies) AS available_copies,
    AVG(b.price) AS avg_price
FROM categories c
LEFT JOIN books b ON c.id = b.category_id AND b.is_active = true
WHERE c.is_active = true
GROUP BY c.id, c.name, c.code, c.hierarchy_path;

-- View for author statistics
CREATE VIEW IF NOT EXISTS vw_author_stats AS
SELECT 
    a.id AS author_id,
    a.first_name,
    a.last_name,
    a.pen_name,
    a.primary_genre,
    COUNT(ba.book_id) AS book_count,
    COUNT(CASE WHEN ba.role = 'PRIMARY_AUTHOR' THEN 1 END) AS primary_author_count,
    COUNT(CASE WHEN ba.role = 'CO_AUTHOR' THEN 1 END) AS co_author_count
FROM authors a
LEFT JOIN book_authors ba ON a.id = ba.author_id
WHERE a.is_active = true
GROUP BY a.id, a.first_name, a.last_name, a.pen_name, a.primary_genre;

-- View for publisher statistics
CREATE VIEW IF NOT EXISTS vw_publisher_stats AS
SELECT 
    p.id AS publisher_id,
    p.name AS publisher_name,
    p.code AS publisher_code,
    p.country,
    p.publisher_type,
    COUNT(b.id) AS total_books,
    SUM(b.total_copies) AS total_copies,
    COUNT(DISTINCT c.id) AS category_count
FROM publishers p
LEFT JOIN books b ON p.id = b.publisher_id AND b.is_active = true
LEFT JOIN categories c ON b.category_id = c.id
WHERE p.is_active = true AND p.status = 'ACTIVE'
GROUP BY p.id, p.name, p.code, p.country, p.publisher_type;

-- =============================================
-- Stored Procedures (H2 Compatible)
-- =============================================

-- Note: H2 database has limited stored procedure support.
-- These would be implemented as proper stored procedures in MySQL/PostgreSQL.

-- =============================================
-- Triggers (H2 Compatible)
-- =============================================

-- Note: For production MySQL, these would be implemented as triggers:
-- 1. Update book status when available_copies changes
-- 2. Update category hierarchy_path when parent changes
-- 3. Update book available_copies on loan/return

-- =============================================
-- Constraints
-- =============================================

-- Ensure available_copies doesn't exceed total_copies
-- This is handled in application logic for H2 compatibility
-- For MySQL/PostgreSQL, would use CHECK constraint:
-- ALTER TABLE books ADD CONSTRAINT chk_copies CHECK (available_copies <= total_copies);
