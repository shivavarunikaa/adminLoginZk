package com.demo.Controller;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Sessions;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Label;

public class DashboardController extends SelectorComposer<Component> {

    @Wire private Label lblUserName;

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        String name = (String) Sessions.getCurrent().getAttribute("loggedUser");
        lblUserName.setValue(name);
    }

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

    // ── Card Buttons ──────────────────────────────────────
    @Listen("onClick = #btnCreateAccount")
    public void onCreateAccount() {
        Executions.getCurrent().sendRedirect("newAccount.zul");
    }

    @Listen("onClick = #btnVerifyAccount")
    public void onVerifyAccount() {
        Executions.getCurrent().sendRedirect("verifyAccount.zul");
    }

    @Listen("onClick = #btnViewAccounts")
    public void onViewAccounts() {
        Executions.getCurrent().sendRedirect("viewAccount.zul");
    }
}