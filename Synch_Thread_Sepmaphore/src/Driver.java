

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Kerly Titus
 */
public class Driver {

    /**
     * main class
     * @param args the command line arguments
     */
    public static void main(String[] args) {

        /* Activate the network */
        Network objNetwork = new Network();
        objNetwork.start();

        //Create 2 server threads (Thread1 and Thread2) */
        Server objServer1 = new Server("Thread1");  /* First server thread  */
        objServer1.start();
        Server objServer2 = new Server("Thread2");  /* Second server thread */
        objServer2.start();

        Client objClient1 = new Client("sending");      /* Start the sending client thread */
        objClient1.start();
        Client objClient2 = new Client("receiving");    /* Start the receiving client thread */
        objClient2.start();

    }

}
