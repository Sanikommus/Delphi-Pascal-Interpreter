program Test4_Interfaces;

type
  Vehicle = interface
    procedure Drive;
    procedure Stop;
  end;

type
  Car = class(Vehicle)
  private
    running: Boolean;

  public
    constructor Create;
    begin
      running := False;
    end;

    procedure Drive;
    begin
      running := True;
      WriteLn('Car is now driving...');
    end;

    procedure Stop;
    begin
      running := False;
      WriteLn('Car has stopped.');
    end;
  end;

var
  myCar: Vehicle

begin
  myCar := Car.Create();
  myCar.Drive();
  myCar.Stop();
  WriteLn('Interface test done');
end.
