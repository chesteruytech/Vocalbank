package com.vocalbank.model;

import java.sql.Date;

public class Concert {
    private int concertid;
    private String name;
    private Date date;
    private String description;
    private String leg;
    private String city;
    private String venue;

    public Concert() {}

    public Concert(int concertid, String name, Date date, String description, String leg, String city, String venue) {
        this.concertid = concertid;
        this.name = name;
        this.date = date;
        this.description = description;
        this.leg = leg;
        this.city = city;
        this.venue = venue;
    }

    public int getConcertid() { return concertid; }
    public void setConcertid(int concertid) { this.concertid = concertid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLeg() { return leg; }
    public void setLeg(String leg) { this.leg = leg; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    @Override
    public String toString() {
        return name + " [" + city + " - " + date + "]";
    }
}
