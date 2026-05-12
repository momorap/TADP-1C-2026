# frozen_string_literal: true
require_relative 'persistible'
#todos los metodos del punto 1.
module Storage
  def has_one(tipo, named:)
    @atributos ||= {}
    @atributos[named] = tipo
    attr_accessor named
  end

  def has_many(tipo, named:)
    @atributos ||= {}
    @atributos[named] = tipo

    define_method(named) do
      instance_variable_get("@#{named}") || instance_variable_set("@#{named}", [])
    end
    define_method("#{named}=") do |valor|
      instance_variable_set("@#{named}", valor)
    end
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
          tipo = self.atributos[key]
          if(obj.send(key).is_a? Array)
            lista = value
            if(tipo.is_a?Storage)
              listaObjetos=[]
              lista.split(",").each do |id|
                objeto = tipo.find_by_id(id).first
                listaObjetos<<objeto.inspect
              end

              obj.send("#{key}=",  listaObjetos)
            else
              obj.send("#{key}=", value.split(","))
            end
          else
          if (tipo.is_a?Storage)
            objeto = tipo.find_by_id(value).first
            obj.send("#{key}=", objeto.inspect)
          else
           obj.send("#{key}=", value)
          end

          end
          end
        end
      obj
    end
  end
end



module FindBy
  def method_missing(method_name, *args)
    method_str = method_name.to_s

    return super unless method_str.start_with?("find_by_")

    atributo = method_str.sub("find_by_", "").to_sym

    raise ArgumentError, "find_by recibe un solo argumento" unless args.size == 1

    valor_buscado = args.first

    all_instances.select do |instancia|
      instancia.respond_to?(atributo) &&
        instancia.method(atributo).arity == 0 &&
        instancia.send(atributo) == valor_buscado
    end
  end

  def respond_to_missing?(method_name, include_private = false)
    method_name.to_s.start_with?("find_by_") || super
  end
  end


