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

public class DataOwnerAgent extends Agent {

    private RaisonApiClient raisonClient;
    private DataOffer selectedOffer;

    @Override
    protected void setup() {
        System.out.println("[DataOwner] Agent started: " + getAID().getName());

        // Sélection de l'offre
        Object[] args = getArguments();
        if (args != null && args.length > 0 && args[0] instanceof Integer) {
            int index = (Integer) args[0];
            selectedOffer = DatasetDatabase.getOffer(index);
            System.out.println("[DataOwner] Offer selected (index " + index + "): " + selectedOffer);
        } else {
            selectedOffer = DatasetDatabase.getRandomOffer();
            System.out.println("[DataOwner] Offer selected randomly: " + selectedOffer);
        }

        // Initialisation du client API Raison (PRJ31775 = DataOwner)
        raisonClient = new RaisonApiClient("PRJ31775");

        registerService();

        // Délai avant de démarrer la négociation (pour activer le Sniffer dans la GUI)
        System.out.println("[DataOwner] Negotiation starts in " + (NegotiationConfig.STARTUP_DELAY_MS / 1000) + "s -- activate the Sniffer now!");
        addBehaviour(new WakerBehaviour(this, NegotiationConfig.STARTUP_DELAY_MS) {
            @Override
            protected void onWake() {
                System.out.println("[DataOwner] Starting negotiation.");
                myAgent.addBehaviour(new DataOwnerBehaviour(myAgent, selectedOffer, raisonClient));
            }
        });
    }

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

    @Override
    protected void takeDown() {
        try { DFService.deregister(this); } catch (FIPAException e) { e.printStackTrace(); }
        System.out.println("[DataOwner] Agent stopped.");
    }
}
