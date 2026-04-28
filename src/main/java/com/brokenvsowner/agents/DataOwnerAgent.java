package com.brokenvsowner.agents;

import com.brokenvsowner.api.RaisonApiClient;
import com.brokenvsowner.behaviours.DataOwnerBehaviour;
import com.brokenvsowner.config.NegotiationConfig;
import com.brokenvsowner.database.DatasetDatabase;
import com.brokenvsowner.model.DataOffer;
import jade.core.Agent;
import jade.core.behaviours.WakerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

/**
 * JADE agent representing the data owner.
 * Selects a dataset offer (by index or randomly), registers itself as a
 * "data-owner" service in the DF, then starts
 * {@link com.brokenvsowner.behaviours.DataOwnerBehaviour} after a short delay
 * to allow the JADE Sniffer to be activated.
 *
 * <p>Optional argument: {@code args[0]} (Integer) — index of the offer to use.
 * If absent, an offer is selected randomly from {@link com.brokenvsowner.database.DatasetDatabase}.
 */
public class DataOwnerAgent extends Agent {

    private RaisonApiClient raisonClient;
    private DataOffer selectedOffer;

    /**
     * Initialises the agent: selects an offer, creates the Raison client,
     * registers the DF service, and schedules the negotiation behaviour.
     */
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

        // Initialize the Raison API client (PRJ31775 = DataOwner)
        raisonClient = new RaisonApiClient("PRJ31775");

        registerService();

        // Delay before starting negotiation (to allow activating the Sniffer in the GUI)
        System.out.println("[DataOwner] Negotiation starts in " + (NegotiationConfig.STARTUP_DELAY_MS / 1000) + "s -- activate the Sniffer now!");
        addBehaviour(new WakerBehaviour(this, NegotiationConfig.STARTUP_DELAY_MS) {
            @Override
            protected void onWake() {
                System.out.println("[DataOwner] Starting negotiation.");
                myAgent.addBehaviour(new DataOwnerBehaviour(myAgent, selectedOffer, raisonClient));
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

    /** Deregisters from the DF and shuts down the JADE platform. */
    @Override
    protected void takeDown() {
        try { DFService.deregister(this); } catch (FIPAException e) { e.printStackTrace(); }
        System.out.println("[DataOwner] Agent stopped. Shutting down platform...");
        jade.core.Runtime.instance().shutDown();
        System.exit(0);
    }
}
