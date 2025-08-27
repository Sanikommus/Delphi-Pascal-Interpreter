// Encapsulation Test Case
program Test3_Encapsulation;

type
  BankAccount = class
  private
    accountNumber: String;
    balance: Integer;
  
  public
    // Constructor to initialize the account
    constructor Create(accNum: String, bal: Integer);
    begin
      accountNumber := accNum;
      balance := bal;
    end;

    // Public method to display account info
    procedure ShowAccountInfo;
    begin
      WriteLn('Account Number:');
      WriteLn(accountNumber);
      WriteLn('Balance:');
      WriteLn(balance);
    end;

    // Public method to deposit money
    procedure Deposit(amount: Integer);
    begin
      balance := balance + amount;
      WriteLn('Deposited:');
      WriteLn(amount);
      WriteLn('Updated Balance:');
      WriteLn(balance);
    end;
  end;

var
  myAccount: BankAccount
begin
  // Creating a new BankAccount object
  myAccount := BankAccount.Create('12345ABC', 1000);

  // Displaying initial account info
  myAccount.ShowAccountInfo();

  // Depositing amount to test encapsulation
  myAccount.Deposit(500);

  WriteLn('Encapsulation test completed.');
end.