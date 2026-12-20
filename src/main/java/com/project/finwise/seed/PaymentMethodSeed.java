package com.project.finwise.seed;

import com.project.finwise.model.PaymentMethodModel;
import com.project.finwise.repository.PaymentMethodRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Configuration
public class PaymentMethodSeed {

    @Bean
    @Transactional
    ApplicationRunner seedPaymentMethods(PaymentMethodRepository paymentMethodRepository) {
        return args -> {
            List<String> defaultMethods = List.of(
                    "Dinheiro",
                    "Cartão de Crédito",
                    "Cartão de Débito",
                    "Pix",
                    "Transferência Bancária"
            );

            for (String methodName : defaultMethods) {
                if (!paymentMethodRepository.existsByPaymentIgnoreCase(methodName)) {
                    PaymentMethodModel method = new PaymentMethodModel();
                    method.setPayment(methodName);
                    paymentMethodRepository.save(method);
                }
            }
        };
    }
}
