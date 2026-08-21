package com.mecanico.application.views.invoice;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.List;
import java.util.Locale;

public class GridRow {
    private final TextField idField;
    private final TextField nameField;
    private final ComboBox<String> descField;
    private final TextField numberField;
    private final TextField priceField;
    private final TextField subTotField;

    private final boolean isHeader;

    public GridRow(boolean isHeader, List<String> distinctReferences) {
        this.isHeader = isHeader;

        idField = new TextField();
        nameField = new TextField();
        descField = new ComboBox<>();
        numberField = new TextField();
        priceField = new TextField();
        subTotField = new TextField();

        // Set widths
        idField.setVisible(false);
        nameField.setWidth("150px");
        descField.setWidth("500px");
        numberField.setWidth("150px");
        priceField.setWidth("150px");
        subTotField.setWidth("100%");

        // Remove margin and padding
        idField.getElement().getStyle().set("margin", "1px").set("padding", "1px");
        nameField.getElement().getStyle().set("margin", "1px").set("padding", "1px");
        descField.getElement().getStyle().set("margin", "1px").set("padding", "1px");
        numberField.getElement().getStyle().set("margin", "1px").set("padding", "1px");
        priceField.getElement().getStyle().set("margin", "1px").set("padding", "1px");
        subTotField.getElement().getStyle().set("margin", "1px").set("padding", "1px");

        if (isHeader) {
            setupAsHeader();
        } else {
            setupAsDataRow(distinctReferences);
        }
    }

    private void setupAsHeader() {
        idField.setValue("ID");
        idField.setEnabled(false);

        nameField.setValue("REFERENTIE");
        nameField.setEnabled(false);
        nameField.getElement().getStyle()
                .set("background-color", "#e0f7fa")
                .set("font-weight", "bold");

        // For header, we'll use a different approach - set placeholder and make it look like a value
        descField.setItems("OMSCHRIJVING");
        descField.setValue("OMSCHRIJVING");
        descField.setEnabled(false);
        descField.getElement().getStyle()
                .set("background-color", "#e0f7fa")
                .set("font-weight", "bold");

        // Use placeholder and custom styling to make it look like a value
//        descField.setPlaceholder("BESCHRIJVING");
//        descField.getElement().getStyle().set("color", "var(--lumo-body-text-color)");
//        descField.getElement().getStyle().set("--lumo-placeholder-color", "var(--lumo-body-text-color)");

        numberField.setValue("AANTAL");
        numberField.setEnabled(false);
        numberField.getElement().getStyle().set("background-color", "#e0f7fa");
        nameField.getElement().getStyle()
                .set("background-color", "#e0f7fa")
                .set("font-weight", "bold");

        priceField.setValue("PRIJS (€)");
        priceField.setEnabled(false);
        priceField.getElement().getStyle()
                .set("background-color", "#e0f7fa")
                .set("font-weight", "bold");

        subTotField.setValue("SUBTOTAAL (€)");
        subTotField.setEnabled(false);
        subTotField.getElement().getStyle()
                .set("background-color", "#e0f7fa")
                .set("font-weight", "bold");
    }

    private void setupAsDataRow(List<String> distinctReferences) {
        descField.setItems(distinctReferences);
        descField.setAllowCustomValue(true);

        descField.addCustomValueSetListener(event -> {
            descField.setValue(event.getDetail());
        });

        numberField.setPattern("\\d+(\\.\\d{1,2})?");
        priceField.setPattern("\\d+(\\.\\d{1,2})?");

        descField.addValueChangeListener(event -> {
            String value = event.getValue();
            descField.setValue(value != null ? value.toUpperCase() : "");
        });
    }

    public void setNumberChangeListener(Runnable listener) {
        numberField.addValueChangeListener(event -> listener.run());
    }

    public void setPriceChangeListener(Runnable listener) {
        priceField.addValueChangeListener(event -> listener.run());
    }

    public void updateSubtotal() {
        String qty = numberField.getValue();
        String price = priceField.getValue();

        Double q = (qty != null && !qty.isEmpty()) ? Double.parseDouble(qty) : null;
        Double p = (price != null && !price.isEmpty()) ? Double.parseDouble(price) : null;

        if (q != null && p != null) {
            subTotField.setValue(String.format(Locale.US, "%.2f", q * p));
        } else {
            subTotField.setValue("");
        }
    }


    // Getters for the fields
    public TextField getIdField() { return idField; }
    public TextField getNameField() { return nameField; }
    public ComboBox<String> getDescField() { return descField; }
    public TextField getNumberField() { return numberField; }
    public TextField getPriceField() { return priceField; }
    public TextField getSubTotField() { return subTotField; }
    public boolean isHeader() { return isHeader; }
}