program TestParameters;
var a : Integer
var b : Integer
function Add(x: Integer, y: Integer): Integer;
begin
  result := x + y;
end;
begin
  a := 3;
  b := 4;
  WriteLn(Add(a, b));    
  WriteLn(Add(2, 3));    
  WriteLn(2*(10+11));   
end.
