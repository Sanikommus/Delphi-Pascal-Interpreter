program TestScopes;
var a : Integer
begin
  a := 5;
  WriteLn(a);        
  begin
    var a : Integer;
    a := 10;
    WriteLn(a);       
  end;
  WriteLn(a);         
end.
