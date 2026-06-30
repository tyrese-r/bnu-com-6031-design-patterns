package dev.tbertie.scenario2_insurance;

import java.util.ArrayList;
import java.util.List;

// --- Strategy Pattern ---

interface PremiumReactionStrategy {
    void react(String entityName, double oldPremium, double newPremium);
}

class AdjustCoverageStrategy implements PremiumReactionStrategy {
    @Override
    public void react(String entityName, double oldPremium, double newPremium) {
        if (newPremium > oldPremium) {
            System.out.println("[" + entityName + "] Premium rose by £"
                    + String.format("%.2f", newPremium - oldPremium)
                    + " - reducing coverage to compensate.");
        } else {
            System.out.println("[" + entityName + "] Premium dropped - expanding coverage.");
        }
    }
}

class RecalculateRiskStrategy implements PremiumReactionStrategy {
    @Override
    public void react(String entityName, double oldPremium, double newPremium) {
        double changePercent = ((newPremium - oldPremium) / oldPremium) * 100;
        System.out.printf("[%s] Recalculating risk model - premium shifted %.1f%%.%n",
                entityName, changePercent);
    }
}

class AuditComplianceStrategy implements PremiumReactionStrategy {
    @Override
    public void react(String entityName, double oldPremium, double newPremium) {
        System.out.printf("[%s] Logging premium change £%.2f -> £%.2f for regulatory audit.%n",
                entityName, oldPremium, newPremium);
    }
}

class UpdatePricingStrategy implements PremiumReactionStrategy {
    @Override
    public void react(String entityName, double oldPremium, double newPremium) {
        System.out.printf("[%s] New base premium is £%.2f.%n",
                entityName, newPremium);
    }
}


// --- Observer Pattern ---

interface PremiumObserver {
    void onPremiumChanged(double oldPremium, double newPremium);
}

class InsurancePremium {
    private double premium;
    private final List<PremiumObserver> observers = new ArrayList<>();

    InsurancePremium(double initialPremium) {
        this.premium = initialPremium;
    }

    void addObserver(PremiumObserver observer) {
        observers.add(observer);
    }

    void setPremium(double newPremium) {
        double old = this.premium;
        this.premium = newPremium;
        System.out.printf("%nPremium changed: £%.2f → £%.2f%n", old, newPremium);
        for (PremiumObserver observer : observers) {
            observer.onPremiumChanged(old, newPremium);
        }
    }

    double getPremium() { return premium; }
}

// Each entity is an observer. The reaction is strategy
class InsuranceEntity implements PremiumObserver {
    private final String name;
    private final PremiumReactionStrategy strategy;

    InsuranceEntity(String name, PremiumReactionStrategy strategy) {
        this.name = name;
        this.strategy = strategy;
    }

    @Override
    public void onPremiumChanged(double oldPremium, double newPremium) {
        strategy.react(name, oldPremium, newPremium);
    }
}


// Runner
public class InsuranceSolution {
    public static void main(String[] args) {
        InsurancePremium premium = new InsurancePremium(200.00);

        premium.addObserver(new InsuranceEntity("Customer",   new AdjustCoverageStrategy()));
        premium.addObserver(new InsuranceEntity("Underwriter", new RecalculateRiskStrategy()));
        premium.addObserver(new InsuranceEntity("Regulator",  new AuditComplianceStrategy()));
        premium.addObserver(new InsuranceEntity("Broker",     new UpdatePricingStrategy()));

        premium.setPremium(240.00);
        premium.setPremium(190.00);
    }
}
