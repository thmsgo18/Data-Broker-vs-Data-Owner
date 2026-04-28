package com.brokenvsowner.behaviours;

import com.brokenvsowner.api.RaisonApiClient;
import com.brokenvsowner.api.model.RaisonElement;
import com.brokenvsowner.api.model.RaisonOption;
import com.brokenvsowner.api.model.RaisonResult;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Cyclic behaviour of the DataBroker agent.
 *
 * <p>Waits for an ACL {@code REQUEST} from the DataOwner containing a JSON offer
 * (price, quality, duration, round). Calls the Raison API (PRJ31825) to decide
 * whether to accept, reject, or request a price or duration concession, then
 * replies with an ACL {@code INFORM} carrying the decision.
 * If the DataOwner sends a {@code REFUSE}, the negotiation ends and the agent stops.
 */
public class DataBrokerBehaviour extends CyclicBehaviour {

    // --- Raison IDs PRJ31825 (DataBroker) ---
    private static final String ELM_GET_OFFER = "OPT416768"; // get an offer (no parameter)
    private static final String ELM_PRICE     = "OPT416818"; // price(Price)
    private static final String ELM_QUALITY   = "OPT416868"; // quality(Quality)
    private static final String ELM_DURATION  = "OPT416918"; // duration(Duration)

    private static final String OPT_NEG_DURATION = "OPT418518"; // Negotiate duration
    private static final String OPT_NEG_PRICE    = "OPT418468"; // Negotiate price
    private static final String OPT_REJECT       = "OPT411068"; // reject
    private static final String OPT_ACCEPT       = "OPT411018"; // accept

    private static final int STATE_DONE = 1;

    private int state = 0;

    private final RaisonApiClient raisonClient;
    private final Gson gson = new Gson();

    /**
     * @param agent        the hosting DataBroker agent
     * @param raisonClient configured Raison API client (PRJ31825)
     */
    public DataBrokerBehaviour(Agent agent, RaisonApiClient raisonClient) {
        super(agent);
        this.raisonClient = raisonClient;
    }

    @Override
    public void action() {
        if (state == STATE_DONE) {
            System.out.println("\n[DataBroker] Negotiation complete. Shutting down in 10 seconds...");
            try { Thread.sleep(10_000); } catch (InterruptedException ignored) {}
            myAgent.doDelete();
            return;
        }

        // Listen for REQUEST (new offer) or REFUSE (DataOwner rejected)
        MessageTemplate mt = MessageTemplate.or(
                MessageTemplate.MatchPerformative(ACLMessage.REQUEST),
                MessageTemplate.MatchPerformative(ACLMessage.REFUSE)
        );

        ACLMessage msg = myAgent.receive(mt);
        if (msg == null) {
            block();
            return;
        }

        if (msg.getPerformative() == ACLMessage.REFUSE) {
            System.out.println("\n[DataBroker] DataOwner rejected the negotiation. Negotiation ended.");
            state = STATE_DONE;
            return;
        }

        processOffer(msg);
    }

