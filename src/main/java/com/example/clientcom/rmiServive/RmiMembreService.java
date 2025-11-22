package com.example.clientcom.rmiServive;

import rmi.IRmiMembreService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiMembreService {
    private static RmiMembreService singleton = null;
    private IRmiMembreService rmiMembreService;

    private RmiMembreService(){
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 51000);
            rmiMembreService = (IRmiMembreService) registry.lookup("RmiMembreService");

        } catch (RemoteException | NotBoundException e) {
            e.printStackTrace();
        }
    }

    public static RmiMembreService getInstance(){
        if(singleton == null){
            singleton = new RmiMembreService();
        }
        return singleton;
    }

    public IRmiMembreService getRmiMembreService() {
        return rmiMembreService;
    }
}
