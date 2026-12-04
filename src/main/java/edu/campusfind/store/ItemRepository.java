package edu.campusfind.store;

import edu.campusfind.model.FoundItem;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public final class ItemRepository {
    public static final List<String> NSUT_LOCATIONS = List.of("Admin Block", "Academic Blocks 1–6", "Central Library", "Library Parking Area", "Student Activity Centre (SAC)", "Sports Complex", "Main Auditorium (Admin Block)", "Central Workshop", "Student Canteens (1–4)", "Amul Booth", "Hostels", "Shopping Complex", "Medical Facility / Dispensary", "Main Gate", "Playing Fields", "Other NSUT campus location");
    private final Path file = Paths.get(System.getProperty("user.home"), ".campusfind", "items.dat");
    private final List<FoundItem> items = new ArrayList<>();
    public ItemRepository() { load(); if(items.isEmpty()){items.addAll(samples());save();} }
    public synchronized List<FoundItem> all(){return new ArrayList<>(items);}
    public synchronized void add(FoundItem i){items.add(0,i);save();}
    public synchronized void update(FoundItem u){for(int n=0;n<items.size();n++)if(items.get(n).getId().equals(u.getId())){items.set(n,u);save();return;}}
    private void load(){if(!Files.exists(file))return;try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(file))){Object x=in.readObject();if(x instanceof List<?> l)for(Object o:l)if(o instanceof FoundItem i)items.add(i);}catch(IOException|ClassNotFoundException e){System.err.println("Could not load CampusFind data: "+e.getMessage());}}
    private void save(){try{Files.createDirectories(file.getParent());try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(file))){out.writeObject(items);}}catch(IOException e){throw new IllegalStateException("Could not save listings",e);}}
    private List<FoundItem> samples(){LocalDate d=LocalDate.now();return new ArrayList<>(List.of(
        new FoundItem("Blue Hydro Flask","Accessories","Central Library · Reading Room",d.minusDays(1),"Matte blue bottle with a little mountain sticker.","library@nsut.ac.in","Unclaimed"),
        new FoundItem("Wireless Earbuds Case","Electronics","Student Activity Centre (SAC)",d.minusDays(2),"White charging case, earbuds not inside.","sac@nsut.ac.in","Unclaimed"),
        new FoundItem("Signals & Systems Notebook","Books & notes","Academic Blocks 1–6 · Classroom",d.minusDays(3),"Spiral notebook with initials on the inside cover.","owner@example.com","Unclaimed"),
        new FoundItem("Campus ID Card","Other","Main Gate",d.minusDays(1),"Found near the main gate. Please verify the name to collect.","security@nsut.ac.in","Unclaimed"),
        new FoundItem("Black Umbrella","Accessories","Main Auditorium (Admin Block)",d.minusDays(5),"Compact umbrella with a wooden handle.","lostfound@nsut.ac.in","Claimed")
    ));}
}
