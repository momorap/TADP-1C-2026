# frozen_string_literal: true

module Persistencia
  def self.included(base)
    base.extend Storage
    base.extend FindBy
    base.include Persistible
  end
end
