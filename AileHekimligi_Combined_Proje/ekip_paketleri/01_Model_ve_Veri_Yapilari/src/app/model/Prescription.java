package app.model;
import java.time.LocalDate;
public class Prescription {
 public enum Status { CREATED, AT_PHARMACY, PARTIALLY_DELIVERED, DELIVERED }
 private final String code,patientId,medicine,dosage; private final LocalDate createdAt; private Status status;
 public Prescription(String code,String patientId,String medicine,String dosage){this.code=code;this.patientId=patientId;this.medicine=medicine;this.dosage=dosage;createdAt=LocalDate.now();status=Status.CREATED;}
 public String getCode(){return code;} public String getPatientId(){return patientId;} public String getMedicine(){return medicine;} public String getDosage(){return dosage;} public LocalDate getCreatedAt(){return createdAt;} public Status getStatus(){return status;} public void setStatus(Status s){status=s;}
 @Override public String toString(){return code+" | Hasta: "+patientId+" | "+medicine+" | "+status;}
}
