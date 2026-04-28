package com.brokenvsowner.behaviours;

import com.brokenvsowner.api.RaisonApiClient;
import com.brokenvsowner.api.model.RaisonElement;
import com.brokenvsowner.api.model.RaisonOption;
import com.brokenvsowner.api.model.RaisonResult;
import com.brokenvsowner.config.NegotiationConfig;
import com.brokenvsowner.model.DataOffer;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Cyclic behaviour of the DataOwner agent, implemented as a manual state machine.
 *
 * <ul>
 *   <li>{@code STATE_SEND_OFFER}    — builds a JSON offer and sends it to the DataBroker via ACL {@code REQUEST}.</li>
 *   <li>{@code STATE_WAIT_RESPONSE} — waits for the DataBroker's ACL {@code INFORM} and handles the decision.</li>
 *   <li>{@code STATE_DONE}          — negotiation is over; calls {@code doDelete()} to stop the agent.</li>
 * </ul>
 *
 * <p>When the broker requests a price or duration concession, the DataOwner consults
 * the Raison API (PRJ31775) to decide whether to comply or reject the negotiation.
 */
public class DataOwnerBehaviour extends CyclicBehaviour {

    // --- Raison IDs PRJ31775 (DataOwner) ---
    private static final String ELM_BROKER_DECISION  = "OPT422118"; // broker_decision(Decision)
    private static final String ELM_INITIAL_PRICE    = "OPT422168"; // initial_price(Price)
    private static final String ELM_INITIAL_DURATION = "OPT422218"; // initial_duration(Duration)
    private static final String ELM_FLOOR_PRICE      = "OPT422268"; // floor_price(FloorPrice)
    private static final String ELM_MIN_DURATION     = "OPT422318"; // min_duration(MinDuration)

    private static final String OPT_REJECT_NEG  = "OPT423618"; // reject the negotiation
    private static final String OPT_CHANGE_DUR  = "OPT423568"; // change the duration
    private static final String OPT_LOWER_PRICE = "OPT423518"; // lower the price

    // --- States ---
    private static final int STATE_SEND_OFFER    = 0;
    private static final int STATE_WAIT_RESPONSE = 1;
    private static final int STATE_DONE          = 2;

    private int state = STATE_SEND_OFFER;
    private int round = 0;

    private final DataOffer offer;
    private final RaisonApiClient raisonClient;
    private final Gson gson = new Gson();
    private AID dataBrokerAID;

    /**
     * @param agent        the hosting DataOwner agent
     * @param offer        the dataset offer to negotiate
     * @param raisonClient configured Raison API client (PRJ31775)
     */
    public DataOwnerBehaviour(Agent agent, DataOffer offer, RaisonApiClient raisonClient) {
        super(agent);
        this.offer = offer;
        this.raisonClient = raisonClient;
    }

    @Override
    public void action() {
        switch (state) {
            case STATE_SEND_OFFER:    sendOffer();       break;
            case STATE_WAIT_RESPONSE: waitForResponse(); break;
            case STATE_DONE:
                System.out.println("\n[DataOwner] Negotiation complete. Shutting down in 10 seconds...");
                try { Thread.sleep(10_000); } catch (InterruptedException ignored) {}
                myAgent.doDelete();
                break;
        }
    }

    // State: send offer

