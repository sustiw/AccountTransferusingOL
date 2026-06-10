package com.banking;

import java.math.BigDecimal;

public class TransferService {


    public void transfer(Account accountA, Account accountB, BigDecimal amount) {
        if (accountA == null || accountB == null || amount == null) {
            throw new NullPointerException("accounta ,accuntB and amount can nor be null");
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("insufffient balance or  zero amount transfer");
        }

        int maxRetries = 100;
        int attmeps = 0;

        while (attmeps < maxRetries) {
            int versionAcurrentValue = accountA.getVersion();
            int versionBcurrentValue = accountB.getVersion();

            synchronized (accountA) {
                synchronized (accountB) {

                    boolean debitSuccess = accountA.debit(amount, versionAcurrentValue);
                    if (debitSuccess) {
                        boolean creditSuccess = accountB.credit(amount, versionBcurrentValue);
                        if (creditSuccess) {
                            return;
                        } else {
                            accountA.credit(amount, accountA.getVersion());
                        }
                    }

                }
            }
            attmeps++;
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

    }
}
