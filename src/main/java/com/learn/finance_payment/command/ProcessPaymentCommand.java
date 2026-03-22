package com.learn.finance_payment.command;

import java.math.BigDecimal;
import java.util.UUID;

import com.learn.finance_payment.context.PaymentContext;
import com.learn.finance_payment.enums.PaymentMethod;
import com.learn.finance_payment.enums.PaymentStatus;
import com.learn.finance_payment.handler.PaymentHandler;
import com.learn.finance_payment.memento.PaymentHistory;
import com.learn.finance_payment.state.CreatedState;
import com.learn.finance_payment.strategy.PaymentStrategy;
import com.learn.finance_payment.visitor.AuditVisitor;
import com.learn.finance_payment.visitor.FeeCalculationVisitor;
import com.learn.finance_payment.visitor.PaymentVisitor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ProcessPaymentCommand implements PaymentCommand {
	
    private final UUID userId;
    private final BigDecimal amount;
    private final PaymentHandler handler;
    private final PaymentMethod requestMethod;
    private final UUID merchantCode;
    private final String idempotencyKey;
    
	@Override
	public PaymentStatus execute() {
//		return handler.handle(userId, amount, requestMethod);
		
		PaymentContext context = new PaymentContext(userId, amount, handler, requestMethod, merchantCode, idempotencyKey);
		context.setState(new CreatedState());
		
		PaymentHistory history = new PaymentHistory();
		//save before processing
		history.save(context);
		
		try {
			context.process();
			PaymentStatus status = context.getFinalStatus();
			
			if(PaymentStatus.SUCCESS == status) {
				PaymentVisitor feeCalcultationVisitor = new FeeCalculationVisitor();
				PaymentVisitor auditVisitor = new AuditVisitor();
				
				PaymentStrategy strategy = context.getStrategy();
				strategy.accept(feeCalcultationVisitor);
				strategy.accept(auditVisitor);
			}
		} catch(Exception e) {
			log.error("Error with message {}", e.getMessage(), e);
			//restore
			context.restore(history.undo());
		}
		
		return context.getFinalStatus();
	}

}
