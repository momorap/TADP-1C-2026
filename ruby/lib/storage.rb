# frozen_string_literal: true

#todos los metodos del punto 1.
module Storage
  def has_one(tipo, named:)
    @atributos ||= {}
    @atributos[named] = tipo

    attr_accessor named
  end

  def atributos
    @atributos || {}
  end

end
