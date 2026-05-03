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
  def refresh!
    raise "No fue persistido" unless @id
    tabla = TADB::DB.table(self.class.name)
    entrada = tabla.entries.find { |e| e[:id] == @id }
    self.class.atributos.keys.each do |nombre|
      instance_variable_set("@#{nombre}", entrada[nombre])
    end
  end

  def forget!
    raise "No fue persistido" unless @id
    tabla = TADB::DB.table(self.class.name)
    tabla.delete(@id)
    @id = nil
  end
end
