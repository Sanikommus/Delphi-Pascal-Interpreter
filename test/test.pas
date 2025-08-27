program Test_Interface_Appliances;

type
  // Interface: Appliance
  IAppliance = interface
    procedure TurnOn;
    procedure TurnOff;
  end;

type
  // Class: Fan implementing IAppliance
  Fan = class(IAppliance)
  private
    isOn: Boolean;
  public
    constructor Create;
    begin
      isOn := False;
    end;

    procedure TurnOn;
    begin
      isOn := True;
      WriteLn('Fan is now ON.');
    end;

    procedure TurnOff;
    begin
      isOn := False;
      WriteLn('Fan is now OFF.');
    end;
  end;

type
  // Class: Light implementing IAppliance
  Light = class(IAppliance)
  private
    isOn: Boolean;
  public
    constructor Create;
    begin
      isOn := False;
    end;

    procedure TurnOn;
    begin
      isOn := True;
      WriteLn('Light is now ON.');
    end;

    procedure TurnOff;
    begin
      isOn := False;
      WriteLn('Light is now OFF.');
    end;
  end;



begin
  // Create and test Fan
  myFan := Fan.Create();
  myFan.TurnOn();
  myFan.TurnOff();

  // Create and test Light
  myLight := Light.Create();
  myLight.TurnOn();
  myLight.TurnOff();

  WriteLn('Appliance Interface Test Completed.');
end.
