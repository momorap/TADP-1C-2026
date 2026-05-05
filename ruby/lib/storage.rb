# frozen_string_literal: true
require_relative 'persistible'
#todos los metodos del punto 1.
module Storage
  def has_one(tipo, named:)
    @atributos ||= {}
    @atributos[named] = tipo

    attr_accessor named
  end

  def atributos
    @atributos || {}
  end


  def all_instances
    tabla = TADB::DB.table(self.name)
    tabla.entries.map do |fila|
      obj = self.new
      fila.each do |key, value|
        if key == :id
          obj.instance_variable_set("@id", value)
        else
        obj.send("#{key}=", value)
        end
        end
      obj
      end
  end

  def find_by_(valor)

  end

end

