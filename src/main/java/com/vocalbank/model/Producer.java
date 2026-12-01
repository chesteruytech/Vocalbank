package com.vocalbank.model;

public class Producer {
    private int producerid;
    private String name;
    private String alias;
    private String country;
    private int debutyear;
    private boolean isactive;

    public Producer() {}

    public Producer(int producerid, String name, String alias, String country, int debutyear, boolean isactive) {
        this.producerid = producerid;
        this.name = name;
        this.alias = alias;
        this.country = country;
        this.debutyear = debutyear;
        this.isactive = isactive;
    }

    public int getProducerid() { return producerid; }
    public void setProducerid(int producerid) { this.producerid = producerid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public int getDebutyear() { return debutyear; }
    public void setDebutyear(int debutyear) { this.debutyear = debutyear; }

    public boolean isIsactive() { return isactive; }
    public void setIsactive(boolean isactive) { this.isactive = isactive; }

    @Override
    public String toString() {
        return name + " (ID: " + producerid + ")";
    }
}
