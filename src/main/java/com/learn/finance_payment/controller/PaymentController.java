package com.learn.finance_payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.model.TransactionRequestDto;
import com.learn.finance_payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {
	
	private final PaymentService paymentService;
	
	@PostMapping("/process")
	public ResponseEntity<PaymentStatus> processPayment(@RequestHeader("idempotency-key") String idempotencyKey
			,@RequestBody TransactionRequestDto request) {
		return ResponseEntity.ok().body(paymentService.processPayment(request, idempotencyKey));
	}
}
