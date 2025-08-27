// Test Case for Constructors and Destructors with Grammar-Compatible Print Statements
program Test_Constructors_Destructors;
type
  Device = class
  private
    deviceName: String;
    deviceID: Integer;
  public
    // Constructor
    constructor Create(name: String, id: Integer);
    begin
      WriteLn('Creating Device...');
      WriteLn('Device Name:');
      WriteLn(name);
      WriteLn('Device ID:');
      WriteLn(id);
      deviceName := name;
      deviceID := id;
    end;

    // Destructor
    destructor Destroy; override;
    begin
      WriteLn('Destroying Device:');
      WriteLn('Name:');
      WriteLn(deviceName);
      WriteLn('ID:');
      WriteLn(deviceID);
    end;

    procedure ShowDetails;
    begin
      WriteLn('Printing Device Information:');
      WriteLn('Name:');
      WriteLn(deviceName);
      WriteLn('ID:');
      WriteLn(deviceID);
    end;
  end;



begin
  device1 := Device.Create('Smartphone', 101);
  device2 := Device.Create('Tablet', 202);

  device1.ShowDetails();
  device2.ShowDetails();

  WriteLn('Invoking destructors...');
  device1.Free();
  device2.Free();
end.
