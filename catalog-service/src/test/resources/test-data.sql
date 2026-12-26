truncate table products;

insert into products (code, name, description, image_url, price)
values
  ('B001', 'Clean Code', 'Writing readable, maintainable code', 'https://example.com/images/b001.jpg', 499.00),
  ('B002', 'Effective Java', 'Best practices for Java developers', 'https://example.com/images/b002.jpg', 599.00),
  ('B003', 'Java Concurrency in Practice', 'Threads, locks and safe concurrency', 'https://example.com/images/b003.jpg', 649.00),
  ('B004', 'Spring in Action', 'Building applications with Spring', 'https://example.com/images/b004.jpg', 699.00),
  ('B005', 'High-Performance Java Persistence', 'JPA, Hibernate and database tuning', 'https://example.com/images/b005.jpg', 899.00),
  ('B006', 'Designing Data-Intensive Applications', 'Foundations of scalable data systems', 'https://example.com/images/b006.jpg', 999.00),
  ('B007', 'Domain-Driven Design', 'Modelling complex business domains', 'https://example.com/images/b007.jpg', 849.00),
  ('B008', 'Building Microservices', 'Designing and running microservices', 'https://example.com/images/b008.jpg', 749.00),
  ('B009', 'Release It!', 'Designing stable production systems', 'https://example.com/images/b009.jpg', 679.00),
  ('B010', 'Refactoring', 'Improving the design of existing code', 'https://example.com/images/b010.jpg', 729.00),
  ('B011', 'Head First Design Patterns', 'A visual guide to design patterns', 'https://example.com/images/b011.jpg', 799.00),
  ('B012', 'The Pragmatic Programmer', 'Practical advice for software developers', 'https://example.com/images/b012.jpg', 549.00),
  ('B013', 'Clean Architecture', 'Structuring software for change', 'https://example.com/images/b013.jpg', 529.00),
  ('B014', 'Database Internals', 'How storage engines and distributed databases work', 'https://example.com/images/b014.jpg', 949.00),
  ('B015', 'Site Reliability Engineering', 'Running reliable services at scale', 'https://example.com/images/b015.jpg', 879.00);