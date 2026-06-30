package dev.tbertie.scenario8_support;

// --- State Pattern ---
// Each state is an object that knows its own label, making transitions explicit and traceable.

interface TicketState {
    String label();
}

class OpenState implements TicketState {
    @Override
    public String label() { return "Open"; }
}

class InProgressState implements TicketState {
    @Override
    public String label() { return "In Progress"; }
}

class ResolvedState implements TicketState {
    @Override
    public String label() { return "Resolved"; }
}

// Ticket holds severity and issue description. Its state transitions as it moves through the chain.
class Ticket {
    final int severity;
    final String issue;
    private TicketState state = new OpenState();

    Ticket(int severity, String issue) {
        this.severity = severity;
        this.issue = issue;
    }

    void setState(TicketState newState) {
        System.out.printf("  [Ticket] '%s' state: %s -> %s%n", issue, state.label(), newState.label());
        this.state = newState;
    }

    String status() { return state.label(); }
}


// --- Template Method Pattern ---
// SupportHandler defines the fixed skeleton for processing any ticket.

abstract class SupportHandler {
    private SupportHandler next;

    SupportHandler setNext(SupportHandler handler) {
        this.next = handler;
        return handler;
    }

    // Template method - sealed so no subclass can alter the processing order.
    final void handle(Ticket ticket) {
        ticket.setState(new InProgressState());
        if (canResolve(ticket)) {
            resolve(ticket);
            ticket.setState(new ResolvedState());
        } else if (next != null) {
            escalate(ticket);
            next.handle(ticket);
        } else {
            System.out.printf("  [System] No handler could resolve '%s'.%n", ticket.issue);
        }
    }

    abstract boolean canResolve(Ticket ticket);
    abstract void resolve(Ticket ticket);
    abstract void escalate(Ticket ticket);
}


// --- Chain of Responsibility Pattern ---
// Each level knows only its own capability threshold.
// If a ticket exceeds that threshold it is passed along the chain.

class L1Support extends SupportHandler {
    @Override
    boolean canResolve(Ticket t) { return t.severity == 1; }

    @Override
    void resolve(Ticket t) {
        System.out.println("  [L1] Basic issue handled: resetting credentials and clearing cache.");
    }

    @Override
    void escalate(Ticket t) {
        System.out.println("  [L1] Severity too high - passing to Level 2 support.");
    }
}

class L2Support extends SupportHandler {
    @Override
    boolean canResolve(Ticket t) { return t.severity == 2; }

    @Override
    void resolve(Ticket t) {
        System.out.println("  [L2] Technical issue handled: reinstalling application and applying patch.");
    }

    @Override
    void escalate(Ticket t) {
        System.out.println("  [L2] Issue requires senior engineer - escalating to Level 3 support.");
    }
}

class L3Support extends SupportHandler {
    @Override
    boolean canResolve(Ticket t) { return true; }

    @Override
    void resolve(Ticket t) {
        System.out.println("  [L3] Critical issue handled: restoring database from backup and auditing logs.");
    }

    @Override
    void escalate(Ticket t) {}
}


// Runner
public class SupportSolution {
    public static void main(String[] args) {

        // Wire the chain: L1 -> L2 -> L3
        L1Support l1 = new L1Support();
        l1.setNext(new L2Support()).setNext(new L3Support());

        System.out.println("=== Ticket 1: Password reset (Severity 1 - handled by L1) ===");
        l1.handle(new Ticket(1, "Password reset"));

        System.out.println("\n=== Ticket 2: Software crash (Severity 2 - escalated to L2) ===");
        l1.handle(new Ticket(2, "Software crash"));

        System.out.println("\n=== Ticket 3: Database corruption (Severity 3 - escalated to L3) ===");
        l1.handle(new Ticket(3, "Database corruption"));
    }
}
