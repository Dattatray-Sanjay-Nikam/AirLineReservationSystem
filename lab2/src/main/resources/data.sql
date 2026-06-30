INSERT INTO passenger (id, first_name, last_name, age, gender, phone) VALUES
('44e8db8c-fee0-4e7a-afe2-aef599aa4d39', 'Noel', 'D', 32, 'male', '146'),
('87be9389-ea17-4e9c-85e2-ab8c764c27c7', 'Jimmy', 'Bean', 21, 'male', '147'),
('11111111-1111-1111-1111-111111111111', 'Val', 'Hausen', 41, 'male', '13233555');

INSERT INTO flight (flight_no, ticket_price, dest_from, dest_to, departure_time, arrival_time, description, capacity, model, manufacturer, year_of_manufacture, seats_left) VALUES
('AA11', 1200, 'SFO', 'LAX', '2033-12-25-09', '2033-12-25-11', 'Morning shuttle', 140, 'A320', 'Airbus', 2015, 139),
('GG44', 1500, 'CA', 'BLR', '2033-12-25-12', '2033-12-25-16', 'Pacific route', 140, 'B737', 'Boeing', 2016, 140),
('JJ11', 3330, 'CA', 'BLR', '2033-12-25-09', '2033-12-25-14', 'Business class', 140, 'KK', 'II', 1997, 139),
('KK44', 900, 'SFO', 'SEA', '2033-12-25-18', '2033-12-25-20', 'Evening hop', 140, 'A319', 'Airbus', 2014, 139);

INSERT INTO reservation (order_no, price, id) VALUES
('e7a1a508-4d75-404e-90dd-00aa6d44400e', 1200, '44e8db8c-fee0-4e7a-afe2-aef599aa4d39'),
('68ec02f0-3376-4c99-bc04-e89cca060588', 900, '11111111-1111-1111-1111-111111111111');

INSERT INTO flight_reservation (res_order_id, flyt_no) VALUES
('e7a1a508-4d75-404e-90dd-00aa6d44400e', 'AA11'),
('68ec02f0-3376-4c99-bc04-e89cca060588', 'KK44');
