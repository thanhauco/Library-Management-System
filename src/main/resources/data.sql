-- =============================================
-- Library Management System - Initial Seed Data
-- =============================================
-- This file contains sample data for development and testing.
-- It will be executed automatically when using the 'dev' profile.

-- =============================================
-- Categories
-- =============================================
INSERT INTO categories (id, name, code, description, icon_url, color_code, display_order, is_featured, hierarchy_level, hierarchy_path, parent_id, is_active, created_at, created_by, version) VALUES
(1, 'Fiction', 'FIC', 'Fictional literature including novels and short stories', NULL, '#3498DB', 1, true, 0, '/Fiction', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, 'Non-Fiction', 'NON-FIC', 'Factual books including biographies, history, and science', NULL, '#27AE60', 2, true, 0, '/Non-Fiction', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, 'Science & Technology', 'SCI-TECH', 'Books about science, technology, and engineering', NULL, '#9B59B6', 3, true, 0, '/Science & Technology', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, 'Arts & Humanities', 'ARTS', 'Books about art, music, philosophy, and culture', NULL, '#E74C3C', 4, false, 0, '/Arts & Humanities', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(5, 'Children & Young Adult', 'CHILDREN', 'Books for young readers', NULL, '#F39C12', 5, true, 0, '/Children & Young Adult', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(6, 'Mystery & Thriller', 'FIC-MYS', 'Mystery, thriller, and suspense novels', NULL, '#2C3E50', 1, false, 1, '/Fiction/Mystery & Thriller', 1, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(7, 'Science Fiction', 'FIC-SF', 'Science fiction and speculative fiction', NULL, '#8E44AD', 2, false, 1, '/Fiction/Science Fiction', 1, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(8, 'Fantasy', 'FIC-FAN', 'Fantasy and magical realism novels', NULL, '#16A085', 3, false, 1, '/Fiction/Fantasy', 1, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(9, 'Programming', 'SCI-PROG', 'Computer programming and software development', NULL, '#1ABC9C', 1, true, 1, '/Science & Technology/Programming', 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(10, 'Data Science', 'SCI-DATA', 'Data science, machine learning, and analytics', NULL, '#3498DB', 2, false, 1, '/Science & Technology/Data Science', 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- Publishers
-- =============================================
INSERT INTO publishers (id, name, code, description, founded_date, address, city, state, country, postal_code, phone, email, website_url, logo_url, specialization, publisher_type, status, notes, is_active, created_at, created_by, version) VALUES
(1, 'Penguin Random House', 'PRH', 'One of the world''s largest English-language trade book publishers', '1927-07-01', '1745 Broadway', 'New York', 'NY', 'United States', '10019', '+1-212-782-9000', 'info@penguinrandomhouse.com', 'https://www.penguinrandomhouse.com', NULL, 'General Publishing, Fiction, Non-Fiction', 'TRADITIONAL', 'ACTIVE', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, 'O''Reilly Media', 'ORM', 'Technology and business training company known for programming books', '1978-01-01', '1005 Gravenstein Highway North', 'Sebastopol', 'CA', 'United States', '95472', '+1-707-827-7000', 'info@oreilly.com', 'https://www.oreilly.com', NULL, 'Technology, Programming, Data Science', 'TRADITIONAL', 'ACTIVE', 'Known for animal-themed book covers', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, 'Addison-Wesley', 'AW', 'Publisher of textbooks and computer literature', '1942-01-01', '75 Arlington Street', 'Boston', 'MA', 'United States', '02116', '+1-617-848-7500', 'info@pearson.com', 'https://www.pearson.com', NULL, 'Computer Science, Engineering, Mathematics', 'TRADITIONAL', 'ACTIVE', 'Part of Pearson Education', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, 'HarperCollins', 'HC', 'Global English-language publishing company', '1989-01-01', '195 Broadway', 'New York', 'NY', 'United States', '10007', '+1-212-207-7000', 'info@harpercollins.com', 'https://www.harpercollins.com', NULL, 'Fiction, Non-Fiction, Children''s Books', 'TRADITIONAL', 'ACTIVE', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(5, 'Manning Publications', 'MANN', 'Independent publisher of computer books', '1990-01-01', '20 Baldwin Road', 'Shelter Island', 'NY', 'United States', '11964', '+1-203-626-1510', 'support@manning.com', 'https://www.manning.com', NULL, 'Programming, Software Development', 'SMALL_PRESS', 'ACTIVE', 'Known for MEAP early access program', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(6, 'Packt Publishing', 'PACKT', 'Technology and data science publisher', '2004-01-01', 'Livery Place', 'Birmingham', NULL, 'United Kingdom', 'B3 2PB', '+44-121-265-6484', 'info@packtpub.com', 'https://www.packtpub.com', NULL, 'Technology, Programming, DevOps', 'DIGITAL_ONLY', 'ACTIVE', NULL, true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- Authors
-- =============================================
INSERT INTO authors (id, first_name, last_name, pen_name, email, biography, birth_date, death_date, nationality, image_url, website_url, twitter_handle, primary_genre, awards, is_active, created_at, created_by, version) VALUES
(1, 'Robert', 'Martin', 'Uncle Bob', 'robert.martin@cleancode.com', 'Robert Cecil Martin, colloquially called "Uncle Bob", is an American software engineer, instructor, and author. He is a founder of the Agile Manifesto.', '1952-12-05', NULL, 'American', NULL, 'https://cleancoder.com', '@unclebobmartin', 'Software Engineering', 'Jolt Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, 'Martin', 'Fowler', NULL, 'martin.fowler@thoughtworks.com', 'Martin Fowler is a British-American software developer, author and international speaker on software development, specializing in object-oriented analysis and design.', '1963-12-18', NULL, 'British-American', NULL, 'https://martinfowler.com', '@martinfowler', 'Software Engineering', 'Jolt Award, IEEE Software Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, 'Joshua', 'Bloch', NULL, 'joshua.bloch@google.com', 'Joshua J. Bloch is an American software engineer and author. He led the design and implementation of the Java Collections Framework.', '1961-08-28', NULL, 'American', NULL, NULL, '@joshbloch', 'Java Programming', 'Jolt Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, 'Eric', 'Evans', NULL, 'eric.evans@domainlanguage.com', 'Eric Evans is a thought leader in software design and domain modeling. He is the author of Domain-Driven Design.', '1961-01-01', NULL, 'American', NULL, 'https://domainlanguage.com', NULL, 'Software Architecture', 'Jolt Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(5, 'Gang of Four', 'Design Patterns', 'GoF', NULL, 'Collective name for Erich Gamma, Richard Helm, Ralph Johnson, and John Vlissides, authors of Design Patterns.', NULL, NULL, 'International', NULL, NULL, NULL, 'Software Engineering', 'Dr. Dobb''s Excellence Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(6, 'Stephen', 'King', NULL, 'stephen.king@stephenking.com', 'Stephen Edwin King is an American author of horror, supernatural fiction, suspense, crime, science-fiction, and fantasy novels.', '1947-09-21', NULL, 'American', NULL, 'https://stephenking.com', '@StephenKing', 'Horror, Thriller', 'Bram Stoker Award, World Fantasy Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(7, 'George', 'Orwell', NULL, NULL, 'Eric Arthur Blair, known by his pen name George Orwell, was an English novelist, essayist, journalist, and critic.', '1903-06-25', '1950-01-21', 'British', NULL, NULL, NULL, 'Political Fiction', 'Prometheus Award', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(8, 'J.K.', 'Rowling', 'Robert Galbraith', 'info@jkrowling.com', 'Joanne Rowling CH OBE FRSL, writing under the pen names J. K. Rowling and Robert Galbraith, is a British author and philanthropist.', '1965-07-31', NULL, 'British', NULL, 'https://www.jkrowling.com', '@jaborland', 'Fantasy, Crime Fiction', 'Hugo Award, British Book Awards', true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- Books
-- =============================================
INSERT INTO books (id, isbn, title, subtitle, description, language, page_count, publication_date, edition, cover_image_url, price, total_copies, available_copies, location, book_format, status, category_id, publisher_id, is_active, created_at, created_by, version) VALUES
(1, '9780132350884', 'Clean Code', 'A Handbook of Agile Software Craftsmanship', 'Even bad code can function. But if code isn''t clean, it can bring a development organization to its knees. Every year, countless hours and significant resources are lost because of poorly written code. But it doesn''t have to be that way.', 'English', 464, '2008-08-01', '1st Edition', NULL, 49.99, 5, 3, 'Shelf A-12', 'PAPERBACK', 'AVAILABLE', 9, 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, '9780201633610', 'Design Patterns', 'Elements of Reusable Object-Oriented Software', 'Capturing a wealth of experience about the design of object-oriented software, four top-notch designers present a catalog of simple and succinct solutions to commonly occurring design problems.', 'English', 416, '1994-10-31', '1st Edition', NULL, 59.99, 3, 2, 'Shelf A-14', 'HARDCOVER', 'AVAILABLE', 9, 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, '9780134757599', 'Refactoring', 'Improving the Design of Existing Code', 'For more than twenty years, experienced programmers worldwide have relied on Martin Fowler''s Refactoring to improve the design of existing code. This eagerly awaited new edition has been fully updated.', 'English', 448, '2018-11-20', '2nd Edition', NULL, 54.99, 4, 4, 'Shelf A-15', 'PAPERBACK', 'AVAILABLE', 9, 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, '9780134685991', 'Effective Java', NULL, 'The definitive guide to Java Platform best practices–updated for Java 7, 8, and 9. Since this Jolt Award-winning classic was last updated in 2008, Java has changed dramatically.', 'English', 416, '2017-12-27', '3rd Edition', NULL, 49.99, 6, 5, 'Shelf A-16', 'PAPERBACK', 'AVAILABLE', 9, 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(5, '9780321125217', 'Domain-Driven Design', 'Tackling Complexity in the Heart of Software', 'Eric Evans has written a fantastic book on how you can make the design of your software match your mental model of the problem domain you are addressing.', 'English', 560, '2003-08-30', '1st Edition', NULL, 69.99, 3, 2, 'Shelf A-18', 'HARDCOVER', 'AVAILABLE', 9, 3, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(6, '9781451673319', 'The Shining', NULL, 'Jack Torrance''s new job at the Overlook Hotel is the perfect chance for a fresh start. As the off-season caretaker at the remote resort, he''ll have time to spend with his family and work on his writing.', 'English', 688, '2012-01-31', 'Reissue Edition', NULL, 17.99, 8, 6, 'Shelf B-05', 'PAPERBACK', 'AVAILABLE', 6, 1, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(7, '9780451524935', '1984', NULL, 'Written more than 70 years ago, 1984 was George Orwell''s chilling prophecy about the future. And while 1984 has come and gone, his dystopian vision of a government that will do anything to control the narrative is timelier than ever.', 'English', 328, '1961-01-01', 'Signet Classics Edition', NULL, 9.99, 10, 8, 'Shelf C-01', 'PAPERBACK', 'AVAILABLE', 1, 1, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(8, '9780590353403', 'Harry Potter and the Sorcerer''s Stone', NULL, 'Harry Potter has no idea how famous he is. That''s because he''s being raised by his miserable aunt and uncle who are terrified Harry will learn that he''s really a wizard.', 'English', 309, '1998-09-01', '1st American Edition', NULL, 12.99, 12, 10, 'Shelf D-01', 'HARDCOVER', 'AVAILABLE', 8, 4, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(9, '9780596517748', 'JavaScript: The Good Parts', NULL, 'Most programming languages contain good and bad parts, but JavaScript has more than its share of the bad. This book scrapes away these bad features to reveal a subset of JavaScript that''s more reliable and maintainable.', 'English', 172, '2008-05-01', '1st Edition', NULL, 29.99, 5, 4, 'Shelf A-20', 'PAPERBACK', 'AVAILABLE', 9, 2, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(10, '9781617294945', 'Spring in Action', NULL, 'Spring in Action, 5th Edition is the fully updated revision of Manning''s bestselling Spring in Action. This new edition includes all Spring 5.0 updates, along with new examples on reactive programming.', 'English', 520, '2018-10-05', '5th Edition', NULL, 49.99, 4, 3, 'Shelf A-22', 'PAPERBACK', 'AVAILABLE', 9, 5, true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- Book Authors (Many-to-Many Relationship)
-- =============================================
INSERT INTO book_authors (book_id, author_id, role, author_order, contribution_notes) VALUES
(1, 1, 'PRIMARY_AUTHOR', 1, NULL),
(2, 5, 'PRIMARY_AUTHOR', 1, 'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides'),
(3, 2, 'PRIMARY_AUTHOR', 1, NULL),
(4, 3, 'PRIMARY_AUTHOR', 1, NULL),
(5, 4, 'PRIMARY_AUTHOR', 1, NULL),
(6, 6, 'PRIMARY_AUTHOR', 1, NULL),
(7, 7, 'PRIMARY_AUTHOR', 1, NULL),
(8, 8, 'PRIMARY_AUTHOR', 1, NULL);

-- =============================================
-- Permissions
-- =============================================
INSERT INTO permissions (id, name, display_name, description, resource, action, category, is_system, is_active, created_at, created_by, version) VALUES
(1, 'BOOK_CREATE', 'Create Books', 'Permission to create new books', 'BOOK', 'CREATE', 'Books', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, 'BOOK_READ', 'Read Books', 'Permission to view books', 'BOOK', 'READ', 'Books', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, 'BOOK_UPDATE', 'Update Books', 'Permission to modify books', 'BOOK', 'UPDATE', 'Books', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, 'BOOK_DELETE', 'Delete Books', 'Permission to delete books', 'BOOK', 'DELETE', 'Books', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(5, 'USER_CREATE', 'Create Users', 'Permission to create new users', 'USER', 'CREATE', 'Users', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(6, 'USER_READ', 'Read Users', 'Permission to view users', 'USER', 'READ', 'Users', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(7, 'USER_UPDATE', 'Update Users', 'Permission to modify users', 'USER', 'UPDATE', 'Users', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(8, 'USER_DELETE', 'Delete Users', 'Permission to delete users', 'USER', 'DELETE', 'Users', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(9, 'BORROW_CREATE', 'Borrow Books', 'Permission to borrow books', 'BORROW', 'CREATE', 'Borrowing', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(10, 'BORROW_APPROVE', 'Approve Borrows', 'Permission to approve borrow requests', 'BORROW', 'APPROVE', 'Borrowing', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(11, 'REPORT_VIEW', 'View Reports', 'Permission to view reports', 'REPORT', 'READ', 'Reports', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(12, 'SYSTEM_ADMIN', 'System Admin', 'Full system administration', 'SYSTEM', 'MANAGE', 'System', true, true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- Roles
-- =============================================
INSERT INTO roles (id, name, display_name, description, is_default, hierarchy_level, is_active, created_at, created_by, version) VALUES
(1, 'ROLE_ADMIN', 'Administrator', 'System administrator with full access', false, 100, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, 'ROLE_LIBRARIAN', 'Librarian', 'Library staff with book management access', false, 50, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, 'ROLE_MEMBER', 'Library Member', 'Standard library member with borrowing privileges', true, 10, true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, 'ROLE_GUEST', 'Guest', 'Guest user with read-only access', false, 1, true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- Role Permissions
-- =============================================
INSERT INTO role_permissions (role_id, permission_id) VALUES
-- Admin gets all permissions
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12),
-- Librarian gets book management and borrowing permissions
(2, 1), (2, 2), (2, 3), (2, 4), (2, 6), (2, 9), (2, 10), (2, 11),
-- Member gets read and borrow permissions
(3, 2), (3, 9),
-- Guest gets read-only
(4, 2);

-- =============================================
-- Users (passwords are BCrypt encoded: "Password123!")
-- =============================================
INSERT INTO users (id, username, email, password, first_name, last_name, phone, user_type, status, email_verified, max_borrowable_books, member_id, is_active, created_at, created_by, version) VALUES
(1, 'admin', 'admin@library.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.7xZ8HpR8J1a0ji', 'Admin', 'User', '+1-555-000-0001', 'ADMIN', 'ACTIVE', true, 99, 'LIB00000001', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(2, 'librarian', 'librarian@library.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.7xZ8HpR8J1a0ji', 'Jane', 'Librarian', '+1-555-000-0002', 'LIBRARIAN', 'ACTIVE', true, 50, 'LIB00000002', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(3, 'johndoe', 'john.doe@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.7xZ8HpR8J1a0ji', 'John', 'Doe', '+1-555-123-4567', 'MEMBER', 'ACTIVE', true, 5, 'LIB00000003', true, CURRENT_TIMESTAMP, 'SYSTEM', 0),
(4, 'janesmith', 'jane.smith@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.7xZ8HpR8J1a0ji', 'Jane', 'Smith', '+1-555-234-5678', 'MEMBER', 'ACTIVE', true, 5, 'LIB00000004', true, CURRENT_TIMESTAMP, 'SYSTEM', 0);

-- =============================================
-- User Roles
-- =============================================
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1), -- Admin has ROLE_ADMIN
(2, 2), -- Librarian has ROLE_LIBRARIAN
(3, 3), -- John Doe has ROLE_MEMBER
(4, 3); -- Jane Smith has ROLE_MEMBER
