package app.service;
import app.ds.*;import app.model.*;
public class HealthCenterService{
 private final CustomHashMap<String,Patient> patients=new CustomHashMap<>();private final CustomHashMap<String,Prescription> prescriptions=new CustomHashMap<>();private final CustomLinkedList<Prescription> history=new CustomLinkedList<>();private final CustomHashMap<String,Pharmacy> pharmacies=new CustomHashMap<>();
 public void addPatient(Patient p){patients.put(p.getId(),p);}public Patient findPatient(String id){return patients.get(id);}public void addPharmacy(Pharmacy p){pharmacies.put(p.getId(),p);}public Pharmacy findPharmacy(String id){return pharmacies.get(id);}
 public Prescription createPrescription(String code,String patientId,String medicine,String dosage){if(findPatient(patientId)==null)throw new IllegalArgumentException("Hasta bulunamadı.");if(findPrescription(code)!=null)throw new IllegalArgumentException("Reçete kodu zaten kullanılıyor.");Prescription p=new Prescription(code,patientId,medicine,dosage);prescriptions.put(code,p);history.add(p);return p;}
 public Prescription findPrescription(String code){return prescriptions.get(code);}public CustomLinkedList<Prescription> getPrescriptionHistory(){return history;}
}
