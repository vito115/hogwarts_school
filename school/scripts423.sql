SELECT Student.name, Student.age
FROM Student
INNER JOIN Faculty ON Student.faculty_id = Faculty.id;

SELECT Student.name, Student.age
FROM Student
RIGHT JOIN Avatar ON Student.avatar_id = Avatar.id;