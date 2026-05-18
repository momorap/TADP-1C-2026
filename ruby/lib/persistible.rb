# frozen_string_literal: true

module Persistible

  ###################################   SAVE!    #########################################
  def save!
    self.validate!
    tabla = TADB::DB.table(self.class.name)
    datos = {}
    self.class.atributos.each do |nombreAtributo,tipo|
      contenido = get_contenido(nombreAtributo).nil? ? self.defaults[nombreAtributo] : get_contenido(nombreAtributo)
      if(es_persistible_compuesto(nombreAtributo,tipo,contenido))
        contenido = contenido.map { |o| o.save! }.join(",")
      else if (es_primitivo_compuesto(nombreAtributo,tipo,contenido))
             contenido = contenido.join(",")
           else if(es_persistible(tipo,contenido))
                  contenido =  contenido.save!
                end
           end
      end
      datos[nombreAtributo] = contenido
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
    tabla= verificar_persistencia
    entrada = tabla.entries.find { |e| e[:id] == @id }
    self.class.atributos.each do |nombreAtributo,tipo|
      contenido = entrada[nombreAtributo]
      if(es_persistible_compuesto(nombreAtributo,tipo,contenido))
        contenido= contenido.split(",").map{|id| tipo.find_by_id(id).first }
      else if(es_primitivo_compuesto(nombreAtributo,tipo,contenido))
                 contenido = contenido.split(",")
           else  if(es_persistible(tipo,contenido))
                 contenido = tipo.find_by_id(contenido).first
                 end
           end
      end
      set_contenido(nombreAtributo,contenido)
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
      if(self.send(nombreAtributo).is_a? Array)
        lista = self.instance_variable_get("@#{nombreAtributo}")
        if(tipo.is_a?Storage)
          lista.each do |objeto|
            !(objeto.nil?) ? objeto.validate! : {} # capaz puede ser de otra forma, pero es que me exploto en el test porq nil no entiende validate
            validaciones =self.class.validaciones[nombreAtributo]
            validaciones.each do |nombre_validacion, valor_validacion|
              raise " #{nombreAtributo} no cumple con #{nombre_validacion}" unless send(nombre_validacion, valor_validacion, objeto)
              end
          end
        else
          lista.each do |atributo|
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
          !(atributo.nil?) ? atributo.validate! : {}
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

module Validaciones #TODO repensar si es lo mejor porque lo tendriamos que agregar a cada uno
  #podria ser objetos a parte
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


