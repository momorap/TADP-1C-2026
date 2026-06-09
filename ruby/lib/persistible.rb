# frozen_string_literal: true

module Persistible

  ###################################   SAVE!    #########################################
  def save!
    self.validate!

    tabla = TADB::DB.table(self.class.name)

    datos =
      self.class.atributos.reduce({}) do |acc, (nombre_atributo, tipo)|
        contenido =
          get_contenido(nombre_atributo).nil? ?
            defaults[nombre_atributo] :
            get_contenido(nombre_atributo)

        contenido =
          if es_persistible_compuesto(nombre_atributo, tipo, contenido)
            contenido.map(&:save!).join(",")
          elsif es_primitivo_compuesto(nombre_atributo, tipo, contenido)
            contenido.join(",")
          elsif es_persistible(tipo, contenido)
            contenido.save!
          else
            contenido
          end

        acc[nombre_atributo] = contenido
        acc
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
  ###################################   REFRESH!    #########################################
  def refresh!
    tabla = verificar_persistencia
    entrada = tabla.entries.find { |e| e[:id] == @id }

    self.class.atributos.reduce(self) do |obj, (nombre_atributo, tipo)|
      contenido = entrada[nombre_atributo]

      contenido =
        if es_persistible_compuesto(nombre_atributo, tipo, contenido)
          contenido.split(",").map { |id| tipo.find_by_id(id).first }
        elsif es_primitivo_compuesto(nombre_atributo, tipo, contenido)
          contenido.split(",")
        elsif es_persistible(tipo, contenido)
          tipo.find_by_id(contenido).first
        else
          contenido
        end

      set_contenido(nombre_atributo, contenido)
    end
  end
  ###############################  FORGET!  #############################################
  def forget!
    tabla = verificar_persistencia
    tabla.delete(@id)
    @id = nil
  end
  ###################################   AUXILIARES    #########################################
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
  #################################### GETTER ID ########################################
  def id
    @id
  end
  ###################################   VALIDATE!    #########################################
  def validate!
    self.class.atributos.each do |nombreAtributo,tipo|
      contenido = get_contenido(nombreAtributo)
      if(es_compuesto(nombreAtributo))
        contenido.each do |objeto|
          validar_caso_persitible(tipo,objeto)
          validacion_general(nombreAtributo,tipo,objeto)
        end
      else
        validar_caso_persitible(tipo,contenido)
        validacion_general(nombreAtributo,tipo,contenido)
      end
    end
  end
  #############################################   VALIDACION SI ES PERSISTIBLE   ################################################################################
  def validar_caso_persitible(tipo,objeto)
    if(es_persistible(tipo,objeto))
      objeto.validate!
    end
  end
  ############################## MANEJO DE ERRORES DE VALIDACIONES ##################################################################
  def validaciones_particulares(nombreAtributo,atributo)
    validaciones =self.class.validaciones[nombreAtributo]
    validaciones.each do |nombre_validacion, valor_validacion|
      raise " #{nombreAtributo} no cumple con #{nombre_validacion}" unless VALIDACIONES[nombre_validacion].validar(valor_validacion, atributo)
    end
  end
  def validacion_tipo(nombreAtributo,tipo,atributo)
    raise " #{nombreAtributo} no es del tipo #{tipo}" unless atributo.is_a?tipo or atributo.nil?
  end
  def validacion_general(nombreAtributo,tipo,atributo)
    validaciones_particulares(nombreAtributo,atributo)
    validacion_tipo(nombreAtributo,tipo,atributo)
  end
  ##################   CHEQUEADORES DE PRIMITIVOS, COMPUESTOS , PERSISTIBLES    #########################
  private
  def es_persistible_compuesto(nombreAtributo,tipo,contenido)
    es_compuesto(nombreAtributo) and es_persistible(tipo,contenido)
  end
  private
  def es_persistible(tipo,contenido)
    tipo.is_a?Storage and !contenido.nil?
  end
  private
  def es_primitivo_compuesto(nombreAtributo,tipo,contenido)
    es_compuesto(nombreAtributo) and !(es_persistible(tipo,contenido))
  end
  private
  def es_compuesto(nombreAtributo)
    self.send(nombreAtributo).is_a? Array
  end
  ###########################   GETTER Y SETTER DE CONTENIDO  ###################################
  private
  def get_contenido(nombreAtributo)
    self.instance_variable_get("@#{nombreAtributo}")
  end
  private
  def set_contenido(nombreAtributo,contenido)
    instance_variable_set("@#{nombreAtributo}", contenido == "" ? nil :contenido)
  end

end

