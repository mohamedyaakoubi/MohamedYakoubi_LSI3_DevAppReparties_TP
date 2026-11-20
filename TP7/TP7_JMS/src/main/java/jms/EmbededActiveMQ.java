package jms;

import org.apache.activemq.broker.BrokerService;

public class EmbededActiveMQ {

    public static void main(String[] args) {
        try {
            // a) l'objet BrokerService represente le broker ActiveMQ
            BrokerService broker = new BrokerService();

            // pas de stockage sur disque (KahaDB n'est pas dans le pom.xml) : les messages sont non persistants
            broker.setPersistent(false);

            // b) connecteur TCP : ecoute sur toutes les interfaces, port 61616
            broker.addConnector("tcp://0.0.0.0:61616");

            // c) demarrer le broker
            broker.start();
            System.out.println("Broker ActiveMQ demarre sur tcp://0.0.0.0:61616");

            // garder le programme en vie : sans stockage sur disque, aucun thread ne le fait a la place du broker
            broker.waitUntilStopped();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
