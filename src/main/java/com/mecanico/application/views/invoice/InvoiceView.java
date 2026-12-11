package com.mecanico.application.views.invoice;

import com.mecanico.application.entity.Client;
import com.mecanico.application.entity.Invoice;
import com.mecanico.application.entity.Reference;
import com.mecanico.application.services.*;
import com.mecanico.application.validator.InvoiceValidator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import org.springframework.context.annotation.Scope;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@PageTitle("Factuur")
@Route("invoice1/:invoiceId?/:action?(edit)")
@Menu(order = 5, icon = LineAwesomeIconUrl.SELLCAST)
@Scope("prototype")
@VaadinSessionScope
public class InvoiceView extends VerticalLayout implements BeforeEnterObserver {

    private final ClientService clientService;
    private final InvoiceService invoiceService;
    private final ReferenceService referenceService;
    private final TemplateService templateService;
    private final InvoiceValidator invoiceValidator;
    private final DialogService dialogService;

    // Form fields
    private final DateTimePicker dateField = new DateTimePicker("Factuur datum");
    private final TextField invoiceNr = new TextField("Factuur nr");
    private final ComboBox<String> paymentMethod = new ComboBox<>("Betaalwijze");
    private final ComboBox<Client> clientComboBox = new ComboBox<>("Klant");
    private final TextField plateNr = new TextField("Kenteken");
    private final TextField email = new TextField("Email");
    private final TextField type = new TextField("Type/Model");
    private final TextField telNr = new TextField("Telefoon nr");
    private final TextField km = new TextField("KM stand");
    private final InvoiceGrid invoiceGrid;
    private final TextField workDesc = new TextField("Aarbeidsomschrijving ex BTW");
    private final TextField workAmount = new TextField("Prijs");
    private final TextField priceExBtw = new TextField("Totaal prijs ex BTW (€)");
    private final TextField btw = new TextField("BTW %");
    private final TextField btwAmount = new TextField("BTW (€)");
    private final TextField priceIncBtw = new TextField("Totaal Prijs inc BTW (€)");
    private final Button saveButton = new Button("Opslaan");
    private final Button invButton = new Button("Factuur");
    private final Button cancelButton = new Button("Annuleren");

    private Invoice invoiceEntity;

    public InvoiceView(ClientService clientService, InvoiceService invoiceService,
                       ReferenceService referenceService, TemplateService templateService,
                       InvoiceValidator invoiceValidator, DialogService dialogService) {
        this.clientService = clientService;
        this.invoiceService = invoiceService;
        this.referenceService = referenceService;
        this.templateService = templateService;
        this.invoiceValidator = invoiceValidator;
        this.dialogService = dialogService;

        paymentMethod.setItems("Contant", "Overmaken", "Pin");
        paymentMethod.setClearButtonVisible(true); // allows null value
        paymentMethod.setPlaceholder("Selecteer...");
        setSizeFull();
        invoiceGrid = new InvoiceGrid(referenceService.getReferences(), this::setPrices);

        setupLayout();
        setupEventListeners();
    }

    private void setupLayout() {
        FormLayout invoiceForm = createGeneralInvoicePane();
        FormLayout workForm = createInvoiceWorkPane();
        HorizontalLayout buttonLayout = createButtonLayout();
        add(invoiceForm, invoiceGrid, workForm, buttonLayout);
    }

    private void setupEventListeners() {
        clientComboBox.addValueChangeListener(event -> {
            Client selectedClient = event.getValue();

            if (selectedClient != null) {
                email.setValue(selectedClient.getEmail());
                telNr.setValue(selectedClient.getPhoneNr());

                invoiceService.findLatestInvoiceForClient(selectedClient)
                        .ifPresent(invoice -> {
                            if (invoice.getPlateNr() != null) {
                                plateNr.setValue(invoice.getPlateNr());
                            }

                            if (invoice.getType() != null) {
                                type.setValue(invoice.getType());
                            }
                        });

            } else {
                email.clear();
                telNr.clear();
                plateNr.clear();
                type.clear();
            }
        });

        plateNr.addKeyPressListener(com.vaadin.flow.component.Key.ENTER, event -> findLatestInvoiceByPlateNr());

        workAmount.addValueChangeListener(event -> setPrices());
        saveButton.addClickListener(e -> saveInvoice());
        invButton.addClickListener(e -> show());
        cancelButton.addClickListener(e -> cancel());
    }

