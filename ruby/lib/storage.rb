# frozen_string_literal: true
require_relative 'persistible'
#todos los metodos del punto 1.
module Storage
  #################################### HAS ONE ########################################
  def has_one(tipo, named:, default: nil ,**validaciones)
    registrar_atributo(tipo, named)
    registrar_validacion(validaciones, named)
    attr_accessor named
    registrar_default(named,default)
  end
  #################################### HAS MANY ########################################
  def has_many(tipo, named:,default: nil,**validaciones)
    registrar_atributo(tipo, named)
    registrar_validacion(validaciones, named)
    define_method(named) do
      instance_variable_get("@#{named}") || instance_variable_set("@#{named}", [])
    end
    define_method("#{named}=") do |valor|
      instance_variable_set("@#{named}", valor)
    end
    registrar_default(named,default)
  end
  #################################### REGISTROS ########################################
  def registrar_default(named, default)
    @defaults ||= {}
    @defaults[named] = default
    define_method(:initialize) do
      self.class.defaults.each do |attr, val|
        instance_variable_set("@#{attr}", val)
      end
    end
    define_method(:defaults) do
      self.class.defaults
    end
  end
  def registrar_atributo(tipo, named)
    @atributos ||= {}
    @atributos[named] = tipo
  end
  def registrar_validacion(validaciones, named)
    @validaciones ||= {}
    @validaciones[named] = validaciones
  end
  #################################### GETTERS ########################################
  def atributos
    ancestors.drop(1)
             .select { |a| a.respond_to?(:atributos) }
             .reduce(@atributos || {}) { |acc, ancestor| ancestor.atributos.merge(acc) }
  end         #el acc corresponde a los atributos que tengo y voy acumulando

  def validaciones
    ancestors.drop(1)
             .select { |a| a.respond_to?(:validaciones) }
             .reduce(@validaciones || {}) { |acc, ancestor| ancestor.validaciones.merge(acc) }
  end
  def defaults
    ancestors.drop(1)
             .select { |a| a.respond_to?(:defaults) }
             .reduce(@defaults || {}) { |acc, ancestor| ancestor.defaults.merge(acc) }
  end
  #################################### ALL INSTANCES ########################################
  def all_instances_self
    tabla = TADB::DB.table(self.name)
    tabla.entries.map do |fila|
      obj = self.new
      fila.each do |key, value|
        if key == :id
          obj.instance_variable_set("@id", value)
        else
          tipo = self.atributos[key]
          if(es_compuesto(obj,key))
            value = value.split(",")
            if(es_persistible(tipo,value))
              value = value.map{ |id| obtener_por_id(tipo,id)}
            end
          else
            if(es_persistible(tipo,value))
              value = obtener_por_id(tipo,value)
            end
          end
          obj.send("#{key}=", value)
        end
      end
      obj
    end
end
  def all_instances
    clases =
      if self.is_a?(Class)
        ObjectSpace.each_object(Class).select do |clase|
          clase == self || clase < self
        end
      else
        ObjectSpace.each_object(Class).select do |clase|
          clase.included_modules.include?(self)
        end
      end

    clases.flat_map{|clase| clase.all_instances_self}
  end
  ###################################  CHEQUEDORES PERSISTIBLES Y COMPUESTOS  ################################################
  def es_compuesto(obj,key)
    obj.send(key).is_a? Array
  end
  def es_persistible(tipo,value)
    tipo.is_a?Storage and !value.nil?
  end
  ###################################  AUXILIARES  ################################################
  def obtener_por_id(tipo,id)
    tipo.find_by_id(id).first
  end
end
##############################################  FIND BY #################################################################
module FindBy
  def method_missing(method_name, *args)
    method_str = method_name.to_s

    return super unless method_str.start_with?("find_by_")

    atributo = method_str.sub("find_by_", "").to_sym

    raise  "No es un atributo propio" unless (self.instance_methods.include?atributo)
    raise ArgumentError, "El metodo utilizado recibe argumentos" unless args.size == 1 and self.instance_method(atributo).arity == 0

    valor_buscado = args.first
        all_instances.select do |instancia|
        instancia.send(atributo) == valor_buscado
    end
  end

  def respond_to_missing?(method_name, include_private = false)
    method_name.to_s.start_with?("find_by_") || super
  end
  end


