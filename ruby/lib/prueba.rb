require_relative 'storage'
require_relative 'boolean'
require_relative 'persistible'
require 'tadb'

module Persona
  extend Storage
  include Persistible
  extend FindBy
  include Validaciones
  has_one Numeric, named: :dni, default: 3344
end

class Person
  extend Storage
  include Persistible
  extend FindBy
  include Persona
  has_one String, named: :first_name
  has_one String, named: :last_name
  has_one Numeric, named: :age
  has_one Boolean, named: :admin
  attr_accessor :some_other_non_persistible_attribute
end

class Grade
  extend Storage
  include Persistible
  extend FindBy
  has_one String, named: :value    # Hasta acá :value es un String
  has_one Numeric, named: :value   # Pero ahora es Numeric
end

class Point
  extend Storage
  include Persistible
  extend FindBy
  has_one Numeric, named: :x
  has_one Numeric, named: :y
  def add(other)
    self.x = self.x + other.x
    self.y = self.y + other.y
  end
end
=begin
class Student
  extend Storage
  extend FindBy
  include Persistible
  has_one String, named: :full_name
  #has_one Numeric, named: :grade
  has_many Grade, named: :grades

  def promoted
    self.grade > 8
  end

  def has_last_name(last_name)
    self.full_name.split(' ')[1] === last_name
  end
end

=end
class Student2
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  has_one String, named: :full_name, no_blank: true
  has_one Numeric, named: :age, from: 18, to: 100
  has_many Grade, named: :grades, validate: proc{ value > 2 }
end
class Student
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  include Persona
  has_one String, named: :full_name, default: "natalia natalia"
  has_one Grade, named: :grade, default: Grade.new, no_blank: true
end
class Profesor
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  has_one Numeric, named: :age, from: 28, to: 100
  has_one String, named: :name, default: "Maria Mendez"
  has_many Student, named: :estudiantes
end
class Grade
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  has_one Numeric, named: :value
end

module Person1
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  has_one String, named: :full_name
end
class Student1
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  include Person1
  has_one Grade, named: :grade
end
class AssistantProfessor < Student1
  extend Storage
  extend FindBy
  include Persistible
  include Validaciones
  has_one String, named: :type
end
