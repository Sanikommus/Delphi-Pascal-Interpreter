program TestConstantPropagation;
var v : Integer
begin
  v := 2*(10+11);
  WriteLn(v);
  v := v + 2*3;
  WriteLn(v);  
end.
