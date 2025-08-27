// Test Case for Multiple Classes and Objects
program Test_Multiple_Classes_Objects;

type
  // Book class
  Book = class
  public
    title: String;
    author: String;

    constructor Create(t: String, a: String);
    begin
      title := t;
      author := a;
    end;

    procedure ShowDetails;
    begin
      WriteLn('Book Title: ');
      WriteLn(title);
      WriteLn('Author: ');
      WriteLn(author);
    end;
  end;

type 
  Library = class
  public
    name: String;

    constructor Create(n: String);
    begin
      name := n;
    end;

    procedure ShowLibrary;
    begin
      WriteLn('Library Name: ');
      WriteLn(name);
    end;
  end;


begin
  // Create objects for Book and Library
  myBook := Book.Create('1999', 'Chandan Abhishek');
  myLibrary := Library.Create('Central Library');
  
  // Display details
  myBook.ShowDetails();
  myLibrary.ShowLibrary();
  
  WriteLn('Multiple Classes and Objects Test Completed.');
end.