    /**
     * Parses the offer from {@code msg}, calls Raison, and sends the decision back.
     *
     * @param msg the REQUEST message containing the JSON offer
     */
    private void processOffer(ACLMessage msg) {
        JsonObject offer = gson.fromJson(msg.getContent(), JsonObject.class);

        double price   = offer.get("price").getAsDouble();
        double quality = offer.get("quality").getAsDouble();
        int round      = offer.get("round").getAsInt();

        // Duration: can be an integer or "unlimited"
        Object duration;
        JsonPrimitive durPrim = offer.get("duration").getAsJsonPrimitive();
        if (durPrim.isString()) {
            duration = "unlimited";
        } else {
            duration = durPrim.getAsInt();
        }

        System.out.println("\n[DataBroker] ------------------------------------------");
        System.out.printf("[DataBroker] Offer received (round %d)%n", round);
        System.out.printf("[DataBroker]   Price    : %.0f EUR%n", price);
        System.out.printf("[DataBroker]   Quality  : %.1f/10%n", quality);
        System.out.printf("[DataBroker]   Duration : %s%n", duration);
        System.out.println("[DataBroker] Reasoning with Raison...");

        try {
            List<RaisonElement> elements = buildElements(price, quality, duration);
            List<RaisonOption>  options  = buildOptions();

            List<RaisonResult> results = raisonClient.reason(elements, options);
            printRaisonResults(results);

            String decision = determineDecision(results);

            ACLMessage reply = msg.createReply();
            reply.setPerformative(ACLMessage.INFORM);
            JsonObject decisionJson = new JsonObject();
            decisionJson.addProperty("decision", decision);
            reply.setContent(decisionJson.toString());
            myAgent.send(reply);

            System.out.println("[DataBroker] Decision sent: " + decision);

            if ("accept".equals(decision) || "reject".equals(decision)) {
                state = STATE_DONE;
            }

        } catch (Exception e) {
            System.out.println("[DataBroker] Raison API error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Picks the highest-priority solution from the Raison results.
     * Priority order: accept &gt; negotiate_price &gt; negotiate_duration &gt; reject.
     *
     * @param results list returned by the Raison API
     * @return the chosen decision string
     */
    private String determineDecision(List<RaisonResult> results) {
        if (isSolution(results, OPT_ACCEPT))       return "accept";
        if (isSolution(results, OPT_NEG_PRICE))    return "negotiate_price";
        if (isSolution(results, OPT_NEG_DURATION)) return "negotiate_duration";
        return "reject";
    }

    private boolean isSolution(List<RaisonResult> results, String optionId) {
        return results.stream().anyMatch(r -> r.isSolution() && r.getOption().getId().equals(optionId));
    }


    /**
     * Builds the list of Raison elements (facts) for a given offer.
     *
     * @param price    offer price in EUR
     * @param quality  dataset quality score
     * @param duration offer duration in months, or the string {@code "unlimited"}
     * @return list of elements ready to be sent to the Raison API
     */
    private List<RaisonElement> buildElements(double price, double quality, Object duration) {
        List<RaisonElement> elements = new ArrayList<>();

        // get_an_offer_from_the_data_owner (no parameter)
        elements.add(new RaisonElement(ELM_GET_OFFER));

        // price — integer for Prolog arithmetic comparisons
        RaisonElement priceEl = new RaisonElement(ELM_PRICE);
        priceEl.addParameter("Price", (int) price);
        elements.add(priceEl);

        // quality — kept as double (can be decimal, e.g. 8.8)
        RaisonElement qualEl = new RaisonElement(ELM_QUALITY);
        qualEl.addParameter("Quality", quality);
        elements.add(qualEl);

        // Raison's Prolog engine defaults to "unlimited" when no duration is sent,
        // which breaks arithmetic rules. We always send a numeric value:
        // "unlimited" is mapped to 23 (treated as "long" by Raison, the closest category).
        Object durationToSend = "unlimited".equals(duration) ? 23 : duration;
        RaisonElement durEl = new RaisonElement(ELM_DURATION);
        durEl.addParameter("Duration", durationToSend);
        elements.add(durEl);

        return elements;
    }

    /** Returns the four options submitted to Raison for evaluation. */
    private List<RaisonOption> buildOptions() {
        List<RaisonOption> options = new ArrayList<>();
        options.add(new RaisonOption(OPT_NEG_DURATION));
        options.add(new RaisonOption(OPT_NEG_PRICE));
        options.add(new RaisonOption(OPT_REJECT));
        options.add(new RaisonOption(OPT_ACCEPT));
        return options;
    }

    private void printRaisonResults(List<RaisonResult> results) {
        System.out.println("[DataBroker] Raison results:");
        for (RaisonResult r : results) {
            System.out.printf("  [%s] %s%s%n",
                    r.isSolution() ? "SOLUTION" : "      ",
                    r.getOption().getLabel(),
                    r.isSolution() && !r.getExplanation().isEmpty()
                            ? " -- " + r.getExplanation().get(0) : "");
        }
    }
}
