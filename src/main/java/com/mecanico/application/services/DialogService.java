package com.mecanico.application.services;

import com.mecanico.application.entity.Invoice;
import com.vaadin.flow.component.HtmlComponent;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.stereotype.Service;

@Service
public class DialogService {

    private final EmailService emailService;

    public DialogService(EmailService emailService) {
        this.emailService = emailService;
    }

    public void showInvoiceDialog(String htmlContent, String email) {
        createDialog(htmlContent, email);
    }

    private void createDialog(String content, String email) {
        Dialog dialog = new Dialog();
        HtmlComponent htmlComponent = new HtmlComponent(Tag.DIV);
        htmlComponent.getElement().setProperty("innerHTML", content);

        Button closeButton = new Button(VaadinIcon.CLOSE.create(), e -> dialog.close());
        Button printButton = new Button(VaadinIcon.PRINT.create(), e -> printContent(htmlComponent));
        Button emailButton = new Button(VaadinIcon.PAPERPLANE.create(), e -> emailInvoice(content, email));

        // Add theme variants for consistent styling
        closeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        printButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        emailButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout headerLayout = new HorizontalLayout();
        headerLayout.setWidthFull();
        headerLayout.add(printButton, emailButton, closeButton);
        headerLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        headerLayout.getStyle()
                .set("background-color", "white")
                .set("padding", "5px 0px")
                .set("border-radius", "10px 0px 0 0")
                .set("position", "sticky")
                .set("top", "0px")
                .set("z-index", "100")
                .set("box-shadow", "none")
                .set("margin", "0");

        VerticalLayout dialogLayout = new VerticalLayout();
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(true);

        VerticalLayout contentLayout = new VerticalLayout();
        contentLayout.add(htmlComponent);
        contentLayout.setHeightFull();
        contentLayout.getStyle().set("overflow-y", "auto").set("max-height", "calc(100vh - 160px)");

        dialogLayout.add(headerLayout, contentLayout);
        dialog.setWidth("auto");
        dialog.setHeight("auto");
        dialog.getElement().getStyle().set("border-radius", "15px");
        dialog.getElement().getStyle().set("box-shadow", "0px 15px 30px rgba(0, 0, 0, 0.1)");
        dialog.add(dialogLayout);
        dialog.open();
    }

    private void printContent(HtmlComponent htmlComponent) {
        UI.getCurrent().getPage().executeJs("var content = $0.outerHTML;"
                + "var printWindow = window.open('', '', 'width=600,height=600');"
                + "printWindow.document.write('<html><head><style>' + document.querySelector('style').outerHTML + '</style></head><body>' + content + '</body></html>');"
                + "printWindow.document.close(); "
                + "printWindow.print();", htmlComponent.getElement());
    }

    private void emailInvoice(String content, String email) {
        try {
            emailService.sendEmail(email, "INVOICE", content);
            Notification.show("Email is verzonden.", 3000, Notification.Position.MIDDLE);
        } catch (Exception e) {
            Notification.show("Fout. Email is niet verzonden " + e.getMessage(), 3000, Notification.Position.MIDDLE);
        }
    }
}