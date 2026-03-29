package com.ual.actividad02.xml;

public class Message {
  private final String date;
  private final String interest;
  private final String shortDescription;
  private final String longDescription;
  private final String tags;

  public Message(String date, String interest, String shortDescription, String longDescription, String tags) {
    this.date = date;
    this.interest = interest;
    this.shortDescription = shortDescription;
    this.longDescription = longDescription;
    this.tags = tags;
  }

  public String getDate() {
    return date;
  }

  public String getInterest() {
    return interest;
  }

  public String getShortDescription() {
    return shortDescription;
  }

  public String getLongDescription() {
    return longDescription;
  }

  public String getTags() {
    return tags;
  }
}

