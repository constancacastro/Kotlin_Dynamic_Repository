-- Insert Users
INSERT INTO users (name, email, birthdate)
VALUES ('Alice Johnson', 'alice@example.com', '1990-05-12'),
       ('Bob Smith', 'bob@example.com', '1988-09-25'),
       ('Charlie Davis', 'charlie@example.com', '1995-12-10');


-- Insert Channels
INSERT INTO channels (name, type, created_at, is_archived, max_message_length, max_members, is_read_only,
                      last_message_timestamp)
VALUES ('General', 'PUBLIC', 1707720000, FALSE, 500, 100, FALSE, 1707722600),
       ('Development', 'PRIVATE', 1707720001, FALSE, 1000, 50, FALSE, 1707722500),
       ('Support', 'PUBLIC', 1707720002, FALSE, 500, 20, TRUE, 1707722000),
       ('Gaming Chat', 'PUBLIC', 1707720003, FALSE, 500, 200, FALSE, 1707722200),
       ('Esports Discussion', 'PRIVATE', 1707720004, FALSE, 800, 30, FALSE, 1707722700);

-- Insert Members (Users joining Channels)
INSERT INTO members (user_id, channel_name, permission)
VALUES (1, 'General', 'READ_WRITE'),
       (1, 'Development', 'READ_WRITE'),
       (2, 'General', 'READ_WRITE'),
       (2, 'Support', 'READ_ONLY'),
       (3, 'Gaming Chat', 'READ_WRITE'),
       (3, 'Esports Discussion', 'READ_WRITE'),
       (1, 'Esports Discussion', 'READ_ONLY'),
       (2, 'Development', 'READ_WRITE'),
       (3, 'Support', 'READ_ONLY'),
       (2, 'Gaming Chat', 'READ_WRITE');

-- Insert Messages
INSERT INTO messages (content, timestamp, user_id, channel_name)
VALUES ('Hello everyone!', 1707721000, 1, 'General'),
       ('Welcome to the channel!', 1707721100, 2, 'General'),
       ('How can I help you?', 1707721200, 1, 'Support'),
       ('This is a private discussion', 1707721300, 1, 'Development'),
       ('Gaming is awesome!', 1707721400, 3, 'Gaming Chat'),
       ('Any updates on the project?', 1707721500, 2, 'Development'),
       ('The support team is here to assist', 1707721600, 3, 'Support'),
       ('Esports tournament starts soon!', 1707721700, 1, 'Esports Discussion'),
       ('Join our game night!', 1707721800, 3, 'Gaming Chat'),
       ('What’s the best gaming setup?', 1707721900, 2, 'Esports Discussion'),
       ('Please keep the chat professional', 1707722000, 2, 'Support'),
       ('Any new code changes?', 1707722100, 1, 'Development'),
       ('Patch notes for the game are live', 1707722200, 3, 'Gaming Chat'),
       ('This is a pinned message', 1707722300, 1, 'General'),
       ('Happy to be part of this channel!', 1707722400, 2, 'General'),
       ('Need help with debugging', 1707722500, 3, 'Development'),
       ('Tech talk happening today!', 1707722600, 2, 'General'),
       ('Looking for teammates!', 1707722700, 3, 'Esports Discussion'),
       ('Support requests should go here', 1707722800, 1, 'Support'),
       ('Excited for the upcoming features!', 1707722900, 2, 'Development');


-------------------------------------------------------------------------------------------------

INSERT INTO chefs (name, specialty, experience_years, cuisine_type)
VALUES  ('Gordon Ramsay', 'Beef Wellington', 30, 'FRENCH'),
        ('Massimo Bottura', 'Modern Italian', 25, 'ITALIAN'),
        ('Nobu Matsuhisa', 'Japanese-Peruvian Fusion', 40, 'JAPANESE'),
        ('Jamie Oliver', 'British-Italian', 25, 'ITALIAN'),
        ('Vikas Khanna', 'Indian Royal Cuisine', 20, 'INDIAN');

INSERT INTO restaurants (name, address)
VALUES  ('Restaurante Lisboa', 'Avenida da Liberdade, 123, Lisboa'),
        ('Tokyo Sushi', 'Rua do Sol ao Rato, 45, Lisboa'),
        ('Trattoria Italiana', 'Praça do Comércio, 67, Lisboa'),
        ('Spice Garden', 'Rua dos Fanqueiros, 89, Lisboa'),
        ('Le Petit Paris', 'Avenida Fontes Pereira de Melo, 101, Lisboa');

INSERT INTO dishes (name, description, price, category, chef_id)
VALUES  ('Beef Wellington', 'Filet mignon envolto em massa folhada com patê', 45.90, 'MAIN_COURSE', 1),
        ('Tortellini di Modena', 'Tortellini recheado com queijos especiais', 32.50, 'MAIN_COURSE', 2),
        ('Black Cod Miso', 'Bacalhau preto com molho miso', 38.75, 'MAIN_COURSE', 3),
        ('Pasta Carbonara', 'Espaguete com molho cremoso de ovos e bacon', 24.90, 'MAIN_COURSE', 4),
        ('Butter Chicken', 'Frango no molho de manteiga e especiarias', 28.50,'MAIN_COURSE', 5),
        ('Tiramisu', 'Sobremesa italiana com café e mascarpone', 12.90, 'DESSERT', 2),
        ('Mochi Ice Cream', 'Bolinho de arroz com sorvete no centro', 9.50, 'DESSERT', 3),
        ('Bruschetta', 'Torrada com tomate e manjericão', 8.90, 'APPETIZER', 4),
        ('Samosa', 'Pastel frito com recheio de legumes', 7.50, 'APPETIZER', 5),
        ('French Onion Soup', 'Sopa de cebola com queijo gratinado', 10.90, 'APPETIZER', 1);



INSERT INTO menus (name, restaurant_id)
VALUES  ('Menu Degustação', 1),
        ('Menu Executivo', 2),
        ('Menu Vegetariano', 3),
        ('Menu Especial', 4),
        ('Menu Infantil', 5);


INSERT INTO menu_dishes (menu_id, dish_id)
VALUES  (1, 1), (1, 6), (1, 8),   -- Menu Degustação: Beef Wellington, Tiramisu, Bruschetta
        (2, 3), (2, 7), (2, 9),    -- Menu Executivo: Black Cod Miso, Mochi Ice Cream, Samosa
        (3, 4), (3, 6), (3, 8),    -- Menu Vegetariano: Pasta Carbonara, Tiramisu, Bruschetta
        (4, 2), (4, 5), (4, 10),   -- Menu Especial: Tortellini, Butter Chicken, French Onion Soup
        (5, 4), (5, 7);            -- Menu Infantil: Pasta Carbonara, Mochi Ice Cream