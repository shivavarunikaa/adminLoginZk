package com.demo.Controller;

import com.demo.Model.Account;
import com.demo.Service.AccountService;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Button;
import org.zkoss.zul.Div;
import org.zkoss.zul.Label;
import org.zkoss.zul.Listbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Row;
import org.zkoss.zul.Rows;
import org.zkoss.zul.Textbox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ViewAccountController extends SelectorComposer<Component> {

    @Wire private Rows    accountRows;
    @Wire private Div     noDataMsg;
    @Wire private Textbox txtSearch;
    @Wire private Listbox filterStatus;
    @Wire private Listbox sortBy;

    private AccountService accountService = new AccountService();
    private List<Account>  allAccounts    = new ArrayList<>();

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        allAccounts = accountService.getAllAccounts();
        renderTable(allAccounts);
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

    // ── Search / Filter / Sort ────────────────────────────
    @Listen("onChanging = #txtSearch")
    public void onSearch(InputEvent e) { applyFiltersAndSort(); }

    @Listen("onSelect = #filterStatus")
    public void onFilterChange() { applyFiltersAndSort(); }

    @Listen("onSelect = #sortBy")
    public void onSortChange() { applyFiltersAndSort(); }

    private void applyFiltersAndSort() {
        String keyword      = txtSearch.getValue().trim().toLowerCase();
        String statusFilter = getSelectedValue(filterStatus);
        String sortValue    = getSelectedValue(sortBy);

        List<Account> result = allAccounts.stream()
            .filter(acc -> "ALL".equals(statusFilter) || acc.getStatus().equals(statusFilter))
            .filter(acc ->
                keyword.isEmpty()
                || acc.getAccountHolderName().toLowerCase().contains(keyword)
                || acc.getPhoneNumber().toLowerCase().contains(keyword)
                || acc.getEmail().toLowerCase().contains(keyword)
                || acc.getAddress().toLowerCase().contains(keyword)
            )
            .sorted(getComparator(sortValue))
            .collect(Collectors.toList());

        renderTable(result);
    }

    private Comparator<Account> getComparator(String sortValue) {
        if (sortValue == null) return Comparator.comparing(Account::getAccountHolderName);
        switch (sortValue) {
            case "name_desc": return Comparator.comparing(Account::getAccountHolderName).reversed();
            case "status":    return Comparator.comparing(Account::getStatus);
            case "dob":       return Comparator.comparing(Account::getDob);
            default:          return Comparator.comparing(Account::getAccountHolderName);
        }
    }

    private void renderTable(List<Account> list) {
        accountRows.getChildren().clear();

        if (list == null || list.isEmpty()) {
            noDataMsg.setVisible(true);
            return;
        }
        noDataMsg.setVisible(false);

        for (Account acc : list) {
            Row row = new Row();
            row.appendChild(cell(acc.getAccountHolderName()));
            row.appendChild(cell(acc.getDob()));
            row.appendChild(cell(acc.getPhoneNumber()));
            row.appendChild(cell(acc.getEmail()));
            row.appendChild(cell(acc.getAddress()));

            Label statusLbl = new Label(acc.getStatusLabel());
            statusLbl.setSclass(getStatusSclass(acc.getStatus()));
            row.appendChild(statusLbl);

            row.appendChild(buildActionButton(acc));
            accountRows.appendChild(row);
        }
    }

    private Button buildActionButton(Account acc) {
        if ("ACTIVE".equals(acc.getStatus())) {
            Button btn = new Button("Deactivate");
            btn.setIconSclass("z-icon-times-circle");
            btn.setSclass("btn-decline-sm");
            btn.addEventListener("onClick", e -> onDeactivate(acc, e));
            return btn;
        } else if ("INACTIVE".equals(acc.getStatus())) {
            Button btn = new Button("Activate");
            btn.setIconSclass("z-icon-check-circle");
            btn.setSclass("btn-approve-sm");
            btn.addEventListener("onClick", e -> onActivate(acc, e));
            return btn;
        } else {
            Button btn = new Button("Pending");
            btn.setDisabled(true);
            btn.setStyle("background:#fff7ed;color:#ea580c;border:1px solid #ea580c;" +
                         "border-radius:5px;padding:4px 10px;font-size:12px;");
            return btn;
        }
    }

    private void onActivate(Account acc, Event e) {
        Messagebox.show("Activate " + acc.getAccountHolderName() + "'s account?",
            "Confirm", Messagebox.YES | Messagebox.NO, Messagebox.QUESTION,
            evt -> {
                if (Messagebox.ON_YES.equals(evt.getName())) {
                    accountService.approveAccount(acc.getAccountNumber());
                    allAccounts = accountService.getAllAccounts();
                    applyFiltersAndSort();
                }
            });
    }

    private void onDeactivate(Account acc, Event e) {
        Messagebox.show("Deactivate " + acc.getAccountHolderName() + "'s account?",
            "Confirm", Messagebox.YES | Messagebox.NO, Messagebox.QUESTION,
            evt -> {
                if (Messagebox.ON_YES.equals(evt.getName())) {
                    accountService.declineAccount(acc.getAccountNumber());
                    allAccounts = accountService.getAllAccounts();
                    applyFiltersAndSort();
                }
            });
    }

    private Label cell(String value) {
        return new Label(value != null ? value : "-");
    }

    private String getStatusSclass(String status) {
        switch (status) {
            case "ACTIVE":   return "badge-active";
            case "INACTIVE": return "badge-inactive";
            default:         return "badge-pending";
        }
    }

    private String getSelectedValue(Listbox lb) {
        Listitem selected = lb.getSelectedItem();
        return (selected != null) ? selected.getValue().toString() : "ALL";
    }
}