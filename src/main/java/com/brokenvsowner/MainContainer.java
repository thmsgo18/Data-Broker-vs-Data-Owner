package com.brokenvsowner;

import com.brokenvsowner.config.NegotiationConfig;
import com.brokenvsowner.database.DatasetDatabase;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

public class MainContainer {

    public static void main(String[] args) {

        // ── Negotiation configuration ───────────────────────────────────
        NegotiationConfig.MAX_ROUNDS                    = 5;      // max rounds
        NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT  = 0.10;   // 10% per round
        NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE = 1500.0; // broker budget ceiling
        NegotiationConfig.STARTUP_DELAY_MS              = 10_000; // 10s to activate Sniffer

        // ── Display available datasets ──────────────────────────────────
        DatasetDatabase.printAll();
        System.out.println();

        // ── Start JADE platform ─────────────────────────────────────────
        Runtime rt = Runtime.instance();
        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.MAIN_HOST, "localhost");
        profile.setParameter(Profile.GUI, "true");

        AgentContainer mainContainer = rt.createMainContainer(profile);

        try {
            // DataOwner — args[0] = dataset index (leave empty for random selection)
            // Example: new Object[]{2} to force dataset at index 2
            AgentController dataOwner = mainContainer.createNewAgent(
                    "DataOwner",
                    "com.brokenvsowner.agents.DataOwnerAgent",
                    new Object[]{}  // random selection
            );

            // DataBroker — args[0] = max negotiation price
            AgentController dataBroker = mainContainer.createNewAgent(
                    "DataBroker",
                    "com.brokenvsowner.agents.DataBrokerAgent",
                    new Object[]{NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE}
            );

            dataBroker.start();
            dataOwner.start();

            System.out.println("JADE platform started. Negotiation in progress...\n");

        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}
