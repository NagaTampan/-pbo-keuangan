package com.keuangan.controller;

import com.keuangan.exporter.Exporter;
import com.keuangan.facade.FinanceFacade;
import com.keuangan.model.BudgetAlertEvent;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Controller web: hanya berbicara dengan FinanceFacade. */
@Controller
public class TransaksiController {

    private final FinanceFacade facade;

    public TransaksiController(FinanceFacade facade) {
        this.facade = facade;
    }

    @ModelAttribute("form")
    public TransaksiForm formAttribute() {
        return newForm();
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String strategy, Model model) {
        if (strategy != null && !strategy.isBlank()) {
            facade.setReportStrategy(strategy);
        }
        populateModel(model, newForm());
        return "index";
    }

    @GetMapping("/laporan")
    public String laporan(@RequestParam(defaultValue = "category") String strategy, Model model) {
        facade.setReportStrategy(strategy);
        populateModel(model, newForm());
        return "index";
    }

    @GetMapping("/export/{format}")
    public ResponseEntity<byte[]> export(@PathVariable String format) {
        try {
            Exporter exporter = facade.getExporter(format);
            byte[] body = facade.export(format).getBytes(StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + exporter.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(exporter.getContentType()))
                    .body(body);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/transaksi")
    public String add(@Valid @ModelAttribute("form") TransaksiForm form,
                      BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            populateModel(model, form);
            model.addAttribute("error", messagesFrom(bindingResult));
            return "index";
        }
        try {
            facade.addTransaction(form.getType(), form.getAmount(), form.getCategory(),
                    form.getNote(), form.getDate());
            List<BudgetAlertEvent> alerts = facade.getAlerts();
            facade.clearAlerts();
            populateModel(model, newForm());
            model.addAttribute("success", "Transaksi berhasil ditambahkan.");
            if (!alerts.isEmpty()) {
                model.addAttribute("budgetAlerts", alerts);
            }
        } catch (IllegalArgumentException e) {
            populateModel(model, form);
            model.addAttribute("error", e.getMessage());
        }
        return "index";
    }

    @PostMapping("/transaksi/{id}/hapus")
    public String delete(@PathVariable String id, Model model) {
        if (facade.deleteTransaction(id)) {
            List<BudgetAlertEvent> alerts = facade.getAlerts();
            facade.clearAlerts();
            populateModel(model, newForm());
            model.addAttribute("success", "Transaksi berhasil dihapus.");
            if (!alerts.isEmpty()) {
                model.addAttribute("budgetAlerts", alerts);
            }
        } else {
            populateModel(model, newForm());
            model.addAttribute("error", "Transaksi tidak ditemukan.");
        }
        return "index";
    }

    @PostMapping("/budget")
    public String saveBudget(@RequestParam String category,
                             @RequestParam BigDecimal limit,
                             Model model) {
        try {
            facade.setBudget(category, limit);
            List<BudgetAlertEvent> alerts = facade.getAlerts();
            facade.clearAlerts();
            populateModel(model, newForm());
            model.addAttribute("success", "Budget kategori " + category + " berhasil disimpan.");
            if (!alerts.isEmpty()) {
                model.addAttribute("budgetAlerts", alerts);
            }
        } catch (IllegalArgumentException e) {
            populateModel(model, newForm());
            model.addAttribute("error", e.getMessage());
        }
        return "index";
    }

    @PostMapping("/budget/{category}/hapus")
    public String deleteBudget(@PathVariable String category, Model model) {
        if (facade.deleteBudget(category)) {
            populateModel(model, newForm());
            model.addAttribute("success", "Budget kategori " + category + " berhasil dihapus.");
        } else {
            populateModel(model, newForm());
            model.addAttribute("error", "Budget kategori tidak ditemukan.");
        }
        return "index";
    }

    private String messagesFrom(BindingResult bindingResult) {
        return bindingResult.getAllErrors().stream()
                .map(error -> error.getDefaultMessage())
                .filter(message -> message != null)
                .distinct()
                .collect(Collectors.joining(" "));
    }

    private TransaksiForm newForm() {
        TransaksiForm form = new TransaksiForm();
        form.setDate(LocalDate.now());
        return form;
    }

    private void populateModel(Model model, TransaksiForm form) {
        model.addAttribute("form", form);
        model.addAttribute("transactions", facade.listTransactions());
        model.addAttribute("summary", facade.getSummary());
        model.addAttribute("report", facade.getReport());
        model.addAttribute("strategies", facade.getReportStrategies());
        model.addAttribute("activeStrategy", facade.getActiveStrategyName());
        model.addAttribute("activeStrategyName", facade.getActiveStrategyDisplayName());
        model.addAttribute("budgets", facade.getBudgets());
        model.addAttribute("budgetStatuses", facade.getBudgetStatuses());
        model.addAttribute("budgetAlerts", facade.getAlerts());
        model.addAttribute("exportFormats", facade.getExportFormats());
    }
}