    /**
     * Sends the current offer to the DataBroker as an ACL {@code REQUEST}.
     * Aborts if the maximum number of rounds has been reached.
     */
    private void sendOffer() {
        if (round >= NegotiationConfig.MAX_ROUNDS) {
            System.out.println("\n[DataOwner] Max rounds reached (" + NegotiationConfig.MAX_ROUNDS + "). Negotiation ended.");
            state = STATE_DONE;
            return;
        }

        dataBrokerAID = findAgent("data-broker");
        if (dataBrokerAID == null) {
            System.out.println("[DataOwner] DataBroker not found in DF, retrying in 1s...");
            block(1000);
            return;
        }

        round++;

        JsonObject offerJson = new JsonObject();
        offerJson.addProperty("price",   offer.getCurrentPrice());
        offerJson.addProperty("quality", offer.getQualityScore());
        if (offer.getDurationMonths() == -1) {
            offerJson.addProperty("duration", "unlimited");
        } else {
            offerJson.addProperty("duration", offer.getDurationMonths());
        }
        offerJson.addProperty("round", round);

        ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
        msg.addReceiver(dataBrokerAID);
        msg.setContent(offerJson.toString());
        myAgent.send(msg);

        System.out.println("\n[DataOwner] ------------------------------------------");
        System.out.printf("[DataOwner] Offer sent (round %d/%d)%n", round, NegotiationConfig.MAX_ROUNDS);
        System.out.printf("[DataOwner]   Dataset  : %s%n", offer.getDataset().getName());
        System.out.printf("[DataOwner]   Price    : %.0f EUR (floor: %.0f EUR)%n", offer.getCurrentPrice(), offer.getFloorPrice());
        System.out.printf("[DataOwner]   Duration : %s (min: %s)%n", offer.getDurationLabel(), offer.getMinDurationLabel());
        System.out.printf("[DataOwner]   Quality  : %.1f/10%n", offer.getQualityScore());

        state = STATE_WAIT_RESPONSE;
    }

    // State: wait for broker response

    /**
     * Waits for the DataBroker's ACL {@code INFORM} and dispatches on the decision string
     * ({@code accept}, {@code reject}, {@code negotiate_price}, {@code negotiate_duration}).
     */
    private void waitForResponse() {
        MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.INFORM);
        ACLMessage msg = myAgent.receive(mt);

        if (msg == null) {
            block();
            return;
        }

        JsonObject response = gson.fromJson(msg.getContent(), JsonObject.class);
        String decision = response.get("decision").getAsString();
        System.out.println("[DataOwner] Decision received from DataBroker: " + decision);

