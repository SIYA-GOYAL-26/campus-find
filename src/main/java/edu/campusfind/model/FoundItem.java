package edu.campusfind.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public final class FoundItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, name, category, location, description, contact, status;
    private final LocalDate dateFound;
    public FoundItem(String name, String category, String location, LocalDate dateFound, String description, String contact, String status) {
        this(UUID.randomUUID().toString(), name, category, location, dateFound, description, contact, status);
    }
    private FoundItem(String id, String name, String category, String location, LocalDate dateFound, String description, String contact, String status) {
        this.id=id; this.name=name; this.category=category; this.location=location; this.dateFound=dateFound; this.description=description; this.contact=contact; this.status=status;
    }
    public FoundItem withStatus(String s) { return new FoundItem(id,name,category,location,dateFound,description,contact,s); }
    public String getId(){return id;} public String getName(){return name;} public String getCategory(){return category;} public String getLocation(){return location;} public LocalDate getDateFound(){return dateFound;} public String getDescription(){return description;} public String getContact(){return contact;} public String getStatus(){return status;}
}
