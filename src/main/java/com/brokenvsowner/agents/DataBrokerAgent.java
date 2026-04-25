package com.brokenvsowner.agents;

import com.brokenvsowner.api.RaisonApiClient;
import com.brokenvsowner.behaviours.DataBrokerBehaviour;
import com.brokenvsowner.config.NegotiationConfig;
import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class DataBrokerAgent extends Agent {

    private RaisonApiClient raisonClient;
    private double maxNegotiationPrice;

    @Override
    protected void setup() {
        System.out.println("[DataBroker] Agent started: " + getAID().getName());

        Object[] args = getArguments();
        if (args != null && args.length > 0 && args[0] instanceof Double) {
            maxNegotiationPrice = (Double) args[0];
        } else {
            maxNegotiationPrice = NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE;
        }
        System.out.println("[DataBroker] Max negotiation price: " + maxNegotiationPrice + " EUR");

        raisonClient = new RaisonApiClient("PRJ31825");

        registerService();

        addBehaviour(new DataBrokerBehaviour(this, raisonClient, maxNegotiationPrice));
    }

    private void registerService() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("data-broker");
        sd.setName("DataBrokerService");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
            System.out.println("[DataBroker] Service registered in DF.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void takeDown() {
        try { DFService.deregister(this); } catch (FIPAException e) { e.printStackTrace(); }
        System.out.println("[DataBroker] Agent stopped.");
    }
}
