program TestGlobals;
var x : Integer
procedure Increase;
begin
  x := x + 5;
end;
function Multiply(a: Integer): Integer;
begin
  result := a * 2;
end;
begin
  x := 10;
  WriteLn(x);
  Increase();
  WriteLn(x);
  WriteLn(Multiply(x));
end.
