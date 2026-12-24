package app.model;
public class Patient {
 private final String id, fullName, phone; private final boolean chronic;
 public Patient(String id,String fullName,String phone,boolean chronic){this.id=id;this.fullName=fullName;this.phone=phone;this.chronic=chronic;}
 public String getId(){return id;} public String getFullName(){return fullName;} public String getPhone(){return phone;} public boolean hasChronicCondition(){return chronic;}
 @Override public String toString(){return id+" - "+fullName;}
}
