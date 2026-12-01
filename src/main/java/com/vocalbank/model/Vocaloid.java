package com.vocalbank.model;

import java.sql.Date;

public class Vocaloid {
    private int vocaloid;
    private String name;
    private String company;
    private String language;
    private Date releasedate;
    private String gender;

    public Vocaloid() {}

    public Vocaloid(int vocaloid, String name, String company, String language, Date releasedate, String gender) {
        this.vocaloid = vocaloid;
        this.name = name;
        this.company = company;
        this.language = language;
        this.releasedate = releasedate;
        this.gender = gender;
    }

    public int getVocaloid() { return vocaloid; }
    public void setVocaloid(int vocaloid) { this.vocaloid = vocaloid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public Date getReleasedate() { return releasedate; }
    public void setReleasedate(Date releasedate) { this.releasedate = releasedate; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    @Override
    public String toString() {
        return name + " (ID: " + vocaloid + ")";
    }
}
