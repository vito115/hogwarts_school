 - Возраст студента не может быть меньше 16 лет.
 ALTER TABLE Student ADD CONSTRAINT check_student_age CHECK (age >= 16);
 - Имена студентов должны быть уникальными и не равны нулю.
 ALTER TABLE Student
 ADD CONSTRAINT unique_name UNIQUE (name),
 ADD CONSTRAINT not_null_name CHECK (name IS NOT NULL);
 - Пара “значение названия” - “цвет факультета” должна быть уникальной.
 ALTER TABLE Faculty
 ADD CONSTRAINT name_Fc_name_Color UNIQUE (name, color);
 - При создании студента без возраста ему автоматически должно присваиваться 20 лет.
 ALTER TABLE Student
 ALTER COLUMN age SET DEFAULT 20;