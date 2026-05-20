require 'rspec'

require_relative '../lib/prueba'

TADB::DB.clear_all
$persona = Person.new
$persona.first_name= "raul"
$persona.last_name = "porcheto"


$p1 = Point.new
$p1.x = 2
$p1.y = 5

$p2 = Point.new
$p2.x = 1
$p2.y = 3

$p3 = Point.new
$p3.x = 9
$p3.y = 7

$s1 = Student.new
$s1.full_name= "tito puente"
$s1.grade = 2

$s2 = Student.new
$s2.grade = 2
$s3 = Student.new
$s3.grade = 9

$est1 = Student1.new
$est1.full_name = "leo sbaraglia"
$est1.grade = Grade.new
$est1.grade.value = 8

$est2 = Student2.new
$est2.full_name = "leo sbaraglia"
$est2.grades
$est2.grades.push(Grade.new)
$est2.grades.last.value = 8
$est2.grades.push(Grade.new)
$est2.grades.last.value = 5

$est3 = Student3.new
$est3.full_name = "camila"
$as = AssistantProfessor.new
$as.full_name = "martina"

$estudiante1 = Student1.new
$estudiante1.full_name = 5


$estudiante4 = Student4.new

$estudiante5 = Student5.new
