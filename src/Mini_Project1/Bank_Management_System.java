package Mini_Project1;

import java.nio.channels.ConnectionPendingException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

class Bank{
	String query;
	int pin;
	
	public void NewAccount() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		String query = "INSERT INTO AccountHolder(Name,EmailId,ContactNumber,Branch,Type,AadharCard,PanCard,Balance,pin,Address) values(?,?,?,?,?,?,?,?,?,?)"; 
		System.out.println("Welcome to ATM");
		System.out.println("Enter your Name: ");
		String Name = sc.next();
		System.out.println("Enter your EmailId: ");
		String EmailId = sc.next();
		System.out.println("Enter your Contact Number: ");
		Long ContactNumber = sc.nextLong();
	    System.out.println("Enter Branch: ");
		String Branch = sc.next();
		System.out.println("Enter the AccountType(Saving/Current): ");
		String Type = sc.next();
		System.out.println("Enter your Aadhar Card Number: ");
		long AadharCard = sc.nextLong();
		System.out.println("Enter your PanCard: ");
		long PanCard = sc.nextLong();
		System.out.println("Enter the balance: ");
		long Balance = sc.nextLong();
		System.out.println("Enter the pin: ");
		int pin=sc.nextInt();
		System.out.println("Enter the Address: ");
		String Address = sc.next();
		
		PreparedStatement ps = conn.prepareStatement(query);
		ps.setString(1, Name);
		ps.setString(2, EmailId);
		ps.setLong(3, ContactNumber);
		ps.setString(4, Branch);
		ps.setString(5, Type);
		ps.setLong(6, AadharCard);
		ps.setLong(7, PanCard);
		ps.setLong(8, Balance);
		ps.setInt(9, pin);
		ps.setString(10, Address) ;
		
