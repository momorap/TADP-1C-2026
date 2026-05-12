describe 'testeo de implementaciones' do
  describe 'test punto 1' do
    it 'test has_one' do
      p = Person.new
      p.first_name = "raul"   # Esto funciona
      p.last_name = 8         # Esto también. Por ahora…
      expect(p.last_name).to be 8
      expect(Grade.atributos[:value]).to eq Numeric
    end
    it 'test save' do
      p = Person.new
      p.first_name = "raul"
      p.last_name = "porcheto"
      p.age = 8
      p.admin = true
      p.save!
      expect(p.id).not_to be_nil          # tiene un id
    end
    it 'test refresh!' do
      p = Person.new
      p.first_name = "jose"
      p.last_name = "porcheto"
      p.age = 8
      p.admin = true
      p.save!
      p.first_name = "pepe"
      expect(p.first_name).to eq "pepe"              # Retorna "pepe"
      p.refresh!
      expect(p.first_name).to eq "jose"               # Retorna "jose"
      expect { Person.new.refresh! }.to raise_error(RuntimeError, "No fue persistido")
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
  end
  describe 'test punto 2' do
    before(:each) do
      TADB::DB.clear_all
    end
    it 'test all instances' do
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
      expect(Point.all_instances[0].x).to eq(2)
      expect(Point.all_instances[0].y).to eq(5)
      expect(Point.all_instances[1].x).to eq(1)
      expect(Point.all_instances[1].y).to eq(3)
      expect(Point.all_instances.length).to eq 2
    end
  end
end

