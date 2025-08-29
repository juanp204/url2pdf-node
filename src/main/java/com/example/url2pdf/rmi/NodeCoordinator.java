package com.example.url2pdf.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

import com.example.url2pdf.Dto; 


public interface NodeCoordinator extends Remote {
    List<Dto.Task> fetchTasks(String nodeId, int capacity, int want) throws RemoteException;
    void renewLease(String nodeId, List<java.util.UUID> itemIds) throws RemoteException;
    void markProcessing(String nodeId, java.util.UUID itemId) throws RemoteException;
    void submitResults(String nodeId, List<Dto.Result> results) throws RemoteException;
}