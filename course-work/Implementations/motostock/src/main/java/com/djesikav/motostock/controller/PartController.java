package com.djesikav.motostock.controller;

import com.djesikav.motostock.dto.form.PartForm;
import com.djesikav.motostock.entity.Part;
import com.djesikav.motostock.service.CategoryService;
import com.djesikav.motostock.service.PartService;
import com.djesikav.motostock.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.persistence.EntityNotFoundException;

@Controller
@RequestMapping("/parts")
public class PartController {

    private final PartService partService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;

    public PartController(PartService partService,  CategoryService categoryService, SupplierService supplierService) {
        this.partService = partService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
    }

    @GetMapping
    public String list(Model model) {
        Page<Part> parts = partService.findAll(
                PageRequest.of(0, 10, Sort.by("name").ascending())
        );

        model.addAttribute("parts", parts.getContent());
        model.addAttribute("partPage", parts);

        return "parts/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        PartForm form = new PartForm();
        form.setQuantity(0);

        model.addAttribute("partForm", form);
        loadDropdowns(model);

        return "parts/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String create(
            @Valid @ModelAttribute("partForm") PartForm form,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            loadDropdowns(model);
            return "parts/form";
        }

        if (partService.isSkuTaken(form.getSku(), null)) {
            bindingResult.rejectValue(
                    "sku",
                    "part.sku.duplicate",
                    "A part with this SKU already exists."
            );

            loadDropdowns(model);
            return "parts/form";
        }

        try {
            partService.create(form);
        } catch (DataIntegrityViolationException ex) {
            bindingResult.reject(
                    "part.create.failed",
                    "Could not create the part. Check the SKU, category and supplier."
            );

            loadDropdowns(model);
            return "parts/form";
        } catch (EntityNotFoundException ex) {
            bindingResult.reject(
                    "part.reference.missing",
                    "The selected category or supplier no longer exists."
            );

            loadDropdowns(model);
            return "parts/form";
        }

        return "redirect:/parts";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {

        Part part = partService.findById(id);

        PartForm form = new PartForm();

        form.setSku(part.getSku());
        form.setName(part.getName());
        form.setBrand(part.getBrand());
        form.setCategoryId(part.getCategory().getId());
        form.setSupplierId(part.getSupplier().getId());
        form.setQuantity(part.getQuantity());
        form.setPurchasePrice(part.getPurchasePrice());
        form.setSellingPrice(part.getSellingPrice());

        model.addAttribute("partForm", form);
        model.addAttribute("partId", id);

        loadDropdowns(model);

        return "parts/form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("partForm") PartForm form,
            BindingResult bindingResult,
            Model model) {

        model.addAttribute("partId", id);

        if (bindingResult.hasErrors()) {
            loadDropdowns(model);
            return "parts/form";
        }

        if (partService.isSkuTaken(form.getSku(), id)) {
            bindingResult.rejectValue(
                    "sku",
                    "part.sku.duplicate",
                    "A part with this SKU already exists."
            );

            loadDropdowns(model);
            return "parts/form";
        }

        try {
            partService.update(id, form);
        } catch (DataIntegrityViolationException ex) {
            bindingResult.reject(
                    "part.update.failed",
                    "Could not update the part. Check the SKU, category and supplier."
            );

            loadDropdowns(model);
            return "parts/form";
        } catch (EntityNotFoundException ex) {
            bindingResult.reject(
                    "part.reference.missing",
                    "The part, category or supplier no longer exists."
            );

            loadDropdowns(model);
            return "parts/form";
        }

        return "redirect:/parts";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        partService.delete(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Part deleted successfully."
        );

        return "redirect:/parts";
    }

    private void loadDropdowns(Model model) {

        model.addAttribute("categories",
                categoryService.findAll(
                        Pageable.unpaged(Sort.by("name"))
                ).getContent());

        model.addAttribute("suppliers",
                supplierService.findAll(
                        Pageable.unpaged(Sort.by("name"))
                ).getContent());
    }


    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public String search(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String sku,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        String sortField = switch (sort) {
            case "name", "sku", "brand", "quantity",
                 "purchasePrice", "sellingPrice", "createdAt" -> sort;
            default -> "name";
        };

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 50),
                Sort.by(sortDirection, sortField)
        );

        Page<Part> parts = partService.search(name, sku, pageable);

        model.addAttribute("parts", parts.getContent());
        model.addAttribute("partPage", parts);

        model.addAttribute("name", name);
        model.addAttribute("sku", sku);
        model.addAttribute("sort", sortField);
        model.addAttribute("direction", sortDirection.name().toLowerCase());
        model.addAttribute("size", pageable.getPageSize());

        return "parts/list";
    }

}
