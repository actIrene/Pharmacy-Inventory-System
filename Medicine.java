public class Medicine
{
    private String medCode;        // unique medicine code example: M001
    private String medName;        // medicine name
    private String medCategory;    // category example: Antibiotic
    private int medQuantity;       // available quantity (boxes)
    private int medExpMonths;      // remaining months before the batch expires

    // default constructor
    public Medicine()
    {
    }

    // constructor with all attributes
    public Medicine(String medCode, String medName, String medCategory,
                    int medQuantity, int medExpMonths)
    {
        this.medCode = medCode;
        this.medName = medName;
        this.medCategory = medCategory;
        this.medQuantity = medQuantity;
        this.medExpMonths = medExpMonths;
    }

    // accessor method
    public String getMedCode()      { return medCode; }
    public String getMedName()      { return medName; }
    public String getMedCategory()  { return medCategory; }
    public int getMedQuantity()     { return medQuantity; }
    public int getMedExpMonths()    { return medExpMonths; }

    // mutator method
    public void setMedCode(String medCode)           { this.medCode = medCode; }
    public void setMedName(String medName)           { this.medName = medName; }
    public void setMedCategory(String medCategory)   { this.medCategory = medCategory; }
    public void setMedQuantity(int medQuantity)      { this.medQuantity = medQuantity; }
    public void setMedExpMonths(int medExpMonths)    { this.medExpMonths = medExpMonths; }

    public boolean reduceStock(int qty)
    {
        if (qty <= 0 || qty > medQuantity)
        return false;

        medQuantity = medQuantity - qty;
        return true;
    }

    public void addStock(int qty)
    {
        if (qty > 0)
            medQuantity = medQuantity + qty;
    }

    public boolean isExpired()
    {
        return (medExpMonths <= 0);
    }

    public String toString()
    {
        return String.format("%-6s %-18s %-15s %8d %10d",
                medCode, medName, medCategory, medQuantity, medExpMonths);
    }

    public String toFileString()
    {
        return medCode + "," + medName + "," + medCategory + "," +
               medQuantity + "," + medExpMonths;
    }
}
