require_relative 'storage'
require_relative 'boolean'
require_relative 'persistible'
require 'tadb'

class Class
  include Storage
end

class Object
  include Persistible
end
class Person
  has_one String, named: :first_name
  has_one String, named: :last_name
  has_one Numeric, named: :age
  has_one Boolean, named: :admin
  attr_accessor :some_other_non_persistible_attribute
end

class Grade
  has_one String, named: :value    # Hasta acá :value es un String
  has_one Numeric, named: :value   # Pero ahora es Numeric
end


