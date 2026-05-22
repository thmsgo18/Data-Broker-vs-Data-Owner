package com.brokervsowner.agents;

import com.brokervsowner.api.RaisonApiClient;
import com.brokervsowner.behaviours.DataBrokerBehaviour;
import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

/**
 * JADE agent representing the data broker.
 * Registers itself as a "data-broker" service in the DF, then runs
 * {@link com.brokervsowner.behaviours.DataBrokerBehaviour} to evaluate
 * offers from the DataOwner using the Raison reasoning API.
 */
public class DataBrokerAgent extends Agent {

    private RaisonApiClient raisonClient;

    /**
     * Initialises the agent: creates the Raison client, registers the DF service,
     * and adds the behaviour.
     */
    @Override
    protected void setup() {
        System.out.println("[DataBroker] Agent started: " + getAID().getName());

        raisonClient = new RaisonApiClient(RaisonApiClient.loadProperty("raison.broker.project.id"));

        registerService();

        addBehaviour(new DataBrokerBehaviour(this, raisonClient));
    }

    /** Registers this agent as a "data-broker" service in the Directory Facilitator. */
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

    /** Deregisters from the DF when the agent is stopped. */
    @Override
    protected void takeDown() {
        try { DFService.deregister(this); } catch (FIPAException e) { e.printStackTrace(); }
        System.out.println("[DataBroker] Agent stopped.");
    }
}
