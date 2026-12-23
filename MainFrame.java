package app.ui;

import app.model.FollowUpTask;
import app.model.Patient;
import app.model.Pharmacy;
import app.model.Prescription;
import app.service.ChronicCareService;
import app.service.HealthCenterService;
import app.service.PharmacyService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainFrame extends JFrame {
    private final HealthCenterService center = new HealthCenterService();
    private final PharmacyService pharmacy = new PharmacyService(center);
    private final ChronicCareService chronic = new ChronicCareService();
    private final JTextArea output = new JTextArea(18, 70);
    private int nextCode = 1;

    public MainFrame() {
        super("Aile Hekimliği - Dijital Reçete ve Takip Sistemi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel buttons = new JPanel(new GridLayout(0, 3, 6, 6));
        addButton(buttons, "Demo verisi yükle", this::loadDemo);
        addButton(buttons, "Hasta ekle", this::addPatient);
        addButton(buttons, "Reçete oluştur", this::createPrescription);
        addButton(buttons, "Eczaneye kabul", this::acceptPrescription);
        addButton(buttons, "Sıradaki ilacı teslim et", this::deliverNext);
        addButton(buttons, "Reçete geçmişi", this::showHistory);
        addButton(buttons, "Kronik takip ekle", this::addFollowUp);
        addButton(buttons, "Sonraki takip görevi", this::showNextFollowUp);
        addButton(buttons, "Takibi tamamla", this::completeFollowUp);
        add(buttons, BorderLayout.NORTH);

        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        log("Başlamak için \"Demo verisi yükle\" düğmesine basın.");
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                showError(ex.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
                showError("Beklenmeyen hata: " + ex);
            }
        });
        panel.add(button);
    }

    private void loadDemo() {
        if (center.findPatient("1001") != null) {
            log("Demo verisi zaten yüklü.");
            return;
        }
        center.addPatient(new Patient("1001", "Deneme Hasta", "05000000000", true));
        center.addPharmacy(new Pharmacy("E01", "Merkez Eczanesi", "Merkez"));
        log("Demo hasta ve eczane eklendi. Hasta no: 1001");
    }

    private void addPatient() {
        String id = ask("Hasta no (sahte veri):", "");
        if (id == null) return;
        if (center.findPatient(id) != null) {
            throw new IllegalArgumentException("Bu hasta no zaten kayıtlı.");
        }
        String name = ask("Ad soyad:", "");
        if (name == null) return;
        String phone = ask("Telefon:", "");
        if (phone == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Kronik hastalığı var mı?",
                "Hasta ekle", JOptionPane.YES_NO_CANCEL_OPTION);
        if (answer != JOptionPane.YES_OPTION && answer != JOptionPane.NO_OPTION) return;

        Patient patient = new Patient(id, name, phone, answer == JOptionPane.YES_OPTION);
        center.addPatient(patient);
        log("Hasta eklendi: " + patient);
    }

    private void createPrescription() {
        Patient patient = askPatient();
        if (patient == null) return;
        String medicine = ask("Örnek ilaç adı:", "");
        if (medicine == null) return;
        String dosage = ask("Örnek doz bilgisi:", "");
        if (dosage == null) return;

        Prescription prescription =
                center.createPrescription(newCode(), patient.getId(), medicine, dosage);
        log("Oluşturuldu: " + prescription + " | Doz: " + prescription.getDosage());
    }

    private String newCode() {
        String code;
        do {
            code = String.format("REC%04d", nextCode++);
        } while (center.findPrescription(code) != null);
        return code;
    }

    private void acceptPrescription() {
        String code = ask("Reçete kodu:", "");
        if (code == null) return;
        code = code.toUpperCase(java.util.Locale.ROOT);

        // Aynı reçetenin eczane kuyruğuna iki kez girmesini engeller.
        Prescription existing = center.findPrescription(code);
        if (existing != null && existing.getStatus() == Prescription.Status.AT_PHARMACY) {
            throw new IllegalStateException("Reçete zaten eczane sırasında.");
        }
        log("Eczaneye kabul: " + pharmacy.acceptPrescription(code));
    }

    private void deliverNext() {
        Prescription prescription = pharmacy.deliverNext();
        log(prescription == null ? "Eczane kuyruğu boş." : "Teslim edildi: " + prescription);
    }

    private void showHistory() {
        if (center.getPrescriptionHistory().size() == 0) {
            log("Henüz reçete yok.");
            return;
        }
        log("--- Reçete geçmişi ---\n" + center.getPrescriptionHistory().toDisplayString().trim());
    }

    private void addFollowUp() {
        Patient patient = askPatient();
        if (patient == null) return;
        if (!patient.hasChronicCondition()) {
            throw new IllegalArgumentException("Bu hasta kronik hasta olarak kayıtlı değil.");
        }
        String description = ask("Takip açıklaması:", "Rutin kronik hasta kontrolü");
        if (description == null) return;
        String priorityText = ask("Öncelik (1-5, 5 en yüksek):", "3");
        if (priorityText == null) return;
        String dateText = ask("Tarih (YYYY-AA-GG):", LocalDate.now().plusDays(30).toString());
        if (dateText == null) return;

        int priority;
        LocalDate dueDate;
        try {
            priority = Integer.parseInt(priorityText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Öncelik bir sayı olmalı.");
        }
        try {
            dueDate = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Tarih YYYY-AA-GG biçiminde olmalı.");
        }
        if (dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Takip tarihi geçmişte olamaz.");
        }
        chronic.schedule(patient.getId(), description, priority, dueDate);
        log("Takip eklendi: " + patient + " | " + dueDate + " | Öncelik " + priority);
    }

    private void showNextFollowUp() {
        FollowUpTask task = chronic.peekTask();
        log(task == null ? "Bekleyen takip yok." : "Sıradaki takip: " + task);
    }

    private void completeFollowUp() {
        FollowUpTask task = chronic.nextTask();
        log(task == null ? "Bekleyen takip yok." : "Tamamlandı: " + task);
    }

    /** Hasta numarası sorar; iptal edilirse null döner. */
    private Patient askPatient() {
        String id = ask("Hasta no:", "1001");
        if (id == null) return null;
        Patient patient = center.findPatient(id);
        if (patient == null) {
            throw new IllegalArgumentException("Hasta bulunamadı.");
        }
        return patient;
    }

    /** Boş olmayan bir değer ister; iptal edilirse null döner. */
    private String ask(String message, String initialValue) {
        String value = JOptionPane.showInputDialog(this, message, initialValue);
        if (value == null) return null;
        if (value.isBlank()) {
            throw new IllegalArgumentException("Bu alan boş bırakılamaz.");
        }
        return value.trim();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    private void log(String message) {
        output.append(message + "\n");
        output.setCaretPosition(output.getDocument().getLength());
    }
}
