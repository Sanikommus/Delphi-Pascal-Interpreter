program TestWhileBreakContinue;
var i : Integer
begin
  i := 1;
  while i <= 10 do
  begin
    if i = 5 then 
      break;     
    WriteLn(i);
    i := i + 1;
  end;
  WriteLn('Done with while loop.');
end.