		int i = ps.executeUpdate();
		if(i> 0) {
			System.out.println("Account Created SuccessFully!!");
		}
		else {
			System.out.println("Account Creation Failed......");
		}
		
		
	} 
	public void DepositAmount() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		this.query ="Select Balance from accountholder where pin = ?";
		System.out.println("Enter your pin: ");
	    int pin = sc.nextInt();
	    
	    PreparedStatement ps = conn.prepareStatement(query);
	    ps.setInt(1, pin);
	    
	    ResultSet rSet = ps.executeQuery();
		
	    if(rSet.next()) {
	    Long  Balance = rSet.getLong(1);
	    
	    System.out.println("Enter your Amount: ");
	    long Amount = sc.nextLong();
	    Balance += Amount;
	    
	    String queryDeposit ="update accountholder set Balance = ? where pin=?";
	    PreparedStatement ps1 = conn.prepareStatement(queryDeposit);
	    ps1.setLong(1, Balance);
	    ps1.setInt(2, pin);
	    
	    int i1 = ps1.executeUpdate();
	    
	    if(i1 > 0) {
	    	System.out.println("Amount Deposited Successfully!!!");
	    	
	    	//Insert transaction Record!
	    	String insertTransaction = "insert transactionhistory (accountPin, transactionType, amount) values(?, 'Deposit', ?)";
	    	PreparedStatement ps2 = conn.prepareStatement(insertTransaction);
	    	ps2.setInt(1, pin);
	    	ps2.setLong(2, Amount);
	    	ps2.executeUpdate();
	    }
	    else {
	    	System.out.println("Transaction Failed!!");
	    }
	   }
	    
	}
	
	public void withdrawAmount() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		query = "Select Balance from accountholder where pin = ?";
		System.out.println("Enter your pin: ");
		int pin = sc.nextInt();
		
		PreparedStatement ps = conn.prepareStatement(query);
		ps.setInt(1, pin);
		ResultSet rSet = ps.executeQuery();
		
		if(rSet.next()) {
			long Balance =  rSet.getLong(1);
			System.out.println("Current Balance: "+Balance);
			
			System.out.println("enter your amount: ");
			long Amount = sc.nextLong();
			
			if(Amount > 0 && Amount < Balance) {
				Balance -= Amount;
				System.out.println("Amount Withdrawal SuccessFully!!! \n Remaining Balance : "+Balance);
				
				query = "Update accountHolder set Balance  = ? where pin = ?";
				PreparedStatement ps1 = conn.prepareStatement(query);
				ps1.setLong(1, Balance);
				ps1.setInt(2, pin);
				
				int i = ps1.executeUpdate();
				
				if(i > 0) {
					System.out.println("Balance Updated After Withdrawal!!");
					
					//insert into records..
					String insertTransaction = "insert into transactionhistory (accountPin, transactionType, amount) values (?, 'Withdraw', ?)";
					PreparedStatement ps2 = conn.prepareStatement(insertTransaction);
					ps2.setInt(1, pin);
					ps2.setLong(2, Amount);
					ps2.executeUpdate();
					
				}else {
					System.out.println("Transaction Failed!!!");
				}
			}else {
					System.out.println("Insufficient Withdrawal Amount!!");
				}
				
			}
		}
		
	
	public void BalanceEnquiry() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		String query = "select Balance from accountholder where pin = ?";
		System.out.println("Enter your pin: ");
		int pin = sc.nextInt();
		
		PreparedStatement ps = conn.prepareStatement(query);
		ps.setInt(1, pin);
		ResultSet rSet = ps.executeQuery();
		
		while(rSet.next()) {
			System.out.println("Balance Enquiry is: "+rSet.getLong("Balance"));
		}
	}
	public void AllAccountHolderList() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		query = "Select * from accountholder";
		Statement statement = conn.createStatement();
		ResultSet rSet = statement.executeQuery(query);
		
		while(rSet.next()) {
			System.out.println(rSet.getInt(1)+"|"+rSet.getString(2)+"|"+rSet.getString(3)+"|"
					+rSet.getLong(4)+"|"+rSet.getString(5)+"|"+ rSet.getString(6)+"|"
					+rSet.getLong(7)+"|"+rSet.getLong(8)+"|"+rSet.getLong(9)+"|"
					+rSet.getInt(10));
		}
	}
	
	public void CloseAccount() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		System.out.println("Enter your pin: ");
		int pin = sc.nextInt();
		
		query = " delete from accountholder where pin = ?";
		PreparedStatement ps1 = conn.prepareStatement(query);
		ps1.setInt(1, pin);
		int i  = ps1.executeUpdate();
	   System.out.println(i+ "Account Deleted!!");
	}
	public void ModifyAccount() throws ClassNotFoundException,SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
        System.out.println("Enter number: ");
        int number = sc.nextInt();
        System.out.println("Enter your Name: ");
        String Name = sc.next();
        System.out.println("Enter your EmailID: ");
        String EmailId  = sc.next();
        System.out.println("Enter your Contact No: ");
        long ContactNumber = sc.nextLong();
        System.out.println("Enter your Branch: ");
        String Branch = sc.next();
        System.out.println("Account Type: ");
        String Type = sc.next();
        
        query = "update accountholder set Name=?, EmailID = ?, ContactNumber=?, Branch=?, Type=? where number=?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, Name);
        ps.setString(2, EmailId);
        ps.setLong(3, ContactNumber);
        ps.setString(4, Branch);
        ps.setString(5, Type);
        ps.setInt(6, number);
        
        int i = ps.executeUpdate();
        
        if(i > 0) {
        	System.out.println("Your Account Has been Modified Successfully!!");
        }else {
			System.out.println("Modification Not Changee!!");
		}
        
	}
	public void ViewTransactionHistory() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		System.out.println("Enter your pin: ");
		int pin = sc.nextInt();
		
		query = "select transactionType, amount, transactionDate from transactionhistory where accountPin = ? order by transactionDate desc";
		PreparedStatement ps1 = conn.prepareStatement(query);
		ps1.setInt(1, pin);
		ResultSet rSet = ps1.executeQuery();
		
		System.out.println("---------Transaction History---------");
		while(rSet.next()) {
			System.out.println(rSet.getString("transactionType")+ " | " + rSet.getLong("amount") + " | " + rSet.getTimestamp("transactionDate") );
		}
	}
	public void FundTransfer() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		System.out.println("Enter your Pin: ");
		int SenderPin = sc.nextInt();
		System.out.println("Enter Reciever Pin: ");
		int RecieverPin = sc.nextInt();
		System.out.println("Enter Amount to Transfer: ");
		long amount = sc.nextLong();
		
		String checkBal = "select Balance from  accountholder where pin = ?";
		PreparedStatement ps = conn.prepareStatement(checkBal);
		ps.setInt(1, SenderPin);
		ResultSet rSet = ps.executeQuery();
		
		if(rSet.next()) {
			long SenderBalance = rSet.getLong(1);
			if(amount > 0 && SenderBalance >= amount) {
				
				//Deduct from SenderBalance
				String UpdateSender = "update accountholder set Balance = ? where pin = ?";
				PreparedStatement ps1 = conn.prepareStatement(UpdateSender);
				ps1.setLong(1, SenderBalance - amount);
				ps1.setInt(2, SenderPin);
				ps1.executeUpdate();
				
				//Add to reciever
				String UpdateReciver = "update accountholder set Balance = Balance + ? where pin = ?";
				PreparedStatement ps2 = conn.prepareStatement(UpdateReciver);
				ps2.setLong(1, amount);
				ps2.setInt(2, RecieverPin);
				ps2.executeUpdate();
				
				//record transaction
				String transactionRecord = "insert into transactionhistory(accountPin, transactionType, amount) values (?,?,?)";
				
				PreparedStatement ps3 = conn.prepareStatement(transactionRecord);
				ps3.setInt(1, SenderPin);
				ps3.setString(2, "Transfer Sent");
				ps3.setLong(3, amount);
				ps3.executeUpdate();
				
				PreparedStatement ps4 = conn.prepareStatement(transactionRecord);
				ps4.setInt(1, RecieverPin);
				ps4.setString(2, "Transfer Received");
				ps4.setLong(3, amount);
				ps4.executeUpdate();
				
				System.out.println("Transfer Successfullyy!!!");
			}else {
				System.out.println("Insufficient Balance ");
			}
		}else {
			System.out.println("Sender Account Not Found!!");
		}
	}
	public void ApplyLoan() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		System.out.println("Enter your Pin: ");
		int pin = sc.nextInt();
		
		System.out.println("Enter a amount for Loan: ");
		long loanAmount = sc.nextLong();
		
		double interestRate = 8.5;
		double totalAmount = loanAmount + (loanAmount * interestRate / 100);
		
		String sql = "insert into loan(accountPin, loanAmount, interestRate, remainingAmount) values (?,?,?,?)";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, pin);
		ps.setDouble(2, loanAmount);
		ps.setDouble(3, interestRate);
		ps.setDouble(4, totalAmount);
		ps.executeUpdate();
		
		System.out.println("Load Approved for "+loanAmount+ " with the "+ interestRate + "% So, Total Amount to Repay : "+ totalAmount);
	}
	public void PayEMI() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		System.out.println("Enter your pin: ");
		int pin = sc.nextInt();
		
		System.out.println("Enter EMI amount to pay: ");
		double emi = sc.nextDouble();
		
		String query = "select remainingAmount from loan where accountPin=?";
		PreparedStatement ps1 = conn.prepareStatement(query);
		ps1.setInt(1, pin);
		
		ResultSet rSet = ps1.executeQuery();
		
		if(rSet.next()) {
			double remainingAmount = rSet.getInt(1);
			if(emi <= remainingAmount) {
				double newBalance = remainingAmount - emi;
				
				String query1 = "update loan set remainingAmount = ? where accountPin = ?";
				PreparedStatement ps2 = conn.prepareStatement(query1);
				ps2.setDouble(1, newBalance);
				ps2.setInt(2, pin);
				ps2.executeUpdate();
				
				System.out.println("EMI paid. Remaining Loan Balance : "+newBalance);
			}else {
				System.out.println("EMI amount  exceeds  remaining loan balance ");
			}
		}else {
			System.out.println("No active Loan Found!!");
		}
	}
	public void ViewLoanDetails() throws ClassNotFoundException, SQLException
	{
		Scanner sc = new Scanner(System.in);
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		System.out.println("Enter your pin: ");
		int pin = sc.nextInt();
		
		String query = "select loanAmount, interestRate,  remainingAmount, StartDate from loan where accountPin = ? ";
		PreparedStatement ps1 = conn.prepareStatement(query);
		ps1.setInt(1, pin);
		
		ResultSet rSet = ps1.executeQuery();
		
		if(rSet.next()) {
			System.out.println("Loan Amount : "+rSet.getDouble(1));
			System.out.println("Interest Rate: "+rSet.getDouble(2)+"%");
			System.out.println("Remaining Amount: "+rSet.getDouble(3));
			System.out.println("Start Date: "+rSet.getTimestamp(4));
		}else {
			System.out.println("No loan Found!!");
		}
	}
	public void CreditMonthlyInterest() throws ClassNotFoundException, SQLException
	{
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm", "root", "Harish@2704");
		
		String query = "update accountholder set Balance = Balance + (Balance * 0.04/12) where Type = 'Saving'";
		int rows = conn.createStatement().executeUpdate(query);
		
		System.out.println("Monthly Interest Credit to "+rows+" Saving Accounts");
	}
}

