package com.demo.Controller;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Sessions;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Label;
import org.zkoss.zul.Textbox;

public class LoginController extends SelectorComposer<Component> {

    @Wire private Textbox txtUsername;
    @Wire private Textbox txtPassword;
    @Wire private Label   errorLabel;

    // Hardcoded admin credentials
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    @Listen("onClick = #btnLogin")
    public void onLogin() {
        String username = txtUsername.getValue().trim();
        String password = txtPassword.getValue().trim();

        // Empty check
        if (username.isEmpty()) {
            showError("Username is required.");
            return;
        }
        if (password.isEmpty()) {
            showError("Password is required.");
            return;
        }

        // Credential check
        if ((ADMIN_USERNAME.equals(username) &&
            ADMIN_PASSWORD.equals(password) )|| "varuni".equals(username) && "varuni123".equals(password)){
            // Success — go to dashboard
        	  Sessions.getCurrent().setAttribute("loggedUser", username);
            hideError();
            Executions.getCurrent().sendRedirect("dashboard.zul");
        } else {
            showError("Invalid username or password.");
        }
    }

    private void showError(String message) {
        errorLabel.setValue(message);
        errorLabel.setVisible(true);
    }

    private void hideError() {
        errorLabel.setValue("");
        errorLabel.setVisible(false);
    }
}