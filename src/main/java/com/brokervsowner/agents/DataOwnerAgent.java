package com.brokervsowner.agents;

import com.brokervsowner.api.RaisonApiClient;
import com.brokervsowner.behaviours.DataOwnerBehaviour;
import com.brokervsowner.database.DatasetDatabase;
import com.brokervsowner.model.DataOffer;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

import java.io.IOException;

/**
 * JADE agent representing the data owner.
 * Selects a dataset offer (by index or randomly), registers itself as a
 * "data-owner" service in the DF, then waits for {@link #startSignal} to be
 * set to {@code true} before launching
 * {@link com.brokervsowner.behaviours.DataOwnerBehaviour}.
 *
 * <p>Optional argument: {@code args[0]} (Integer) — index of the offer to use.
 * If absent, an offer is selected randomly from {@link com.brokervsowner.database.DatasetDatabase}.
 */
public class DataOwnerAgent extends Agent {

    /** Set to true from MainContainer to trigger the start of the negotiation. */
    public static volatile boolean startSignal = false;

    private RaisonApiClient raisonClient;
    private DataOffer selectedOffer;

    @Override
    protected void setup() {
        System.out.println("[DataOwner] Agent started: " + getAID().getName());

        // Offer selection
        Object[] args = getArguments();
        if (args != null && args.length > 0 && args[0] instanceof Integer) {
            int index = (Integer) args[0];
            selectedOffer = DatasetDatabase.getOffer(index);
            System.out.println("[DataOwner] Offer selected (index " + index + "): " + selectedOffer);
        } else {
            selectedOffer = DatasetDatabase.getRandomOffer();
            System.out.println("[DataOwner] Offer selected randomly: " + selectedOffer);
        }

        raisonClient = new RaisonApiClient(RaisonApiClient.loadProperty("raison.owner.project.id"));

        registerService();

        // Wait for the user to press Enter in the terminal before starting
        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                if (DataOwnerAgent.startSignal) {
                    System.out.println("[DataOwner] Starting negotiation.");
                    myAgent.addBehaviour(new DataOwnerBehaviour(myAgent, selectedOffer, raisonClient));
                    myAgent.removeBehaviour(this);
                } else {
                    block(100);
                }
            }
        });
    }

    /** Registers this agent as a "data-owner" service in the Directory Facilitator. */
    private void registerService() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("data-owner");
        sd.setName("DataOwnerService");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
            System.out.println("[DataOwner] Service registered in DF.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }

    /** Deregisters from the DF, waits for user confirmation, then shuts down the platform. */
    @Override
    protected void takeDown() {
        try { DFService.deregister(this); } catch (FIPAException e) { e.printStackTrace(); }
        System.out.println("[DataOwner] Agent stopped.");
        System.out.println("\nPress Enter to quit.");
        try { System.in.read(); } catch (IOException ignored) {}
        jade.core.Runtime.instance().shutDown();
        System.exit(0);
    }
}
