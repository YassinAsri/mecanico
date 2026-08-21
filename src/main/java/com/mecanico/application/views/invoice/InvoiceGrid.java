package com.mecanico.application.views.invoice;

import com.mecanico.application.entity.Reference;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.ArrayList;
import java.util.List;

public class InvoiceGrid extends VerticalLayout {

    private static final int NR_OF_FIELDS = 15;
    private final List<String> distinctReferences;
    private final List<GridRow> gridRows = new ArrayList<>();
    private final Runnable priceUpdateListener;

    public InvoiceGrid(List<String> distinctReferences, Runnable priceUpdateListener) {
        this.distinctReferences = distinctReferences;
        setSpacing(false);
        setHeight("400px");
        getElement().getStyle()
                .set("border", "1px solid #000")
                .set("border-radius", "5px")
                .set("padding", "10px")
                .set("overflow-y", "auto");
        this.priceUpdateListener = priceUpdateListener;
        buildGrid();
    }

    private void buildGrid() {
        for (int i = 0; i < NR_OF_FIELDS; i++) {
            boolean isHeader = (i == 0);
            GridRow row = new GridRow(isHeader, distinctReferences);

            if (!isHeader) {
                final int index = i;
                row.setNumberChangeListener(() -> {
                    row.updateSubtotal();
                    firePriceUpdateEvent();
                });
                row.setPriceChangeListener(() -> {
                    row.updateSubtotal();
                    firePriceUpdateEvent();
                });
            }

            HorizontalLayout rowLayout = new HorizontalLayout(
                    row.getIdField(), row.getNameField(), row.getDescField(),
                    row.getNumberField(), row.getPriceField(), row.getSubTotField());
            rowLayout.setWidthFull();
            rowLayout.setSpacing(false);
            rowLayout.setMargin(false);

            // Add 1px spacing between fields
            for (int j = 0; j < rowLayout.getComponentCount(); j++) {
                rowLayout.getComponentAt(j).getElement().getStyle().set("margin-right", "1px");
            }

            gridRows.add(row);
            add(rowLayout);
        }
    }

    private void firePriceUpdateEvent() {
        if (priceUpdateListener != null) {
            priceUpdateListener.run();
        }
    }

    /**
     * Extract references from grid
     */
    public List<Reference> collectReferences() {
        List<Reference> refs = new ArrayList<>();
        for (int i = 1; i < gridRows.size(); i++) {
            GridRow row = gridRows.get(i);
            String nameValue = row.getNameField().getValue();
            if (nameValue != null && !nameValue.trim().isEmpty()) {
                Reference ref = new Reference();

                String idValue = row.getIdField().getValue();
                if (idValue != null && !idValue.isEmpty()) {
                    ref.setId(Long.parseLong(idValue));
                }

                ref.setReference(nameValue);
                ref.setName(row.getDescField().getValue());

                String numberValue = row.getNumberField().getValue();
                if (numberValue != null && !numberValue.isEmpty()) {
                    ref.setNumber(Double.parseDouble(numberValue));
                }

                String priceValue = row.getPriceField().getValue();
                if (priceValue != null && !priceValue.isEmpty()) {
                    ref.setPrice(Double.parseDouble(priceValue));
                }

                String subtotalValue = row.getSubTotField().getValue();
                if (subtotalValue != null && !subtotalValue.isEmpty()) {
                    ref.setSubtotal(Double.parseDouble(subtotalValue));
                }

                refs.add(ref);
            }
        }
        return refs;
    }

    /**
     * Populate grid from existing references
     */
    public void populateReferences(List<Reference> references) {
        int i = 1;
        for (Reference ref : references) {
            if (i >= gridRows.size()) break;

            GridRow row = gridRows.get(i);
            row.getIdField().setValue(ref.getId() != null ? ref.getId().toString() : "");
            row.getNameField().setValue(ref.getReference());
            row.getDescField().setValue(ref.getName());
            row.getNumberField().setValue(String.valueOf(ref.getNumber()));
            row.getPriceField().setValue(String.valueOf(ref.getPrice()));
            row.getSubTotField().setValue(String.valueOf(ref.getSubtotal()));

            i++;
        }
    }

    public List<GridRow> getGridRows() {
        return gridRows;
    }

    public double calculateTotalExBtw() {
        double total = 0;
        for (int i = 1; i < gridRows.size(); i++) {
            GridRow row = gridRows.get(i);
            String subtotalValue = row.getSubTotField().getValue();
            if (subtotalValue != null && !subtotalValue.isEmpty()) {
                total += Double.parseDouble(subtotalValue);
            }
        }
        return total;
    }
}