    private void findLatestInvoiceByPlateNr() {
        invoiceService.findLatestInvoiceForPlateNr(plateNr.getValue())
                .ifPresentOrElse(invoice -> {
                    if (invoice.getClient() != null) {
                        clientComboBox.setValue(invoice.getClient());
                        email.setValue(invoice.getClient().getEmail() != null ? invoice.getClient().getEmail() : "");
                        telNr.setValue(invoice.getClient().getPhoneNr() != null ? invoice.getClient().getPhoneNr() : "");
                    }

                    plateNr.setValue(invoice.getPlateNr() != null ? invoice.getPlateNr() : plateNr.getValue());
                    type.setValue(invoice.getType() != null ? invoice.getType() : "");
                }, () -> Notification.show("Geen factuur gevonden voor dit kenteken", 3000,
                        Notification.Position.BOTTOM_START));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        try {
            Optional<String> invoiceId = event.getRouteParameters().get("invoiceId");
            if (invoiceId.isPresent()) {
                loadInvoice(invoiceId.get());
            }
        } catch (Exception e) {
            showError("Fout " + e.getMessage());
        }
    }

    private void loadInvoice(String invoiceId) {
        invoiceNr.setValue(invoiceId);
        invoiceEntity = invoiceService.findById(Long.parseLong(invoiceId));

        dateField.setLocale(new java.util.Locale("nl", "NL"));
        dateField.setValue(invoiceEntity.getDate());
        telNr.setValue(invoiceEntity.getClient().getPhoneNr());
        email.setValue(invoiceEntity.getClient().getEmail());
        km.setValue(invoiceEntity.getKm());
        plateNr.setValue(invoiceEntity.getPlateNr());
        type.setValue(invoiceEntity.getType());
        clientComboBox.setValue(invoiceEntity.getClient());

        invoiceGrid.populateReferences(invoiceEntity.getReferences());

        priceExBtw.setValue(String.format(Locale.US, "%.2f", invoiceEntity.getPriceExBtw()));
        btwAmount.setValue(String.format(Locale.US, "%.2f", invoiceEntity.getPriceExBtw() * 21 / 100));
        priceIncBtw.setValue(String.format(Locale.US, "%.2f", invoiceEntity.getPriceIncBtw()));
        workAmount.setValue(String.format(Locale.US, "%.2f", invoiceEntity.getWorkAmount()));
        btw.setValue(String.format(Locale.US, "%.2f", invoiceEntity.getBtwPercentage()));
        paymentMethod.setValue(invoiceEntity.getPaymentType());
        setPrices();
    }

    private FormLayout createGeneralInvoicePane() {
        FormLayout invoiceForm = new FormLayout();

        clientComboBox.setWidth("500px");
        clientComboBox.setItems(clientService.findAll());
        clientComboBox.setItemLabelGenerator(Client::getName);

        dateField.setLocale(new java.util.Locale("nl", "NL"));
        dateField.setValue(LocalDateTime.now());

        HorizontalLayout clientLayout = new HorizontalLayout();
        telNr.setWidth("100%");
        km.setWidth("100%");
        clientLayout.add(clientComboBox, email, telNr);

        HorizontalLayout carInfoLayout = new HorizontalLayout();
        carInfoLayout.add(plateNr, type, km);

        invoiceNr.setEnabled(false);
//        invoiceForm.add(dateField, invoiceNr, clientLayout, carInfoLayout);
        HorizontalLayout invoiceInfoLayout = new HorizontalLayout();
        invoiceInfoLayout.add(invoiceNr, paymentMethod);

        invoiceForm.add(dateField, invoiceInfoLayout, clientLayout, carInfoLayout);

        return invoiceForm;
    }

    private FormLayout createInvoiceWorkPane() {
        workAmount.setValueChangeMode(ValueChangeMode.EAGER);
        workDesc.setValue("Aarbeidsloon");

        btw.setValue("21.00");
        priceIncBtw.setWidthFull();

        HorizontalLayout btwLayout = new HorizontalLayout(priceExBtw, btw, btwAmount);
        FormLayout workForm = new FormLayout();
        workForm.add(workDesc, workAmount, btwLayout, priceIncBtw);

        return workForm;
    }

