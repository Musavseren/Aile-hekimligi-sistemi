package app.model;
public class Pharmacy { private final String id,name,district; public Pharmacy(String id,String name,String district){this.id=id;this.name=name;this.district=district;} public String getId(){return id;} public String getName(){return name;} public String getDistrict(){return district;} @Override public String toString(){return name+" ("+district+")";} }
