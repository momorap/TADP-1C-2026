require_relative 'storage'
require_relative 'boolean'
require_relative 'persistible'
require 'tadb'



class Person
  extend Storage
  include Persistible
  extend FindBy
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
