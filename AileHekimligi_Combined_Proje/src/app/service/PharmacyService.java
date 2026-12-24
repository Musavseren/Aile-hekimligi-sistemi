package app.service;
import app.ds.CustomQueue;import app.model.Prescription;
public class PharmacyService{
 private final HealthCenterService center;private final CustomQueue<Prescription> waiting=new CustomQueue<>();public PharmacyService(HealthCenterService c){center=c;}
 public Prescription acceptPrescription(String code){Prescription p=center.findPrescription(code);if(p==null)throw new IllegalArgumentException("Reçete kodu bulunamadı.");if(p.getStatus()==Prescription.Status.DELIVERED)throw new IllegalStateException("Reçete zaten teslim edilmiş.");p.setStatus(Prescription.Status.AT_PHARMACY);waiting.enqueue(p);return p;}
 public Prescription deliverNext(){Prescription p=waiting.dequeue();if(p!=null)p.setStatus(Prescription.Status.DELIVERED);return p;}
}
