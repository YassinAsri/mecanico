package com.mecanico.application.services;

import com.mecanico.application.entity.Invoice;
import com.mecanico.application.entity.Reference;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class TemplateService {

    private String readFileFromTemplate(String template) {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(template);
        if (inputStream == null) {
            throw new RuntimeException("Template file not found: " + template);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            StringBuilder content = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            return content.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error reading template file: " + template, e);
        }
    }

    public String generateInvoiceHtml(Invoice invoice) {
        String main = readFileFromTemplate("template/invoice_main.html");
        String invoiceRef = readFileFromTemplate("template/invoice_ref.html");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String formattedDate = invoice.getDate().format(formatter);

        main = main.replace("$DATE", formattedDate);
        main = main.replace("$INV_NR", String.valueOf(invoice.getId()));
        main = main.replace("$CLIENT_NAME", invoice.getClient().getName());
        main = main.replace("$CLIENT_ADDRESS", invoice.getClient().getAddress());
        main = main.replace("$CLIENT_NR", invoice.getClient().getPhoneNr());
        main = main.replace("$CLIENT_PC", invoice.getClient().getZip() + " " + invoice.getClient().getCity());
        main = main.replace("$CLIENT_EMAIL", invoice.getClient().getEmail());
        main = main.replace("$TYPE", invoice.getType());
        main = main.replace("$PLATE_NR", invoice.getPlateNr());
        main = main.replace("$KM", invoice.getKm());

        String refContent = "";
        for (Reference referenceEntity : invoice.getReferences()) {
            String ref = new String(invoiceRef);
            ref = ref.replace("$REF", referenceEntity.getReference());
            ref = ref.replace("$DES", referenceEntity.getName());
            ref = ref.replace("$NUMBER", String.valueOf(referenceEntity.getNumber()));
            ref = ref.replace("$PRICE", String.format(Locale.US, "%.2f", referenceEntity.getPrice()));
            ref = ref.replace("$SUB", String.format(Locale.US, "%.2f", referenceEntity.getSubtotal()));
            refContent += ref;
        }

        main = main.replace("$INV_REF", refContent);
        main = main.replace("$LOON", String.format(Locale.US, "%.2f", invoice.getWorkAmount()));
        main = main.replace("$SUBTOTAL", String.format(Locale.US, "%.2f", invoice.getPriceExBtw()));
        main = main.replace("$BTW_PERC", String.format(Locale.US, "%.2f", invoice.getBtwPercentage()));
        main = main.replace("$BTW_AMOUNT", String.format(Locale.US, "%.2f", invoice.getBtwPrice()));
        main = main.replace("$TOTAL", String.format(Locale.US, "%.2f", invoice.getPriceIncBtw()));

        return main;
    }
}