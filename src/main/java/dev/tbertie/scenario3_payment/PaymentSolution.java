package dev.tbertie.scenario3_payment;

import java.util.ArrayDeque;
import java.util.Deque;

// --- Abstract Factory Pattern ---

interface PaymentProcessor {
    void process(double amount);
    void refund(double amount);
}

interface Receipt {
    void generate(double amount);
}

interface PaymentFactory {
    PaymentProcessor createProcessor();
    Receipt createReceipt();
}

// Credit Card family
class CreditCardProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.printf("[CreditCard] Charging £%.2f via card network.%n", amount);
    }
    @Override
    public void refund(double amount) {
        System.out.printf("[CreditCard] Reversing £%.2f back to card.%n", amount);
    }
}

class CreditCardReceipt implements Receipt {
    @Override
    public void generate(double amount) {
        System.out.printf("[CreditCard] Receipt: £%.2f charged to card ending ****.%n", amount);
    }
}

class CreditCardFactory implements PaymentFactory {
    @Override public PaymentProcessor createProcessor() { return new CreditCardProcessor(); }
    @Override public Receipt createReceipt()            { return new CreditCardReceipt(); }
}

// PayPal family
class PayPalProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.printf("[PayPal] Debiting £%.2f from PayPal balance.%n", amount);
    }
    @Override
    public void refund(double amount) {
        System.out.printf("[PayPal] Returning £%.2f to PayPal balance.%n", amount);
    }
}

class PayPalReceipt implements Receipt {
    @Override
    public void generate(double amount) {
        System.out.printf("[PayPal] Receipt: £%.2f sent via PayPal transaction ID #PP-%d.%n",
                amount, System.currentTimeMillis() % 100000);
    }
}

class PayPalFactory implements PaymentFactory {
    @Override public PaymentProcessor createProcessor() { return new PayPalProcessor(); }
    @Override public Receipt createReceipt()            { return new PayPalReceipt(); }
}

// Cryptocurrency family
class CryptoProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.printf("[Crypto] Broadcasting £%.2f equivalent to blockchain.%n", amount);
    }
    @Override
    public void refund(double amount) {
        System.out.printf("[Crypto] Issuing £%.2f refund transaction on-chain.%n", amount);
    }
}

class CryptoReceipt implements Receipt {
    @Override
    public void generate(double amount) {
        System.out.printf("[Crypto] Receipt: £%.2f confirmed at block hash 0x%x.%n",
                amount, System.currentTimeMillis());
    }
}

class CryptoFactory implements PaymentFactory {
    @Override public PaymentProcessor createProcessor() { return new CryptoProcessor(); }
    @Override public Receipt createReceipt()            { return new CryptoReceipt(); }
}


// --- Command Pattern ---

interface PaymentCommand {
    void execute();
    void undo();
}

class MakePaymentCommand implements PaymentCommand {
    private final PaymentProcessor processor;
    private final Receipt receipt;
    private final double amount;

    MakePaymentCommand(PaymentFactory factory, double amount) {
        this.processor = factory.createProcessor();
        this.receipt   = factory.createReceipt();
        this.amount    = amount;
    }

    @Override
    public void execute() {
        processor.process(amount);
        receipt.generate(amount);
    }

    @Override
    public void undo() {
        processor.refund(amount);
    }
}

// Invoker: submits commands and tracks history for refunds
class PaymentTerminal {
    private final Deque<PaymentCommand> history = new ArrayDeque<>();

    void submit(PaymentCommand command) {
        command.execute();
        history.push(command);
    }

    void refundLast() {
        if (history.isEmpty()) {
            System.out.println("[Terminal] No payments to refund.");
            return;
        }
        history.pop().undo();
    }
}


// Runner
public class PaymentSolution {
    public static void main(String[] args) {
        PaymentTerminal terminal = new PaymentTerminal();

        System.out.println("=== Credit Card Payment ===");
        terminal.submit(new MakePaymentCommand(new CreditCardFactory(), 149.99));

        System.out.println("\n=== PayPal Payment ===");
        terminal.submit(new MakePaymentCommand(new PayPalFactory(), 39.00));

        System.out.println("\n=== Crypto Payment ===");
        terminal.submit(new MakePaymentCommand(new CryptoFactory(), 299.50));

        System.out.println("\n=== Refund last payment ===");
        terminal.refundLast();

        System.out.println("\n=== Refund previous payment ===");
        terminal.refundLast();
    }
}
