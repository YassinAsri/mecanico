package com.mecanico.application.validator;

import com.mecanico.application.entity.Client;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Component
public class InvoiceValidator {

    public Optional<String> validate(Client client, LocalDateTime date, String workAmount) {
        List<String> errors = new ArrayList<>();

        if (client == null) {
            errors.add("Voer een geldige klant in");
        }
        if (date == null) {
            errors.add("Voer een geldige datum in");
        }
        if (workAmount == null || workAmount.trim().isEmpty()) {
            errors.add("Voer een geldige prijs in");
        }

        return errors.isEmpty() ? Optional.empty() : Optional.of(String.join("\n", errors));
    }
}