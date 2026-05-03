# frozen_string_literal: true

=begin
       Class Boolean
  def initialize(valor)
    raise ArgumentError, "no es booleano" unless es_booleano?(valor)
    @valor = valor
  end

  def es_booleano?(valor)
    valor.is_a?(TrueClass) || valor.is_a?(FalseClass)
  end
end
=end

module Boolean
end

class TrueClass
  include Boolean
end

class FalseClass
  include Boolean
end