    private HorizontalLayout createButtonLayout() {
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, invButton, cancelButton);
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        invButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancelButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        return buttonLayout;
    }

    private void setPrices() {
        double exBtw = invoiceGrid.calculateTotalExBtw();

        if (workAmount.getValue() != null && !workAmount.getValue().trim().isEmpty()) {
            exBtw += Double.parseDouble(workAmount.getValue());
        }

        priceExBtw.setValue(String.format(Locale.US, "%.2f", exBtw));
        btwAmount.setValue(String.format(Locale.US, "%.2f", exBtw * 21 / 100));

        double incBtw = exBtw + exBtw * 21 / 100;
        priceIncBtw.setValue(String.format(Locale.US, "%.2f", incBtw));
    }

    private void saveInvoice() {
        try {
            Optional<String> validationError = invoiceValidator.validate(clientComboBox.getValue(), dateField.getValue(), workAmount.getValue());
            if (validationError.isPresent()) {
                Notification.show("Vul alle verplichte velden in:\n" + validationError.get(),
                        3000, Notification.Position.BOTTOM_START);
                return;
            }

            if (invoiceEntity == null) {
                invoiceEntity = new Invoice();
            }

            updateInvoiceFromForm();
            updateInvoiceReferences();

            invoiceEntity = invoiceService.save(invoiceEntity);
            invoiceNr.setValue(String.valueOf(invoiceEntity.getId()));

            Notification.show("Factuur succesvol opgeslagen!", 3000, Notification.Position.BOTTOM_START);

        } catch (Exception e) {
            showError("Fout bij opslaan factuur: " + e.getMessage());
        }
    }

    private void updateInvoiceFromForm() {
        invoiceEntity.setClient(clientComboBox.getValue());
        invoiceEntity.setDate(dateField.getValue());
        invoiceEntity.setPlateNr(plateNr.getValue());
        invoiceEntity.setType(type.getValue());
        invoiceEntity.setKm(km.getValue());
        invoiceEntity.setDescription(workDesc.getValue());
        invoiceEntity.setPriceExBtw(Double.parseDouble(priceExBtw.getValue()));
        invoiceEntity.setPriceIncBtw(Double.parseDouble(priceIncBtw.getValue()));
        invoiceEntity.setWorkAmount(Double.parseDouble(workAmount.getValue()));
        invoiceEntity.setBtwPercentage(Double.parseDouble(btw.getValue()));
        invoiceEntity.setBtwPrice(Double.parseDouble(btwAmount.getValue()));
        invoiceEntity.setPaymentType(paymentMethod.getValue());
    }

    private void updateInvoiceReferences() {
        List<Reference> updatedReferences = invoiceGrid.collectReferences();
        Set<Long> deletedRefIds = findDeletedReferences(updatedReferences);

        removeDeletedReferences(deletedRefIds);
        updateRemainingReferences(updatedReferences);

        invoiceEntity.setReferences(updatedReferences);
    }

    private Set<Long> findDeletedReferences(List<Reference> updatedReferences) {
        Set<Long> deletedRefIds = new HashSet<>();

        if (invoiceEntity.getReferences() != null) {
            for (Reference existingRef : invoiceEntity.getReferences()) {
                boolean found = updatedReferences.stream()
                        .anyMatch(newRef -> newRef.getId() != null && newRef.getId().equals(existingRef.getId()));
                if (!found) {
                    deletedRefIds.add(existingRef.getId());
                }
            }
        }

        return deletedRefIds;
    }

    private void removeDeletedReferences(Set<Long> deletedRefIds) {
        if (invoiceEntity.getReferences() != null) {
            invoiceEntity.getReferences().removeIf(ref -> deletedRefIds.contains(ref.getId()));
        }
    }

    private void updateRemainingReferences(List<Reference> updatedReferences) {
        for (Reference ref : updatedReferences) {
            ref.setInvoice(invoiceEntity);
        }
    }

    private void cancel() {
        getUI().ifPresent(ui -> ui.navigate("invoices"));
    }

    private void show() {
        String content = templateService.generateInvoiceHtml(invoiceEntity);
        dialogService.showInvoiceDialog(content, invoiceEntity.getClient().getEmail());
    }

    private void showError(String message) {
        Notification errorNotification = new Notification(message);
        errorNotification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        errorNotification.setDuration(6000);
        errorNotification.setPosition(Notification.Position.MIDDLE);
        errorNotification.open();
    }

}