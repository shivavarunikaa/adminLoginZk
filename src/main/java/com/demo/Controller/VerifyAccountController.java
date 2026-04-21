package com.demo.Controller;

import com.demo.Model.Account;
import com.demo.Service.AccountService;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Div;
import org.zkoss.zul.Label;
import org.zkoss.zul.Messagebox;

import java.util.List;

public class VerifyAccountController extends SelectorComposer<Component> {

    // ── Wired from ZUL ───────────────────────────────────
    @Wire private Label lblName;
    @Wire private Label lblDob;
    @Wire private Label lblPhone;
    @Wire private Label lblEmail;
    @Wire private Label lblAddress;
    @Wire private Div   cardPanel;
    @Wire private Div   noPendingPanel;

    private AccountService accountService = new AccountService();
    private List<Account>  pendingList;
    private int            currentIndex   = 0;
    private Account        currentAccount = null;

    // ── On page load ──────────────────────────────────────
    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        loadPendingAccounts();
    }

    // ── Load all PENDING accounts ─────────────────────────
    private void loadPendingAccounts() {
        pendingList  = accountService.getPendingAccounts();
        currentIndex = 0;
        showCurrent();
    }

    // ── Show current account details ──────────────────────
    private void showCurrent() {
        if (pendingList == null || pendingList.isEmpty()) {
            cardPanel.setVisible(false);
            noPendingPanel.setVisible(true);
            currentAccount = null;
            return;
        }

        cardPanel.setVisible(true);
        noPendingPanel.setVisible(false);

        currentAccount = pendingList.get(currentIndex);

        lblName.setValue(currentAccount.getAccountHolderName());
        lblDob.setValue(currentAccount.getDob());
        lblPhone.setValue(currentAccount.getPhoneNumber());
        lblEmail.setValue(currentAccount.getEmail());
        lblAddress.setValue(currentAccount.getAddress());
    }

    // ── Approve → ACTIVE ─────────────────────────────────
    @Listen("onClick = #btnApprove")
    public void onApprove() {
        if (currentAccount == null) return;

        accountService.approveAccount(currentAccount.getAccountNumber());

        Messagebox.show(
            currentAccount.getAccountHolderName() + "'s account is now ACTIVE!",
            "Approved",
            Messagebox.OK,
            Messagebox.INFORMATION,
            evt -> moveToNext()
        );
    }

    // ── Decline → INACTIVE ────────────────────────────────
    @Listen("onClick = #btnDecline")
    public void onDecline() {
        if (currentAccount == null) return;

        accountService.declineAccount(currentAccount.getAccountNumber());

        Messagebox.show(
            currentAccount.getAccountHolderName() + "'s account is now INACTIVE.",
            "Declined",
            Messagebox.OK,
            Messagebox.EXCLAMATION,
            evt -> moveToNext()
        );
    }

    // ── Reload pending list ───────────────────────────────
    // ── Header Nav ────────────────────────────────────────
    @Listen("onClick = #btnNavDashboard")
    public void onNavDashboard() {
        Executions.getCurrent().sendRedirect("dashboard.zul");
    }
    @Listen("onClick = #btnNavCreate")
    public void onNavCreate() {
        Executions.getCurrent().sendRedirect("newAccount.zul");
    }
    @Listen("onClick = #btnNavVerify")
    public void onNavVerify() {
        Executions.getCurrent().sendRedirect("verifyAccount.zul");
    }
    @Listen("onClick = #btnNavView")
    public void onNavView() {
        Executions.getCurrent().sendRedirect("viewAccount.zul");
    }
    @Listen("onClick = #btnPending")
    public void onPending() {
        loadPendingAccounts();
    }

    // ── Home ─────────────────────────────────────────────
    @Listen("onClick = #btnHome")
    public void onHome() {
        Executions.getCurrent().sendRedirect("dashboard.zul");
    }

    // ── Move to next pending account ──────────────────────
    private void moveToNext() {
        pendingList = accountService.getPendingAccounts();

        if (pendingList.isEmpty()) {
            currentIndex   = 0;
            currentAccount = null;
            showCurrent();
            return;
        }

        if (currentIndex >= pendingList.size()) {
            currentIndex = 0;
        }

        showCurrent();
    }
}