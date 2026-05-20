###################################### CLASE VALIDACION Y LISTA ####################################################
class Validacion
  def validar(valor_validacion, valor)
  end
end

VALIDACIONES = {}
###################################### NO BLANCK ####################################################
no_blank = Validacion.new
no_blank.define_singleton_method(:validar) { |valor_validacion, valor|
  !(valor_validacion && (valor.nil? || valor == ""))}

VALIDACIONES[:no_blank] = no_blank
############################################# TO ####################################################

to = Validacion.new
to.define_singleton_method(:validar) { |valor_validacion, valor|
  valor_validacion >= valor}
VALIDACIONES[:to] = to
###################################### FROM ####################################################
from = Validacion.new
from.define_singleton_method(:validar) { |valor_validacion, valor|
  valor_validacion <= valor
}
VALIDACIONES[:from] = from
############################################# VALIDATE ####################################################
validate = Validacion.new
validate.define_singleton_method(:validar) { |valor_validacion, valor|
  valor.instance_eval(&valor_validacion)
}
VALIDACIONES[:validate] = validate