        switch (decision) {
            case "accept":
                System.out.println("\n[DataOwner] DEAL! Offer accepted.");
                System.out.printf("[DataOwner]   Final price: %.0f EUR | Duration: %s | Quality: %.1f%n",
                        offer.getCurrentPrice(), offer.getDurationLabel(), offer.getQualityScore());
                state = STATE_DONE;
                break;

            case "reject":
                System.out.println("\n[DataOwner] Offer rejected. Negotiation ended.");
                state = STATE_DONE;
                break;

            case "negotiate_price":
                handleNegotiatePrice();
                break;

            case "negotiate_duration":
                handleNegotiateDuration();
                break;

            default:
                System.out.println("[DataOwner] Unknown decision: " + decision);
                state = STATE_DONE;
        }
    }

    // Negotiation handlers

    /**
     * Asks Raison whether to lower the price. If yes, updates the offer and re-sends it;
     * otherwise sends a REFUSE to the broker and ends the negotiation.
     */
    private void handleNegotiatePrice() {
        System.out.println("[DataOwner] DataBroker wants to negotiate price. Reasoning with Raison...");
        try {
            List<RaisonResult> results = raisonClient.reason(
                    buildElements("negotiate_price"), buildOptions());

            printRaisonResults(results);

            if (isSolution(results, OPT_LOWER_PRICE)) {
                offer.lowerPrice();
                System.out.printf("[DataOwner] Price lowered to %.0f EUR%n", offer.getCurrentPrice());
                state = STATE_SEND_OFFER;
            } else {
                System.out.println("[DataOwner] Cannot lower price further. Rejecting negotiation.");
                sendRefuseToBroker();
                state = STATE_DONE;
            }
        } catch (Exception e) {
            System.out.println("[DataOwner] Raison API error: " + e.getMessage());
            state = STATE_DONE;
        }
    }

    /**
     * Asks Raison whether to reduce the duration. If yes, updates the offer and re-sends it;
     * otherwise sends a REFUSE to the broker and ends the negotiation.
     */
    private void handleNegotiateDuration() {
        System.out.println("[DataOwner] DataBroker wants to negotiate duration. Reasoning with Raison...");
        try {
            List<RaisonResult> results = raisonClient.reason(
                    buildElements("negotiate_duration"), buildOptions());

            printRaisonResults(results);

            if (isSolution(results, OPT_CHANGE_DUR)) {
                String before = offer.getDurationLabel();
                offer.reduceDuration();
                System.out.printf("[DataOwner] Duration reduced: %s -> %s%n", before, offer.getDurationLabel());
                state = STATE_SEND_OFFER;
            } else {
                System.out.println("[DataOwner] Cannot reduce duration further. Rejecting negotiation.");
                sendRefuseToBroker();
                state = STATE_DONE;
            }
        } catch (Exception e) {
            System.out.println("[DataOwner] Raison API error: " + e.getMessage());
            state = STATE_DONE;
        }
    }


    /**
     * Builds the Raison elements (facts) for a DataOwner reasoning call.
     *
     * @param brokerDecision the decision received from the broker ({@code "negotiate_price"} or {@code "negotiate_duration"})
     * @return list of elements ready to be sent to the Raison API
     */
    private List<RaisonElement> buildElements(String brokerDecision) {
        List<RaisonElement> elements = new ArrayList<>();

        RaisonElement decEl = new RaisonElement(ELM_BROKER_DECISION);
        decEl.addParameter("Decision", brokerDecision);
        elements.add(decEl);

        RaisonElement priceEl = new RaisonElement(ELM_INITIAL_PRICE);
        priceEl.addParameter("Price", (int) offer.getCurrentPrice());
        elements.add(priceEl);

        // "unlimited" mapped to 23 (long) to avoid Raison's default unlimited arithmetic bug
        Object durValue = offer.getDurationMonths() == -1 ? 23 : offer.getDurationForRaison();
        RaisonElement durEl = new RaisonElement(ELM_INITIAL_DURATION);
        durEl.addParameter("Duration", durValue);
        elements.add(durEl);

        RaisonElement floorEl = new RaisonElement(ELM_FLOOR_PRICE);
        floorEl.addParameter("FloorPrice", (int) offer.getFloorPrice());
        elements.add(floorEl);

        Object minDurValue = offer.getMinDurationMonths() == -1 ? 23 : offer.getMinDurationForRaison();
        RaisonElement minDurEl = new RaisonElement(ELM_MIN_DURATION);
        minDurEl.addParameter("MinDuration", minDurValue);
        elements.add(minDurEl);

        return elements;
    }

    /** Returns the three options submitted to Raison for evaluation. */
    private List<RaisonOption> buildOptions() {
        List<RaisonOption> options = new ArrayList<>();
        options.add(new RaisonOption(OPT_REJECT_NEG));
        options.add(new RaisonOption(OPT_CHANGE_DUR));
        options.add(new RaisonOption(OPT_LOWER_PRICE));
        return options;
    }

    private boolean isSolution(List<RaisonResult> results, String optionId) {
        return results.stream().anyMatch(r -> r.isSolution() && r.getOption().getId().equals(optionId));
    }

    private void printRaisonResults(List<RaisonResult> results) {
        System.out.println("[DataOwner] Raison results:");
        for (RaisonResult r : results) {
            System.out.printf("  [%s] %s%s%n",
                    r.isSolution() ? "SOLUTION" : "      ",
                    r.getOption().getLabel(),
                    r.isSolution() && !r.getExplanation().isEmpty()
                            ? " -- " + r.getExplanation().get(0) : "");
        }
    }

    /** Sends an ACL {@code REFUSE} to the DataBroker to signal the end of the negotiation. */
    private void sendRefuseToBroker() {
        if (dataBrokerAID == null) return;
        ACLMessage refuse = new ACLMessage(ACLMessage.REFUSE);
        refuse.addReceiver(dataBrokerAID);
        refuse.setContent("{\"status\":\"owner_rejected\"}");
        myAgent.send(refuse);
    }

    /**
     * Looks up an agent in the DF by service type.
     *
     * @param serviceType the DF service type to search for (e.g. {@code "data-broker"})
     * @return the AID of the first matching agent, or {@code null} if none found
     */
    private AID findAgent(String serviceType) {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType(serviceType);
        template.addServices(sd);
        try {
            DFAgentDescription[] results = DFService.search(myAgent, template);
            if (results.length > 0) return results[0].getName();
        } catch (FIPAException e) {
            e.printStackTrace();
        }
        return null;
    }
}
