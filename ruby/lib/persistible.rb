# frozen_string_literal: true

module Persistible

  def save!
    self.validate!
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

    datos = datos.transform_values { |v| v.nil? ? "" : v }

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
            instance_variable_set("@#{nombreAtributo}", entrada[nombreAtributo] == "" ? nil : entrada[nombreAtributo])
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
                .map { |v|
                  valor =instance_variable_get(v)
                (valor == "" ? nil : valor).inspect }.join(", ") #el inspect aca para que se muestren los
    "#{self.class.name}(#{valores})"                                     # los objetos que estan dentro de otros lindos
  end
  def validate!
    self.class.atributos.each do |nombreAtributo,tipo|
      if(self.send(nombreAtributo).is_a? Array)
        lista = self.instance_variable_get("@#{nombreAtributo}")
        if(tipo.is_a?Storage)
          lista.each do |objeto|
            objeto.validate!
            validaciones =self.class.validaciones[nombreAtributo]
            validaciones.each do |nombre_validacion, valor_validacion|
              raise " #{nombreAtributo} no cumple con #{nombre_validacion}" unless send(nombre_validacion, valor_validacion, objeto)
              end
          end
        else
          lista.each do |atributo|
            # validaciones =self.validaciones[nombreAtributo]
            raise " #{nombreAtributo} no es del tipo #{tipo}" unless atributo.is_a?tipo or atributo.nil?
            validaciones =self.class.validaciones[nombreAtributo]
            validaciones.each do |nombre_validacion, valor_validacion|
              raise " #{nombreAtributo} no cumple con #{nombre_validacion}" unless send(nombre_validacion, valor_validacion, atributo)
            end
          end
        end

      else
        atributo = self.instance_variable_get("@#{nombreAtributo}")
        if(tipo.is_a?Storage)
          atributo.validate!
        else
          raise " #{nombreAtributo} no es del tipo #{tipo}" unless atributo.is_a?tipo or atributo.nil?
        end
        validaciones =self.class.validaciones[nombreAtributo]
        validaciones.each do |nombre_validacion, valor_validacion|
          raise " #{nombreAtributo} no cumple con #{nombre_validacion}" unless send(nombre_validacion, valor_validacion, atributo)
      end
    end
  end
  end
end
module Validaciones
  def no_blank(valor_validacion, valor)
    !(valor_validacion && (valor.nil? || valor == ""))
  end
  def from(valor_validacion, valor)
    valor >= valor_validacion
  end

  def to(valor_validacion, valor)
    valor <= valor_validacion
  end

  def validate(valor_validacion, valor)
    valor.instance_eval(&valor_validacion)
  end
end


