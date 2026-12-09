INSERT INTO books (title, author, isbn, stock, available, price, image_url) VALUES
    ('Clean Code', 'Robert C. Martin', '978-0132350884', 5, true, 30000.00, '/images/books/clean-code.svg'),
    ('Spring Boot in Action', 'Craig Walls', '978-1617292545', 8, true, 20000.00, '/images/books/spring-in-action.svg'),
    ('Java Concurrency in Practice', 'Brian Goetz', '978-0321349606', 6, true, 38000.00, '/images/books/java-concurrency.svg'),
    ('Effective Java', 'Joshua Bloch', '978-0134685991', 7, true, 42000.00, '/images/books/effective-java.svg'),
    ('Design Patterns', 'Erich Gamma', '978-0201633610', 4, true, 45000.00, '/images/books/design-patterns.svg'),
    ('Grokking Algorithms', 'Aditya Bhargava', '978-1617292231', 9, true, 32000.00, '/images/books/grokking.svg'),
    ('The Pragmatic Programmer', 'David Thomas', '978-0135957059', 6, true, 40000.00, '/images/books/pragmatic.svg'),
    ('Refactoring', 'Martin Fowler', '978-0134757599', 3, true, 46000.00, '/images/books/refactoring.svg'),
    ('Head First Java', 'Kathy Sierra', '978-0596009205', 10, true, 35000.00, '/images/books/head-first-java.svg'),
    ('Database System Concepts', 'Abraham Silberschatz', '978-0073523323', 5, true, 48000.00, '/images/books/database-system.svg'),
    ('Docker Deep Dive', 'Nigel Poulton', '978-1916580083', 7, true, 29000.00, '/images/books/docker.svg'),
    ('Building Microservices', 'Sam Newman', '978-1492034025', 4, true, 39000.00, '/images/books/microservices.svg'),
    ('Clean Architecture', 'Robert C. Martin', '978-0134494166', 6, true, 41000.00, '/images/books/clean-architecture.svg'),
    ('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 8, true, 18000.00, '/images/books/great-gatsby.svg'),
    ('1984', 'George Orwell', '978-0451524935', 12, true, 17000.00, '/images/books/1984.svg'),
    ('To Kill a Mockingbird', 'Harper Lee', '978-0061120084', 7, true, 22000.00, '/images/books/to-kill-mockingbird.svg'),
    ('Atomic Habits', 'James Clear', '978-0735211292', 15, true, 25000.00, '/images/books/atomic-habits.svg'),
    ('Deep Work', 'Cal Newport', '978-1455586691', 9, true, 24000.00, '/images/books/deep-work.svg'),
    ('A Brief History of Time', 'Stephen Hawking', '978-0553380163', 5, true, 28000.00, '/images/books/brief-history.svg'),
    ('Sapiens', 'Yuval Noah Harari', '978-0062316097', 11, true, 34000.00, '/images/books/sapiens.svg'),
    ('The Alchemist', 'Paulo Coelho', '978-0061122415', 10, true, 19000.00, '/images/books/alchemist.svg'),
    ('The Diary of Anne Frank', 'Anne Frank', '978-0553296983', 8, true, 21000.00, '/images/books/anne-frank.svg'),
    ('Charlotte''s Web', 'E. B. White', '978-0064410939', 12, true, 16000.00, '/images/books/charlottes-web.svg'),
    ('The Hobbit', 'J. R. R. Tolkien', '978-0547928227', 14, true, 26000.00, '/images/books/hobbit.svg'),
    ('And Then There Were None', 'Agatha Christie', '978-0062073488', 9, true, 23000.00, '/images/books/and-then-none.svg'),
    ('Pride and Prejudice', 'Jane Austen', '978-0141439518', 11, true, 18000.00, '/images/books/pride-prejudice.svg'),
    ('Long Walk to Freedom', 'Nelson Mandela', '978-0316548182', 7, true, 27000.00, '/images/books/long-walk.svg'),
    ('The Wright Brothers', 'David McCullough', '978-1476728742', 6, true, 29000.00, '/images/books/wright-brothers.svg'),
    ('Treasure Island', 'Robert Louis Stevenson', '978-0141321004', 13, true, 17000.00, '/images/books/treasure-island.svg'),
    ('The Silent Patient', 'Alex Michaelides', '978-1250301697', 8, true, 24000.00, '/images/books/silent-patient.svg')
ON CONFLICT (isbn) DO UPDATE SET
    title = EXCLUDED.title,
    author = EXCLUDED.author,
    stock = EXCLUDED.stock,
    available = EXCLUDED.available,
    price = EXCLUDED.price,
    image_url = EXCLUDED.image_url;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'technology'
WHERE b.isbn IN ('978-0132350884','978-1617292545','978-0321349606','978-0134685991','978-0201633610','978-1617292231','978-0135957059','978-0134757599','978-0596009205','978-0073523323','978-1916580083','978-1492034025','978-0134494166') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'education'
WHERE b.isbn IN ('978-0132350884','978-1617292545','978-0321349606','978-0134685991','978-0073523323','978-0553380163') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'science'
WHERE b.isbn IN ('978-0553380163','978-0062316097','978-0073523323') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'fiction'
WHERE b.isbn IN ('978-0743273565','978-0451524935','978-0061120084','978-0061122415','978-0141439518','978-0141321004') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'history'
WHERE b.isbn IN ('978-0553296983','978-0062316097','978-1476728742','978-0316548182') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'biography'
WHERE b.isbn IN ('978-0553296983','978-0316548182','978-1476728742') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'children'
WHERE b.isbn IN ('978-0064410939','978-0141321004') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'fantasy'
WHERE b.isbn IN ('978-0061122415','978-0547928227','978-0141321004') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'mystery'
WHERE b.isbn IN ('978-0062073488','978-1250301697','978-0451524935') ON CONFLICT (book_id, category_id) DO NOTHING;

INSERT INTO book_categories (book_id, category_id)
SELECT b.id, c.id FROM books b JOIN categories c ON c.slug = 'romance'
WHERE b.isbn IN ('978-0141439518','978-0743273565') ON CONFLICT (book_id, category_id) DO NOTHING;
