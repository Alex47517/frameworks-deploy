INSERT INTO books(title,author,pub_year) VALUES
('Лісова пісня','Леся Українка',1911),('Кассандра','Леся Українка',1907),
('Місто','Валер’ян Підмогильний',1928),('Захар Беркут','Іван Франко',1883),
('Dune','Frank Herbert',1965),('Dune Messiah','Frank Herbert',1969);
INSERT INTO users(username,password,role,enabled) VALUES
('olena','!','USER',FALSE),('editor','!','USER',FALSE);
INSERT INTO comments(book_id,user_id,body,created_at) VALUES
(1,1,'Сподобався образ Мавки.',CURRENT_TIMESTAMP - INTERVAL '2' DAY),
(3,1,'Цікавий погляд на Київ 1920-х років.',CURRENT_TIMESTAMP),
(2,2,'Варто перечитати фінал.',CURRENT_TIMESTAMP);
