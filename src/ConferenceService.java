import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ConferenceService extends Remote {
    void registerConferee(Conferee conferee) throws RemoteException;

    String getAllConfereesXML() throws RemoteException;
}