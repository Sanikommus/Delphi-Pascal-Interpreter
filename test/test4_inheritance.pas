program TestInheritance;

type
  // Base class
  Animal = class
  private
    name: String;
  public
    constructor Create(n: String);
    begin
      name := n;
    end;

    procedure Speak;
    begin
      WriteLn('Animal named ');
      WriteLn(name);
      WriteLn('makes a generic sound.');
    end;
  end;

type
  // Derived class (inheritance)
  Dog = class(Animal)
  public
    constructor Create(n: String);
    begin
      // We are not calling inherited, but the merged 'name' field is accessible.
      name := n;
    end;

    procedure Speak;
    begin
      WriteLn('Dog named ');
      WriteLn(name);
      WriteLn('says: Woof!');
    end;
  end;



begin
  a := Animal.Create('Dog');
  a.Speak();

  d := Dog.Create('Bunny');
  d.Speak();
end.