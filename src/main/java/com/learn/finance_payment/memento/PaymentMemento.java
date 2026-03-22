package com.learn.finance_payment.memento;

import com.learn.finance_payment.context.PaymentState;
import com.learn.finance_payment.enums.PaymentStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * Snapshot should store things like:
 * - payment state
 * - userId
 * - amount
 * - selected method
 * - maybe handler progress
 */
@RequiredArgsConstructor
@Getter
@Setter
public class PaymentMemento {
	private final PaymentState state;
	private final PaymentStatus status;
}
