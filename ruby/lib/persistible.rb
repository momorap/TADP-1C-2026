# frozen_string_literal: true

module Persistible

  def save!
    tabla = TADB::DB.table(self.class.name)
    datos = {}
    self.class.atributos.keys.each do |nombre|
      datos[nombre] = instance_variable_get("@#{nombre}")
      end
    if @id.nil?
      @id = tabla.insert(datos)
    else
      tabla.delete(@id)
      datos[:id] = @id
      tabla.insert(datos)
    end
  end
  def id
    @id
  end
  def refresh!
    tabla= verificar_persistencia
    entrada = tabla.entries.find { |e| e[:id] == @id }
    self.class.atributos.keys.each do |nombre|
      instance_variable_set("@#{nombre}", entrada[nombre])
    end
  end

  def forget!
    tabla = verificar_persistencia
    tabla.delete(@id)
    @id = nil
  end

  def verificar_persistencia
    raise "No fue persistido" unless @id
    tabla = TADB::DB.table(self.class.name)
  end
  def inspect
    valores = instance_variables
                .select{|v| v != :@id}
                .map { |v| instance_variable_get(v) }.join(", ")
    "#{self.class.name}(#{valores})"
  end
end



