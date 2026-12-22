public class Transaction
{
    private String patientID;          // patient who received the medicine
    private String medCode;            // code of the medicine dispensed
    private int dispensedQuantity;     // number of boxes dispensed
    private String dispensedDate;      // date of dispensing

    // default constructor
    public Transaction()
    {
    }

    // constructor 
    public Transaction(String patientID, String medCode,
                       int dispensedQuantity, String dispensedDate)
    {
        this.patientID = patientID;
        this.medCode = medCode;
        this.dispensedQuantity = dispensedQuantity;
        this.dispensedDate = dispensedDate;
    }

    // accessor method
    public String getPatientID()        { return patientID; }
    public String getMedCode()          { return medCode; }
    public int getDispensedQuantity()   { return dispensedQuantity; }
    public String getDispensedDate()    { return dispensedDate; }

    // mutator method
    public void setPatientID(String patientID)
    {
        this.patientID = patientID;
    }

    public void setMedCode(String medCode)
    {
        this.medCode = medCode;
    }

    public void setDispensedQuantity(int dispensedQuantity)
    {
        this.dispensedQuantity = dispensedQuantity;
    }

    public void setDispensedDate(String dispensedDate)
    {
        this.dispensedDate = dispensedDate;
    }

    public String toString()
    {
        return String.format("%-10s %-6s %8d   %s",
                patientID, medCode, dispensedQuantity, dispensedDate);
    }

    public String toFileString()
    {
        return patientID + "," + medCode + "," + dispensedQuantity + "," + dispensedDate;
    }
}
