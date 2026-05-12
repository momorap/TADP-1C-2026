# frozen_string_literal: true

module Persistible

  def save!
    tabla = TADB::DB.table(self.class.name)
    datos = {}
    self.class.atributos.each do |nombreAtributo,tipo|
      if(tipo.is_a?Storage)
        objeto = self.instance_variable_get("@#{nombreAtributo}")
        objeto.save!
        datos[nombreAtributo] = objeto.id
      else
        datos[nombreAtributo] = instance_variable_get("@#{nombreAtributo}")
      end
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
    self.class.atributos.each do |nombreAtributo,tipo|

      if(tipo.is_a?Storage)
        objeto = tipo.new
        objeto.instance_variable_set("@id",entrada[nombreAtributo] )
        objeto.refresh!
        instance_variable_set("@#{nombreAtributo}", objeto)
      else
      instance_variable_set("@#{nombreAtributo}", entrada[nombreAtributo])
      end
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



