package com.vocalbank.model;

import java.sql.Date;
import java.sql.Time;

public class Song {
    private int songid;
    private int vocaloid;
    private String vocaloidName;
    private int producerid;
    private String producerName;
    private String title;
    private Date releasedate;
    private String album;
    private Time length;
    private String url;

    public Song() {}

    public int getSongid() { return songid; }
    public void setSongid(int songid) { this.songid = songid; }

    public int getVocaloid() { return vocaloid; }
    public void setVocaloid(int vocaloid) { this.vocaloid = vocaloid; }

    public String getVocaloidName() { return vocaloidName; }
    public void setVocaloidName(String vocaloidName) { this.vocaloidName = vocaloidName; }

    public int getProducerid() { return producerid; }
    public void setProducerid(int producerid) { this.producerid = producerid; }

    public String getProducerName() { return producerName; }
    public void setProducerName(String producerName) { this.producerName = producerName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Date getReleasedate() { return releasedate; }
    public void setReleasedate(Date releasedate) { this.releasedate = releasedate; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public Time getLength() { return length; }
    public void setLength(Time length) { this.length = length; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    @Override
    public String toString() {
        return title + " (ID: " + songid + ")";
    }
}
