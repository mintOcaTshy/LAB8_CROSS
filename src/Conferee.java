import java.io.Serializable;

public class Conferee implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String familyName;
    private String placeOfWork;
    private String reportTitle;
    private String email;

    public Conferee() {}

    public Conferee(String name, String familyName, String placeOfWork, String reportTitle, String email) {
        this.name = name;
        this.familyName = familyName;
        this.placeOfWork = placeOfWork;
        this.reportTitle = reportTitle;
        this.email = email;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }

    public String getPlaceOfWork() { return placeOfWork; }
    public void setPlaceOfWork(String placeOfWork) { this.placeOfWork = placeOfWork; }

    public String getReportTitle() { return reportTitle; }
    public void setReportTitle(String reportTitle) { this.reportTitle = reportTitle; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}