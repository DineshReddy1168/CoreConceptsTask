package com.project.core;

public class Account {
    
	private User user;
    private double balance;

    public Account(User user,double balance) {
    	this.user=user;
        this.balance = balance;
    }

    public User getUser() {
    	return user;
    	} 
    
    public String getCardNumber() {
    	return user.getCardNumber(); 
    	}
    
    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if(amount > 0) {
            balance += amount;
        }
    }

    public boolean withdraw(double amount) {
        if(amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false; 
    }

    public String toFileString() {
        return user.getCardNumber() + "," + user.getPin() + "," +balance;
    }

    public static Account fromFileString(String line) {
        String[] parts = line.split(",");
        User user = new User(parts[0], parts[1]);
        return new Account(user, Double.parseDouble(parts[2]));
    }
}
