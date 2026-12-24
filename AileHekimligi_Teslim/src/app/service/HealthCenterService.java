package app.service;

import app.ds.CustomHashMap;
import app.ds.CustomLinkedList;
import app.model.Patient;
import app.model.Pharmacy;
import app.model.Prescription;

public class HealthCenterService {
    private final CustomHashMap<String, Patient> patients = new CustomHashMap<>();
    private final CustomHashMap<String, Pharmacy> pharmacies = new CustomHashMap<>();
    private final CustomHashMap<String, Prescription> prescriptions = new CustomHashMap<>();
    private final CustomLinkedList<Prescription> history = new CustomLinkedList<>();

    public void addPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Hasta bilgisi eksik.");
        }
        patients.put(requiredText(patient.getId(), "Hasta numarası"), patient);
    }

    public Patient findPatient(String id) {
        return id == null ? null : patients.get(id.trim());
    }

    public void addPharmacy(Pharmacy pharmacy) {
        if (pharmacy == null) {
            throw new IllegalArgumentException("Eczane bilgisi eksik.");
        }
        pharmacies.put(requiredText(pharmacy.getId(), "Eczane kodu"), pharmacy);
    }

    public Pharmacy findPharmacy(String id) {
        return id == null ? null : pharmacies.get(id.trim());
    }

    public Prescription createPrescription(String code, String patientId, String medicine, String dosage) {
        code = requiredText(code, "Reçete kodu");
        patientId = requiredText(patientId, "Hasta numarası");
        medicine = requiredText(medicine, "İlaç adı");
        dosage = requiredText(dosage, "Doz bilgisi");

        if (findPatient(patientId) == null) {
            throw new IllegalArgumentException("Hasta bulunamadı.");
        }
        if (findPrescription(code) != null) {
            throw new IllegalArgumentException("Reçete kodu zaten kullanılıyor.");
        }

        // Aynı nesneyi saklayarak teslim durumunu geçmişte de güncel tutarız.
        Prescription prescription = new Prescription(code, patientId, medicine, dosage);
        prescriptions.put(code, prescription);
        history.add(prescription);
        return prescription;
    }

    public Prescription findPrescription(String code) {
        return code == null ? null : prescriptions.get(code.trim());
    }

    public CustomLinkedList<Prescription> getPrescriptionHistory() {
        return history;
    }

    private static String requiredText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " boş olamaz.");
        }
        return value.trim();
    }

    public void forEachPatient(java.util.function.Consumer<Patient> visitor) {
        patients.forEachValue(visitor);
    }
}
