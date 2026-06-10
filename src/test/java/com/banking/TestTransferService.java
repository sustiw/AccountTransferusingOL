package com.banking;

import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TestTransferService {

    @Test
    public void testTransferService() {

        Account accountA = new Account(1001, new BigDecimal("100.0"));
        Account accountB = new Account(1002, new BigDecimal("100.0"));

        TransferService transferService = new TransferService();
        transferService.transfer(accountA, accountB, new BigDecimal("20.0"));

        Assert.assertEquals(new BigDecimal("80.0"), accountA.getBalance());
        Assert.assertEquals(new BigDecimal("120.0"), accountB.getBalance());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferServiceWithNotNullValue() {

        Account accountA = new Account(1001, new BigDecimal("100.0"));
        Account accountB = new Account(1002, new BigDecimal("100.0"));

        TransferService transferService = new TransferService();
        transferService.transfer(null, null, null);
        Assert.assertEquals(new BigDecimal("100.0"), accountA.getBalance());
        Assert.assertEquals(new BigDecimal("100.0"), accountB.getBalance());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTransferServiceWithnegativeAmount() {

        Account accountA = new Account(1001, new BigDecimal("100.0"));
        Account accountB = new Account(1002, new BigDecimal("100.0"));

        TransferService transferService = new TransferService();
        transferService.transfer(accountA, accountB, new BigDecimal("-20.0"));
        Assert.assertEquals(new BigDecimal("100.0"), accountA.getBalance());
        Assert.assertEquals(new BigDecimal("100.0"), accountB.getBalance());
    }


    @Test
    public void testTransferServiceConncurrent() {

        Account accountA = new Account(1001, new BigDecimal("100.0"));
        Account accountB = new Account(1002, new BigDecimal("100.0"));

        TransferService transferService = new TransferService();
        BigDecimal transferAmount = new BigDecimal("1.0");

        ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
        int numberOftransaction = 10;

        for (int i = 0; i < numberOftransaction; i++) {

            if (i % 2 == 0) {
                executorService.execute(
                        () ->
                                transferService.transfer(accountA, accountB, transferAmount)
                );

            } else {
                executorService.execute(
                        () ->
                                transferService.transfer(accountB, accountA, transferAmount)
                );

            }

        }

        executorService.close();

        Assert.assertEquals(new BigDecimal("100.0"), accountA.getBalance());
        Assert.assertEquals(new BigDecimal("100.0"), accountB.getBalance());
    }

    @Test
    public void testTransferServiceConncurrentWithSingleway() {

        Account accountA = new Account(1001, new BigDecimal("100.0"));
        Account accountB = new Account(1002, new BigDecimal("100.0"));

        TransferService transferService = new TransferService();
        BigDecimal transferAmount = new BigDecimal("1.0");

        ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
        int numberOftransaction = 100;

        for (int i = 0; i < numberOftransaction; i++) {

            executorService.execute(
                    () ->
                            transferService.transfer(accountA, accountB, transferAmount)
            );

        }

        executorService.close();

        Assert.assertEquals(new BigDecimal("0.0"), accountA.getBalance());
        Assert.assertEquals(new BigDecimal("200.0"), accountB.getBalance());
    }


    @Test
    public void testTransferServiceConncurrentHigh() {

        Account accountA = new Account(1001, new BigDecimal("100000.0"));
        Account accountB = new Account(1002, new BigDecimal("100000.0"));

        TransferService transferService = new TransferService();
        BigDecimal transferAmount = new BigDecimal("1.0");

        ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
        int numberOftransaction = 10000;

        for (int i = 0; i < numberOftransaction; i++) {

            executorService.execute(
                    () ->
                            transferService.transfer(accountA, accountB, transferAmount)
            );

        }

        executorService.close();

        Assert.assertEquals(new BigDecimal("0.0"), accountA.getBalance());
        Assert.assertEquals(new BigDecimal("20000.0"), accountB.getBalance());
    }
}
