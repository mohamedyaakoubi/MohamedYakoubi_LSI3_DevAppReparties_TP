package jms;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.DeliveryMode;
import javax.jms.Destination;
import javax.jms.MessageProducer;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.activemq.ActiveMQConnectionFactory;

public class JMSProducer {

    public static void main(String[] args) {
        // adresse IP du PC qui contient le broker (localhost par defaut) et nom de l'expediteur
        String host = args.length > 0 ? args[0] : "localhost";
        String expediteur = args.length > 1 ? args[1] : "Mohamed";

        try {
            // ConnectionFactory : URL du broker (protocole TCP, adresse IP, port)
            ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://" + host + ":61616");

            // Connection, puis start
            Connection connection = connectionFactory.createConnection();
            connection.start();

            // Session transactionnelle, accuse de reception AUTO_ACKNOWLEDGE
            Session session = connection.createSession(true, Session.AUTO_ACKNOWLEDGE);

            // Destination : un Topic
            Destination destination = session.createTopic("DTopic");

            // MessageProducer, messages non persistants
            MessageProducer producer = session.createProducer(destination);
            producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);

            // Le message
            TextMessage message = session.createTextMessage("Hello World! From: " + expediteur);

            // Envoi, puis commit (la session est transactionnelle : l'envoi n'est effectif qu'apres commit)
            producer.send(message);
            session.commit();
            System.out.println("Message envoye : " + message.getText());

            // Fermer la session puis la connexion
            session.close();
            connection.close();
        } catch (Exception e) {
            System.out.println("Caught: " + e);
            e.printStackTrace();
        }
    }
}
