CREATE TABLE Persons (
  id INTEGER PRIMARY KEY,
  name VARCHAR (100) NOT NULL,
  age INTEGER NOT NULL CHECK (age >= 18),
  has_license BOOLEAN);

CREATE TABLE Cars(
  id INTEGER PRIMARY KEY,
  brand VARCHAR(50) NOT NULL,
  model VARCHAR(50) NOT NULL,
  price NUMERIC (10, 2) NOT NULL);

CREATE TABLE Owners(
  person_id INTEGER,
  car_id INTEGER,
  PRIMARY KEY (person_id, car_id,
  FOREIGN KEY person_id REFERENCES Persons(id),
  FOREIGN KEY car_id REFERENCES Cars(id));