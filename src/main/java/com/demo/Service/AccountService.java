package com.demo.Service;

import com.demo.Model.Account;
import java.util.ArrayList;
import java.util.List;

public class AccountService {

    private static List<Account> accountList = new ArrayList<>();

    // ── Save ─────────────────────────────────────────────
    public void save(Account account) {
        accountList.add(account);
    }

    // ── Get all accounts ──────────────────────────────────
    public List<Account> getAllAccounts() {
        return accountList;
    }

    // ── Get PENDING accounts (not yet verified) ───────────
    public List<Account> getPendingAccounts() {
        List<Account> result = new ArrayList<>();
        for (Account acc : accountList) {
            if ("PENDING".equals(acc.getStatus())) {
                result.add(acc);
            }
        }
        return result;
    }

    // ── Get ACTIVE accounts (approved) ───────────────────
    public List<Account> getActiveAccounts() {
        List<Account> result = new ArrayList<>();
        for (Account acc : accountList) {
            if ("ACTIVE".equals(acc.getStatus())) {
                result.add(acc);
            }
        }
        return result;
    }

    // ── Get INACTIVE accounts (declined) ─────────────────
    public List<Account> getInactiveAccounts() {
        List<Account> result = new ArrayList<>();
        for (Account acc : accountList) {
            if ("INACTIVE".equals(acc.getStatus())) {
                result.add(acc);
            }
        }
        return result;
    }

    // ── Approve → sets status to ACTIVE ──────────────────
    public void approveAccount(String accountNumber) {
        Account acc = findByAccountNumber(accountNumber);
        if (acc != null) {
            acc.setStatus("ACTIVE");
        }
    }

    // ── Decline → sets status to INACTIVE ────────────────
    public void declineAccount(String accountNumber) {
        Account acc = findByAccountNumber(accountNumber);
        if (acc != null) {
            acc.setStatus("INACTIVE");
        }
    }

    // ── Find by account number ────────────────────────────
    public Account findByAccountNumber(String accountNumber) {
        for (Account acc : accountList) {
            if (acc.getAccountNumber().equals(accountNumber)) {
                return acc;
            }
        }
        return null;
    }

    public int getTotalAccounts() { return accountList.size(); }
}