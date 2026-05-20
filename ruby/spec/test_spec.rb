#////////////////////////////////////////////////////////
describe " tests que estan en consigna" do

  describe 'testeo sobre punto 1' do
      it 'test first_name has_one' do
        expect($persona.first_name).to eq "raul"
      end

      it 'test last_name has_one' do
        expect($persona.last_name).to eq "porcheto"
      end
      it 'test tipo has_one' do
        expect(Grade.atributos[:value]).to eq Numeric
      end
      it 'test save' do
        $persona.save!
        expect($persona.id).not_to be_nil
      end
      it 'test refresh' do
        $persona.first_name = "carlos"
        $persona.refresh!
        expect($persona.first_name).to eq "raul"
      end

      it 'test refresh no esta persistico' do
        expect{Person.new.refresh!}.to raise_error(RuntimeError, "No fue persistido")
      end

      it 'test forget' do
        $persona.forget!
        expect($persona.id).to eq nil
      end

      it 'test forget no esta persistido' do
        expect{Person.new.forget!}.to raise_error(RuntimeError, "No fue persistido")
      end
  end
  describe 'testeo sobre punto 2' do
    before do

    end
    it 'all instances no retorna p3' do
      $p1.save!
      $p2.save!
      expect(Point.all_instances[0].x).to eq(2)
      expect(Point.all_instances[0].y).to eq(5)
      expect(Point.all_instances[1].x).to eq(1)
      expect(Point.all_instances[1].y).to eq(3)
      expect(Point.all_instances.length).to eq 2
    end
    it 'Retorna [Point(3,8), Point(1,3)] , se guarda el id en p4 pudiendo mod el objeto' do
      p4 = Point.all_instances.first
      p4.add($p2)
      p4.save!
      expect(Point.all_instances[1].x).to eq(3)
      expect(Point.all_instances[1].y).to eq(8)
      expect(Point.all_instances[0].x).to eq(1)
      expect(Point.all_instances[0].y).to eq(3)
      expect(Point.all_instances.length).to eq 2
    end
    it 'ya no existe p2'do
      $p2.forget!
      expect(Point.all_instances[0].x).to eq(3)
      expect(Point.all_instances[0].y).to eq(8)
      expect(Point.all_instances.length).to eq 1
    end

    it 'find by id' do
      $s1.save!
      expect(Student.find_by_id($s1.id).first.id).to eq($s1.id)
      expect(Student.find_by_id($s1.id).first.full_name).to eq "tito puente"
        #como el id lo asigna al hacer el save, agregamos el full name acá también
        # para verificar que realmente está encontrando el que queremos
    end

    it 'find by full name' do
      expect(Student.find_by_full_name("tito puente").first.full_name).to eq "tito puente"
    end

    it 'find by nota' do
      $s2.save!
      $s3.save!
      expect(Student.find_by_grade(2).length).to eq 2
      expect(Student.find_by_grade(9).length).to eq 1
      expect(Student.find_by_grade(3).length).to eq 0
    end

    it 'find by promoted'do
      expect(Student.find_by_promoted(false).length).to eq 2
      expect(Student.find_by_promoted(true).length).to eq 1
    end

    it 'find by has_last_name_ falla porque tiene args*' do
      expect{Student.find_by_has_last_name("puente")}.to raise_error(ArgumentError,"El metodo utilizado recibe argumentos")
    end

  end
  describe 'testeo punto 3' do
    # se utiliza student1
    it 'testeo composicion unico objeto ' do
      $est1.save!
      expect($est1.id).not_to be_nil
      expect($est1.grade.id).not_to be_nil
      g = $est1.grade
      expect(g.value).to eq 8
      g.value = 5
      g.save!
      expect(g.value).to eq 5
      $est1.refresh!
      expect($est1.grade.value).to eq 5
    end

    # se utiliza student2
    it 'testeo composicion multiples objetos' do
      expect(Student2.new.grades.length).to eq 0
        $est2.save!
        $est2.refresh!
      expect($est2.grades.length).to eq 2
      expect($est2.grades[0].value).to eq 8
      expect($est2.grades[1].value).to eq 5
      g = $est2.grades.last
      g.value = 6
      g.save!
      $est2.refresh!
      expect($est2.grades.length).to eq 2
      expect($est2.grades[1].value).to eq 6
    end
    # se utiliza student3 y person1
    it 'prueba herencia entre tipos' do
      $est3.save!
      $as.save!
      expect(Person1.all_instances.length).to eq 2 # un estudiante y una ayudane
      expect(Person1.all_instances.any?{|s| s.is_a?Student3}).to be true
      expect(Person1.all_instances.any?{|s| s.is_a?AssistantProfessor}).to be true
      expect(Person1.find_by_full_name("camila").length).to eq 1
      expect(Person1.find_by_full_name("camila").first.is_a?Student3).to be true
      expect(Person1.find_by_full_name("martina").length).to eq 1
      expect(Person1.find_by_full_name("martina").first.is_a?AssistantProfessor).to be true
      expect{Student3.find_by_type("a")}.to raise_error(RuntimeError)

    end
  end

  describe 'testeo punto 4' do
    #utilizamos el estudiante 1
    it 'validaciones de tipo' do
      expect{$estudiante1.save!}.to raise_error(RuntimeError)  # Falla! El nombre no es un String!
      $estudiante1.full_name = "pepe botella"
      $estudiante1.save!  # Pasa: grade es nil, pero eso vale.
      expect(Student1.all_instances.last.full_name).to eq "pepe botella"
      $estudiante1.grade = Grade.new
      $estudiante1.grade.value = "nota"
      expect{$estudiante1.save!}.to raise_error(RuntimeError)  # Falla! grade.value no es un Number
    end
    #utilizamos el estudiante 4
    it 'validaciones de contenido' do
      $estudiante4.full_name = ""
      expect{$estudiante4.save!}.to raise_error(RuntimeError) # Falla! El nombre está vacío!
      $estudiante4.full_name = "emanuel ortega"
      $estudiante4.age = 15
      expect{$estudiante4.save!}.to raise_error(RuntimeError)  # Falla! La edad es menor a 18!
      $estudiante4.full_name = "emanuel ortega"
      $estudiante4.age = 101
      expect{$estudiante4.save!}.to raise_error(RuntimeError)  # Falla! La edad es mayor a 100!
      $estudiante4.age = 22
      $estudiante4.grades.push(Grade.new)
      $estudiante4.grades.last.value=0
      expect{$estudiante4.save!}.to raise_error(RuntimeError) #Falla! grade.value no es > 2!

    end
    it 'valores por defecto ' do
      expect($estudiante5.full_name).to eq "natalia natalia"
      $estudiante5.full_name = nil
      $estudiante5.save!
      expect($estudiante5.full_name).to eq nil
      expect(Student5.find_by_full_name(nil).length).to eq 0 #porque se pone el default si es nil cuando se salva
      expect(Student5.find_by_full_name("natalia natalia").length).to eq 1
      $estudiante5.refresh!
      expect($estudiante5.full_name).to eq "natalia natalia"
    end
  end

end

