CREATE TABLE wallet_balance (
	id UUID PRIMARY KEY,
	amount NUMERIC(19,4) NOT NULL,
	currency VARCHAR(10) NOT NULL,
	last_updated_time TIMESTAMP NOT NULL,
	version BIGINT
);

CREATE TABLE wallet_point(
	id UUID PRIMARY KEY,
	amount NUMERIC(19,4) NOT NULL,
	last_updated_time TIMESTAMP NOT NULL,
	version BIGINT
);

CREATE TABLE wallet(
	id UUID PRIMARY KEY,
	user_id UUID NOT NULL,
	virtual_account_number VARCHAR(50) NOT NULL,
	amount NUMERIC(19,4) NOT NULL,
	last_updated_time TIMESTAMP NOT NULL,
	active BOOLEAN DEFAULT TRUE,
	wallet_balance_id UUID,
	wallet_point_id UUID,

	CONSTRAINT fk_wallet_balance
        FOREIGN KEY (wallet_balance_id)
        REFERENCES wallet_balance(id),

    CONSTRAINT fk_wallet_point
        FOREIGN KEY (wallet_point_id)
        REFERENCES wallet_point(id)
);

CREATE UNIQUE INDEX idx_wallet_user on wallet(user_id);

CREATE TABLE wallet_credit_card(
	id UUID PRIMARY KEY,
	cc_provider VARCHAR(50) NOT NULL,
	loan_amount NUMERIC(19,4) NOT NULL,
	selected_default BOOLEAN NOT NULL,
	active BOOLEAN DEFAULT TRUE,
	last_updated_time TIMESTAMP NOT NULL,
	version BIGINT,

	wallet_id UUID,

	CONSTRAINT fk_wallet_credit_card_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallet(id)
);

CREATE INDEX idx_wallet_credit_card_wallet on wallet_credit_card(wallet_id);

CREATE TABLE transaction_ledger(
	id UUID PRIMARY KEY,
	amount NUMERIC(19,4) NOT NULL,
	user_id UUID NOT NULL,
	payment_method VARCHAR(50),
	wallet_reference_id VARCHAR(50),
	merchant_code UUID NOT NULL,
	idempotency_key VARCHAR(35) NOT NULL UNIQUE,
	created_at TIMESTAMP NOT NULL,
	status VARCHAR(20) NOT NULL,
	additional_info VARCHAR(80)
);

CREATE INDEX idx_idempotency_key_ledger on transaction_ledger(idempotency_key);
CREATE INDEX idx_trasaction_user_ledger on transaction_ledger(user_id);
CREATE INDEX idx_trasaction_merchant_ledger on transaction_ledger(merchant_code);
CREATE INDEX idx_trasaction_status_ledger on transaction_ledger(status);