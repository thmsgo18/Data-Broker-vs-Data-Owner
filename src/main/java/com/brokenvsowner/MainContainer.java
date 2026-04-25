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

        // ── Configuration de la négociation ────────────────────────────
        NegotiationConfig.MAX_ROUNDS                  = 5;     // rounds max
        NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT = 0.10; // 10% par round
        NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE = 1500.0; // budget max du DataBroker

        // ── Affichage des datasets disponibles ─────────────────────────
        DatasetDatabase.printAll();
        System.out.println();

        // ── Démarrage de la plateforme JADE ────────────────────────────
        Runtime rt = Runtime.instance();
        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.MAIN_HOST, "localhost");
        profile.setParameter(Profile.GUI, "true");

        AgentContainer mainContainer = rt.createMainContainer(profile);

        try {
            // DataOwner — args[0] = index du dataset (-1 ou absent = aléatoire)
            // Exemple : new Object[]{2} pour forcer le dataset d'index 2
            AgentController dataOwner = mainContainer.createNewAgent(
                    "DataOwner",
                    "com.brokenvsowner.agents.DataOwnerAgent",
                    new Object[]{}  // ← laisser vide pour sélection aléatoire
            );

            // DataBroker — args[0] = prix maximum de négociation
            AgentController dataBroker = mainContainer.createNewAgent(
                    "DataBroker",
                    "com.brokenvsowner.agents.DataBrokerAgent",
                    new Object[]{NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE}
            );

            dataBroker.start();
            dataOwner.start();

            System.out.println("Plateforme JADE démarrée. Négociation en cours...\n");

        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}
