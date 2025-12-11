
1. Студенты 10-20 лет
select * from student where age between 10 and 20 order by age;

2. Только имена студентов
select name from student order by name;

3. Имена с буквой 'о'
select * from student where name ILIKE '%о%' order by name;

4. Возраст меньше ID
select * from student where age < id order by id;

5. Сортировка по возрасту
select * from student order by age;
