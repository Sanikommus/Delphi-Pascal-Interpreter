program TestLoops;
var i : Integer
begin
  WriteLn('Ascending loop with break:');
  for i := 1 to 10 do
  begin
    if i = 5 then 
      break;
    WriteLn(i);  
  end;
  
  WriteLn('Descending loop with continue:');
  for i := 10 downto 1 do
  begin
    if i = 8 then 
      continue;
    WriteLn(i);  
  end;
end.