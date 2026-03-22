package com.learn.finance_payment.command;

import com.learn.finance_payment.enums.PaymentStatus;

public interface PaymentCommand {
	PaymentStatus execute();
}