public class Bank_Management_System {
	public static void main(String[] args)  throws Exception{
		int choice;
		Bank bank = new Bank();
		do {
			Scanner sc = new Scanner(System.in);
			System.out.println("***********************");
			System.out.println("Bank Management System");
			System.out.println("************************");
			System.out.println("1. New Account");
			System.out.println("2. Deposit Amount");
			System.out.println("3. Withdraw Amount");
			System.out.println("4. Balance Enquiry");
			System.out.println("5. All Account Holder List");
			System.out.println("6. Close an Account");
			System.out.println("7. Modify an Account");
			System.out.println("8. View TransaCtion History");
			System.out.println("9. Fund Transfer");
			System.out.println("10. Apply Loan");
			System.out.println("11. Pay EMI");
			System.out.println("12. View Loan Details");
			System.out.println("13. Credit Monthly Interest");
			System.out.println("14. Exit");
			System.out.println("Enter the Choice[1-14]: ");
			choice = sc.nextInt();
			
			switch (choice){
			case 1: bank.NewAccount(); break;
			case 2: bank.DepositAmount(); break;
			case 3: bank.withdrawAmount(); break;
			case 4: bank.BalanceEnquiry(); break;
			case 5: bank.AllAccountHolderList(); break;
			case 6: bank.CloseAccount(); break;
			case 7: bank.ModifyAccount(); break;
			case 8: bank.ViewTransactionHistory();  break;
			case 9: bank.FundTransfer(); break;
			case 10: bank.ApplyLoan(); break;
			case 11: bank.PayEMI(); break;
			case 12: bank.ViewLoanDetails(); break;
			case 13: bank.CreditMonthlyInterest();
			case 14: System.out.println("Exit"); break;
			default: System.out.println("Invalid Choice!! Please enter a valid option(1-14)");
			
			}
		} while(choice  < 14);
	}

}
