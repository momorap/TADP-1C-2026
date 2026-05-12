# frozen_string_literal: true

module Persistible

  def save!
    tabla = TADB::DB.table(self.class.name)
    datos = {}
    self.class.atributos.each do |nombreAtributo,tipo|
      if(self.send(nombreAtributo).is_a? Array)
        if(tipo.is_a?Storage)
          lista = self.instance_variable_get("@#{nombreAtributo}")
          listaIds=[]
          lista.each do |objeto|
            objeto.save!
            listaIds<<objeto.id
          end
          datos[nombreAtributo] = listaIds.join(",")
        else
          datos[nombreAtributo] = self.instance_variable_get("@#{nombreAtributo}").join(",")
          end
      else
          if(tipo.is_a?Storage)
            objeto = self.instance_variable_get("@#{nombreAtributo}")
            objeto.save!
            datos[nombreAtributo] = objeto.id
          else
            datos[nombreAtributo] = instance_variable_get("@#{nombreAtributo}")
          end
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
      if(self.send(nombreAtributo).is_a? Array)
        lista = entrada[nombreAtributo]
        if(tipo.is_a?Storage)
          listaObjetos=[]
          lista.split(",").each do |id|
            objeto = tipo.find_by_id(id).first
            listaObjetos<<objeto
          end
          instance_variable_set("@#{nombreAtributo}", listaObjetos)
        else
          instance_variable_set("@#{nombreAtributo}", lista.split(","))
        end
        else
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



