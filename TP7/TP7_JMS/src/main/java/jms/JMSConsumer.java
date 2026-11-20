package jms;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.Destination;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageConsumer;
import javax.jms.MessageListener;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.activemq.ActiveMQConnectionFactory;

public class JMSConsumer {

    public static void main(String[] args) throws Exception {
        // ConnectionFactory : URL du broker
        ConnectionFactory connectionFactory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        // Connection
        Connection connection = connectionFactory.createConnection();

        // Session
        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        // Destination : le meme Topic que le producteur
        Destination destination = session.createTopic("DTopic");

        // MessageConsumer
        MessageConsumer consumer = session.createConsumer(destination);

        // Demarrer la connexion : sans start(), aucun message n'est delivre
        connection.start();
        System.out.println("Consommateur pret, en attente de messages sur le topic DTopic...");

        // JMS Listener : reception asynchrone, onMessage est appelee a chaque message
        consumer.setMessageListener(new MessageListener() {
            @Override
            public void onMessage(Message message) {
                try {
                    if (message instanceof TextMessage) {
                        TextMessage textMessage = (TextMessage) message;
                        System.out.println("Received: " + textMessage.getText());
                    } else {
                        System.out.println("Received: " + message);
                    }
                } catch (JMSException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
