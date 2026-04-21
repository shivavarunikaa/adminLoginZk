package com.demo.Controller;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Datebox;
import org.zkoss.zul.Label;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.Textbox;

import com.demo.Model.Account;
import com.demo.Service.AccountService;

public class CreateAccountController extends SelectorComposer<Component> {

    @Wire private Textbox    txtName;
    @Wire private Datebox    txtDob;
    @Wire private Radiogroup genderGroup;
    @Wire private Textbox    txtAddress;
    @Wire private Textbox    txtPhone;
    @Wire private Textbox    txtEmail;
    @Wire private Label      errorLabel;

    private AccountService accountService = new AccountService();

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

    @Listen("onClick = #btnLogout")
    public void onLogout() {
        Executions.getCurrent().sendRedirect("login.zul");
    }

    // ── Page Buttons ──────────────────────────────────────
    @Listen("onClick = #btnHome")
    public void onHome() {
        Executions.getCurrent().sendRedirect("dashboard.zul");
    }

    @Listen("onClick = #btnSave")
    public void onSave() {
        if (!validateInputs()) return;
        Account account = buildAccount();
        accountService.save(account);
        showSuccess("Account saved! Account No: " + account.getAccountNumber());
        clearFields();
    }

    @Listen("onClick = #btnVerify")
    public void onSaveAndVerify() {
        if (!validateInputs()) return;
        Account account = buildAccount();
        accountService.save(account);
        Messagebox.show(
            "Account created!\nAccount Number: " + account.getAccountNumber(),
            "Success", Messagebox.OK, Messagebox.INFORMATION
        );
        Executions.getCurrent().sendRedirect("dashboard.zul");
    }

    // ── Helpers ───────────────────────────────────────────
    private Account buildAccount() {
        String name          = txtName.getValue().trim();
        String dob           = txtDob.getText();
        String gender        = getSelectedGender();
        String phone         = txtPhone.getValue().trim();
        String email         = txtEmail.getValue().trim();
        String address       = txtAddress.getValue().trim();
        String accountNumber = "ACC" + System.currentTimeMillis();

        return new Account(name, accountNumber, 0.0, gender, phone, email, address, dob);
    }

    private String getSelectedGender() {
        Radio selected = genderGroup.getSelectedItem();
        return (selected != null) ? selected.getLabel() : "Not specified";
    }

    private boolean validateInputs() {
        if (txtName.getValue().trim().isEmpty()) {
            showError("Full Name is required."); return false;
        }
        if (txtDob.getValue() == null) {
            showError("Date of Birth is required."); return false;
        }
        LocalDate dob   = txtDob.getValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        int age = Period.between(dob, LocalDate.now()).getYears();
        if (age < 18) {
            showError("User must be at least 18 years old."); return false;
        }
        String phone = txtPhone.getValue().trim();
        if (phone.isEmpty()) {
            showError("Phone Number is required."); return false;
        }
        if (!phone.matches("\\d{10}")) {
            showError("Phone Number must be 10 digits."); return false;
        }
        String email = txtEmail.getValue().trim();
        if (email.isEmpty()) {
            showError("Email Address is required."); return false;
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showError("Enter a valid email address."); return false;
        }
        hideError();
        return true;
    }

    private void showError(String message) {
        errorLabel.setValue(message);
        errorLabel.setVisible(true);
    }

    private void hideError() {
        errorLabel.setValue("");
        errorLabel.setVisible(false);
    }

    private void showSuccess(String message) {
        Messagebox.show(message, "Saved", Messagebox.OK, Messagebox.INFORMATION);
    }

    private void clearFields() {
        txtName.setValue("");
        txtDob.setValue(null);
        txtAddress.setValue("");
        txtPhone.setValue("");
        txtEmail.setValue("");
        genderGroup.setSelectedIndex(-1);
        hideError();
    }
}