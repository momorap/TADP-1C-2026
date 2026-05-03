# frozen_string_literal: true

module Persistible

  def save!
    tabla = TADB::DB.table(self.class.name)
    datos = {}
    self.class.atributos.keys.each do |nombre|
      datos[nombre] = instance_variable_get("@#{nombre}")
    end
    @id = tabla.insert(datos)

  end
  def id
    @id
  end
end
