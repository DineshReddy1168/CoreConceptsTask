package com.project.core;

public class User {
	
	    private String cardNumber;
	    private String pin;

	    public User(String cardNumber, String pin) {
	        this.cardNumber = cardNumber;
	        this.pin = pin;
	    }

	    public String getCardNumber() {
	        return cardNumber;
	    }

	    public boolean validatePin(String inputPin) {
	        return this.pin.equals(inputPin);
	    }

	    public void updatePin(String newPin) {
	        this.pin = newPin;
	    }

	    public String getPin() {
	        return pin;
	    }

}