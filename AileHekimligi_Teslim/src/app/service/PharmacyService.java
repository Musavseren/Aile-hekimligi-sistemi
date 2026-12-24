package app.service;

import app.ds.CustomQueue;
import app.model.Prescription;
import app.model.Prescription.Status;

public class PharmacyService {
    private final HealthCenterService center;
    private final CustomQueue<Prescription> waiting = new CustomQueue<>();

    public PharmacyService(HealthCenterService center) {
        if (center == null) {
            throw new IllegalArgumentException("Sağlık merkezi bilgisi eksik.");
        }
        this.center = center;
    }

    public Prescription acceptPrescription(String code) {
        Prescription prescription = center.findPrescription(code);
        if (prescription == null) {
            throw new IllegalArgumentException("Reçete kodu bulunamadı.");
        }

        // Yalnızca yeni oluşturulan reçeteler sıraya girebilir.
        Status status = prescription.getStatus();
        if (status == Status.AT_PHARMACY) {
            throw new IllegalStateException("Reçete zaten eczane kuyruğunda.");
        }
        if (status == Status.DELIVERED) {
            throw new IllegalStateException("Reçete zaten teslim edilmiş.");
        }
        if (status != Status.CREATED) {
            throw new IllegalStateException("Reçete bu durumda eczaneye kabul edilemez.");
        }

        waiting.enqueue(prescription);
        prescription.setStatus(Status.AT_PHARMACY);
        return prescription;
    }

    public Prescription deliverNext() {
        // FIFO: İlk kabul edilen reçete ilk teslim edilir.
        Prescription prescription = waiting.dequeue();
        if (prescription != null) {
            prescription.setStatus(Status.DELIVERED);
        }
        return prescription;
    }

    public void forEachWaiting(java.util.function.Consumer<Prescription> visitor) {
        waiting.forEach(visitor);
    }
}
