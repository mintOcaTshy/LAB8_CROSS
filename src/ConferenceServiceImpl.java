import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ConferenceServiceImpl extends UnicastRemoteObject implements ConferenceService {
    private List<Conferee> conferees;

    public ConferenceServiceImpl() throws RemoteException {
        super();
        this.conferees = new ArrayList<>();
    }

    @Override
    public synchronized void registerConferee(Conferee conferee) throws RemoteException {
        conferees.add(conferee);
        System.out.println("Зареєстровано нового учасника: " + conferee.getFamilyName());
    }

    @Override
    public synchronized String getAllConfereesXML() throws RemoteException {
        try {
            return XMLUtility.documentToString(XMLUtility.createDOM(conferees));
        } catch (Exception e) {
            throw new RemoteException("Помилка генерації XML", e);
        }
    }

    public synchronized List<Conferee> getConfereesList() {
        return conferees;
    }

    public synchronized void setConfereesList(List<Conferee> list) {
        this.conferees = list;
    }
}