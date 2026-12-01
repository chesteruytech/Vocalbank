package com.vocalbank.model;

public class SetlistItem {
    private int concertid;
    private String concertName;
    private int songid;
    private String songTitle;
    private String set;
    private int track;

    public SetlistItem() {}

    public int getConcertid() { return concertid; }
    public void setConcertid(int concertid) { this.concertid = concertid; }

    public String getConcertName() { return concertName; }
    public void setConcertName(String concertName) { this.concertName = concertName; }

    public int getSongid() { return songid; }
    public void setSongid(int songid) { this.songid = songid; }

    public String getSongTitle() { return songTitle; }
    public void setSongTitle(String songTitle) { this.songTitle = songTitle; }

    public String getSet() { return set; }
    public void setSet(String set) { this.set = set; }

    public int getTrack() { return track; }
    public void setTrack(int track) { this.track = track; }
}
