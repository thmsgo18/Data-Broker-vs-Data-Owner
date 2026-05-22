package com.brokervsowner;

import com.brokervsowner.agents.DataOwnerAgent;
import com.brokervsowner.config.NegotiationConfig;
import com.brokervsowner.database.DatasetDatabase;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

import java.io.IOException;

/**
 * Entry point of the JADE platform.
 * Creates and starts the DataBroker and DataOwner agents in the main container.
 */
public class MainContainer {

    /**
     * Configures negotiation parameters, starts the JADE platform, launches both
     * agents, then waits for the user to press Enter before starting the negotiation.
     *
     * @param args unused
     */
    public static void main(String[] args) {

        // Negotiation configuration
        NegotiationConfig.MAX_ROUNDS                   = 5;    // max rounds
        NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT = 0.10; // 10% per round

        // Display available datasets
        DatasetDatabase.printAll();
        System.out.println();

        // Start JADE platform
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
                    "com.brokervsowner.agents.DataOwnerAgent",
                    new Object[]{}  // random selection
            );

            AgentController dataBroker = mainContainer.createNewAgent(
                    "DataBroker",
                    "com.brokervsowner.agents.DataBrokerAgent",
                    new Object[]{}
            );

            dataBroker.start();
            dataOwner.start();

            System.out.println("JADE started. Go to Tools > Start Sniffer, then sniff both agents.");
            System.out.println("Press Enter when ready to start the negotiation...");
            try { System.in.read(); } catch (IOException ignored) {}

            DataOwnerAgent.startSignal = true;

        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}
