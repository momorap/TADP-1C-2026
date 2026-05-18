describe 'testeo de implementaciones' do
  before do
    TADB::DB.clear_all
    @persona = Person.new
    @persona.first_name = "raul"
    @persona.last_name = "porcheto"
    @persona.age = 8
    @persona.admin = true
    @persona.save!
    @estudiante = Student.new
    @estudiante.full_name = "Tobias Fischer"
    @estudiante.grade.value = 9
    @estudiante.save!
    @profesor = Profesor.new
    @profesor.estudiantes.push(@estudiante)
    @profesor.age = 29
    @profesor.save!

    end
    it 'test has_one' do
      expect(@persona.age).to be 8
      expect(@persona.admin).to be true
      expect(@estudiante.grade.value).to be 9
      expect(Grade.atributos[:value]).to eq Numeric
      expect(Person.atributos[:first_name]).to eq String
      expect(Person.atributos[:dni]).to eq Numeric # herencia de atributos
      expect(Student.atributos[:dni]).to eq Numeric # herencia de atributos
      expect(@persona.dni).to be 3344 # herencia de default
      expect(@profesor.name).to eq "Maria Mendez" # default
    end
    it 'test save' do
      @persona.save!
      expect(@persona.id).not_to be_nil          # tiene un id
      @estudiante.save!
      expect(@estudiante.id).not_to be_nil          # tiene un id
      @profesor.save!
      expect(@profesor.id).not_to be_nil
    end
    it 'test refresh!' do
      @persona.first_name = "pepe"
      expect(@persona.first_name).to eq "pepe"              # Retorna "pepe"
      @persona.refresh!
      expect(@persona.first_name).to eq "raul"               # Retorna "Raul"
      expect { Person.new.refresh! }.to raise_error(RuntimeError, "No fue persistido")
      @profesor.name= nil
      @profesor.save!
      expect(@profesor.name).to be_nil
      @profesor.refresh!
      expect(@profesor.name).to eq "Maria Mendez" # el save tendria que haber guardado el default y en el refresh se recarga

    end
    it 'test forget!' do
      p = Person.new
      p.first_name = "arturo"
      p.last_name = "puig"
      p.age = 8
      p.admin = true
      p.save!
      expect(p.id).not_to be_nil                    # Retorna "0fa00-f1230-0660-0021"
      p.forget!
      expect(p.id).to be_nil                 # Retorna nil
    end
  before do
    p1 = Point.new
    p1.x = 2
    p1.y = 5
    p1.save!
    p2 = Point.new
    p2.x = 1
    p2.y = 3
    p2.save!
    # Si no salvamos p3 entonces no va a aparecer en la lista
    p3 = Point.new
    p3.x = 9
    p3.y = 7
  end
    it 'test all instances sin herencia de tipos' do
      expect(Point.all_instances[0].x).to eq(2)
      expect(Point.all_instances[0].y).to eq(5)
      expect(Point.all_instances[1].x).to eq(1)
      expect(Point.all_instances[1].y).to eq(3)
      expect(Point.all_instances.length).to eq 2
    end
  it 'test all instances con herencia de tipos' do
    expect(Persona.all_instances.length).to eq 2 # un estudiante y una persona
    expect(Persona.all_instances.any?{|s| s.is_a?Student}).to be true
    expect(Persona.all_instances.any?{|s| s.is_a?Person}).to be true
  end
  it 'test find_by_<what>' do
    expect(Point.find_by_x(2).first.x).to eq 2
    expect(Point.find_by_x(2).first.y).to eq 5
    expect(Point.find_by_y(3).first.x).to eq 1
    expect(Point.find_by_y(3).first.y).to eq 3
  end
  it 'test find_by_<what> con herencia de tipos' do
    expect(Persona.find_by_dni(3344).length).to eq 2 #un estudiante y una persona
    expect{Persona.find_by_full_name("Tobias Fischer")}.to raise_error(RuntimeError) # no todas las personas entienden full_name
  end
  before do
    @estudiante2 = Student2.new
    @estudiante3 = Student1.new
  end
  it 'test validate por tipo' do
    @estudiante3.full_name = 5
    expect{@estudiante3.save!}.to raise_error(RuntimeError) # Falla! El nombre no es un String!
    @estudiante3.full_name = "pepe botella" # Pasa: grade es nil, pero eso vale.
    expect(@estudiante3.grade).to be_nil
    expect(@estudiante3.save!).not_to be_nil
    @estudiante3.grade = Grade.new
    @estudiante3.grade.value = "nota"
    expect{@estudiante3.save!}.to raise_error(RuntimeError)  # Falla! grade.value no es un Number
  end
  it 'test validaciones de contenido' do
    @estudiante2.full_name = ""
    expect{@estudiante2.save!}.to raise_error(RuntimeError) # falla nombre vacio
    @estudiante2.full_name = "emanuel ortega"
    @estudiante2.age = 15
    expect{@estudiante2.save!}.to raise_error(RuntimeError)  # Falla! La edad es menor a 18!
    @estudiante2.age = 22
    @estudiante2.grades.push(Grade.new)
    @estudiante2.grades.last.value=1
    expect{@estudiante2.save!}.to raise_error(RuntimeError) # Falla! grade.value no es > 2!
  end
end

