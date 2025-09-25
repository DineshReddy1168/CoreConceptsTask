package com.project.factory;

import com.project.operations.ATMOperations;
import com.project.service.ATM;

public class ATMFactory {

    public static ATMOperations createATM() {
        return new ATM();
    }
}
