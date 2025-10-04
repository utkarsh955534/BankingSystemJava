import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;


class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String msg) {
        super(msg);
    }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String msg) {
        super(msg);
    }
}


abstract class Account {
    private static int idCounter = 100;
    private int accountNumber;
    private String holderName;
    protected double balance;

    public Account(String holderName, double balance) {
        this.holderName = holderName;
        this.balance = balance;
        this.accountNumber = ++idCounter;
    }

    public int getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public abstract void deposit(double amt) throws InvalidAmountException;
    public abstract void withdraw(double amt) throws InsufficientBalanceException, InvalidAmountException;

    public String displayDetails() {
        return "Account No: " + accountNumber + "\nHolder: " + holderName + "\nBalance: " + balance;
    }
}


class SavingsAccount extends Account {
    private static final double MIN_BALANCE = 500;

    public SavingsAccount(String holderName, double balance) {
        super(holderName, balance);
    }

    @Override
    public void deposit(double amt) throws InvalidAmountException {
        if (amt <= 0) throw new InvalidAmountException("Deposit amount must be positive!");
        balance += amt;
    }

    @Override
    public void withdraw(double amt) throws InsufficientBalanceException, InvalidAmountException {
        if (amt <= 0) throw new InvalidAmountException("Withdrawal amount must be positive!");
        if (balance - amt < MIN_BALANCE)
            throw new InsufficientBalanceException("Maintain minimum balance of " + MIN_BALANCE);
        balance -= amt;
    }
}


class CurrentAccount extends Account {
    private static final double OVERDRAFT_LIMIT = -10000;

    public CurrentAccount(String holderName, double balance) {
        super(holderName, balance);
    }

    @Override
    public void deposit(double amt) throws InvalidAmountException {
        if (amt <= 0) throw new InvalidAmountException("Deposit amount must be positive!");
        balance += amt;
    }

    @Override
    public void withdraw(double amt) throws InsufficientBalanceException, InvalidAmountException {
        if (amt <= 0) throw new InvalidAmountException("Withdrawal amount must be positive!");
        if (balance - amt < OVERDRAFT_LIMIT)
            throw new InsufficientBalanceException("Overdraft limit exceeded!");
        balance -= amt;
    }
}


class Bank {
    private java.util.List<Account> accounts = new ArrayList<>();

    public void createAccount(String name, int type, double balance) {
        if (type == 1)
            accounts.add(new SavingsAccount(name, balance));
        else
            accounts.add(new CurrentAccount(name, balance));
    }

    public Account findAccount(int accNo) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber() == accNo) return acc;
        }
        return null;
    }

    public java.util.List<Account> getAccounts() {
        return accounts;
    }
}


public class BankSystem extends JFrame {
    private Bank bank = new Bank();
    private JTextArea outputArea;

    public BankSystem() {
        setTitle("Bank System - Swing Interface");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

  
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        
        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 10));
        JButton btnCreate = new JButton("Create Account");
        JButton btnDeposit = new JButton("Deposit");
        JButton btnWithdraw = new JButton("Withdraw");
        JButton btnBalance = new JButton("Balance Enquiry");
        JButton btnShowAll = new JButton("Show All Accounts");
        JButton btnExit = new JButton("Exit");

        panel.add(btnCreate);
        panel.add(btnDeposit);
        panel.add(btnWithdraw);
        panel.add(btnBalance);
        panel.add(btnShowAll);
        panel.add(btnExit);

        add(panel, BorderLayout.SOUTH);

        
        btnCreate.addActionListener(e -> createAccount());
        btnDeposit.addActionListener(e -> deposit());
        btnWithdraw.addActionListener(e -> withdraw());
        btnBalance.addActionListener(e -> balanceEnquiry());
        btnShowAll.addActionListener(e -> showAllAccounts());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void createAccount() {
        String name = JOptionPane.showInputDialog(this, "Enter Name:");
        if (name == null || name.isEmpty()) return;

        String[] options = {"Savings", "Current"};
        int type = JOptionPane.showOptionDialog(this, "Select Account Type", "Type",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]) + 1;

        double bal = Double.parseDouble(JOptionPane.showInputDialog(this, "Enter Initial Balance:"));
        bank.createAccount(name, type, bal);
        outputArea.append("Account created successfully for " + name + "\n");
    }

    private void deposit() {
        int accNo = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Account No:"));
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            JOptionPane.showMessageDialog(this, "Account not found!");
            return;
        }

        double amt = Double.parseDouble(JOptionPane.showInputDialog(this, "Enter Amount:"));
        try {
            acc.deposit(amt);
            outputArea.append("Deposited " + amt + " in account " + accNo + "\n");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void withdraw() {
        int accNo = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Account No:"));
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            JOptionPane.showMessageDialog(this, "Account not found!");
            return;
        }

        double amt = Double.parseDouble(JOptionPane.showInputDialog(this, "Enter Amount:"));
        try {
            acc.withdraw(amt);
            outputArea.append("Withdrawn " + amt + " from account " + accNo + "\n");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void balanceEnquiry() {
        int accNo = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Account No:"));
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            JOptionPane.showMessageDialog(this, "Account not found!");
            return;
        }
        JOptionPane.showMessageDialog(this, acc.displayDetails());
    }

    private void showAllAccounts() {
        if (bank.getAccounts().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No accounts found!");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Account a : bank.getAccounts()) {
            sb.append(a.displayDetails()).append("\n----------------------\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankSystem().setVisible(true));
    }
}
