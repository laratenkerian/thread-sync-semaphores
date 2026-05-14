
import java.util.Scanner;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.InputMismatchException;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/** Client class
 *
 * @author Kerly Titus
 */

public class Client extends Thread {

    private static int numberOfTransactions;   		/* Number of transactions to process */
    private static int maxNbTransactions;      		/* Maximum number of transactions */
    private static Transactions [] transaction; 	        /* Transactions to be processed */
    private String clientOperation;    			/* sending or receiving */

    /** Constructor method of Client class*/
    Client(String operation)
    {
        if (operation.equals("sending"))
        {
            System.out.println("\n Initializing client sending application ...");
            numberOfTransactions = 0;
            maxNbTransactions = 100;
            transaction = new Transactions[maxNbTransactions];
            clientOperation = operation;
            System.out.println("\n Initializing the transactions ... ");
            readTransactions();
            System.out.println("\n Connecting client to network ...");
            String cip = Network.getClientIP();
            if (!(Network.connect(cip)))
            {   System.out.println("\n Terminating client application, network unavailable");
                System.exit(0);
            }
        }
        else
        if (operation.equals("receiving"))
        {
            System.out.println("\n Initializing client receiving application ...");
            clientOperation = operation;
        }
    }

    /**
     * Accessor method of Client class*/
    public int getNumberOfTransactions()
    {
        return numberOfTransactions;
    }

    /**
     * Mutator method of Client class*/
    public void setNumberOfTransactions(int nbOfTrans)
    {
        numberOfTransactions = nbOfTrans;
    }

    /**
     * Accessor method of Client class*/
    public String getClientOperation()
    {
        return clientOperation;
    }

    /**
     * Mutator method of Client class*/
    public void setClientOperation(String operation)
    {
        clientOperation = operation;
    }




    /**
     * Reading of the transactions from an input file */
    public void readTransactions()
    {
        Scanner inputStream = null;     	/* Transactions input file stream */
        int i = 0;                      		/* Index of transactions array */

        try
        {
            inputStream = new Scanner(new FileInputStream("transaction2.txt"));
        }
        catch(FileNotFoundException e)
        {
            System.out.println("File transaction.txt was not found");
            System.out.println("or could not be opened.");
            System.exit(0);
        }
        while (inputStream.hasNextLine( ))
        {
            try
            {   transaction[i] = new Transactions();
                transaction[i].setAccountNumber(inputStream.next());            /* Read account number */
                transaction[i].setOperationType(inputStream.next());            /* Read transaction type */
                transaction[i].setTransactionAmount(inputStream.nextDouble());  /* Read transaction amount */
                transaction[i].setTransactionStatus("pending");                 /* Set current transaction status */
                i++;
            }
            catch(InputMismatchException e)
            {
                System.out.println("Line " + i + "file transactions.txt invalid input");
                System.exit(0);
            }

        }
        setNumberOfTransactions(i);

         //
        // System.out.println("\n DEBUG : Client.readTransactions() - " + getNumberOfTransactions() + " transactions processed");

        inputStream.close( );

    }




    /** Sending the transactions to the server*/
    public void sendTransactions()
    {
        /* index of transaction array */
        int i = 0;

        while (i < getNumberOfTransactions())
        {

            while (Network.getInBufferStatus().equals("full"))
            {
                /* Yield the cpu if the network input buffer is full */
                Thread.yield();
            }

            /* Set current transaction status */
            transaction[i].setTransactionStatus("sent");

            //System.out.println("\n DEBUG : Client.sendTransactions() - sending transaction on account " + transaction[i].getAccountNumber());

            /* Transmit current transaction */
            Network.send(transaction[i]);
            i++;
        }

    }



    /**
     * Receiving the completed transactions from the server */
    public void receiveTransactions(Transactions transact)
    {
        /* Index of transaction array */
        int i = 0;

        while (i < getNumberOfTransactions())
        {
            while (Network.getOutBufferStatus().equals("empty"))
            {
                /* Yield the cpu if the network output buffer is full */
                Thread.yield();

            }

            /* Receive updated transaction from the network buffer */
            Network.receive(transact);

            //System.out.println("\n DEBUG : Client.receiveTransactions() - receiving updated transaction on account " + transact.getAccountNumber());

            System.out.println(transact);
            i++;
        }
    }



    /**
     * Create a String representation based on the Client Object*/
    public String toString()
    {
        return ("\n client IP " + Network.getClientIP() + " Connection status" + Network.getClientConnectionStatus() + "Number of transactions " + getNumberOfTransactions());
    }


    /** Code for the run method */
    public void run()
    {
        Transactions transact = new Transactions();
        long sendClientStartTime, sendClientEndTime, receiveClientStartTime, receiveClientEndTime;

        if(clientOperation.equals("sending")) {

            sendClientStartTime = System.currentTimeMillis();
            sendTransactions();
            sendClientEndTime = System.currentTimeMillis();
            System.out.println("\n Terminating client receiving thread -  Running time "+ (sendClientStartTime - sendClientEndTime) + " milliseconds");

        }else if(clientOperation.equals("receiving")) {

            receiveClientStartTime = System.currentTimeMillis();
            receiveTransactions(transact);
            receiveClientEndTime = System.currentTimeMillis();
            System.out.println("\n Terminating client receiving thread -  Running time "+ (receiveClientEndTime - receiveClientStartTime) + " milliseconds");
            Network.disconnect(Network.getClientIP());
        }else {
            System.exit(0);
        }




    }

}

