import app.ds.*;
import app.model.*;
import app.service.*;

import java.time.LocalDate;


/** Harici kütüphane gerektirmeyen kontroller. Yalnızca örnek veri kullanılır. */
public class ProjeTest {
    private static int count;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        System.out.println("OK " + (++count) + " - " + message);
    }

    private static void rejects(Runnable action, Class<? extends RuntimeException> type, String message) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            check(type.isInstance(ex), message);
            return;
        }
        throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var map = new CustomHashMap<Integer,String>();
        map.put(1, "A");
        map.put(102, "B");
        check("A".equals(map.get(1)) && "B".equals(map.get(102)), "Haritada çakışma");
        map.put(1, "C");
        check("C".equals(map.get(1)), "Aynı anahtarı güncelleme");
        check(map.remove(1) && map.get(1) == null && "B".equals(map.get(102)), "Zincirden silme");
        var center = new HealthCenterService();
        var pharmacy = new PharmacyService(center);
        rejects(() -> center.createPrescription("REC0001", "1001", "Demo", "Örnek"),
                IllegalArgumentException.class, "Kayıtsız hasta reddedilir");
        center.addPatient(new Patient("1001", "Deneme Hasta", "05000000000", true));
        center.addPharmacy(new Pharmacy("E01", "Merkez Eczanesi", "Merkez"));
        check(center.findPatient("1001").hasChronicCondition() && center.findPharmacy("E01") != null,
                "Hasta ve eczane arama");
        var a = center.createPrescription("REC0001", "1001", "Demo A", "Örnek");
        var b = center.createPrescription("REC0002", "1001", "Demo B", "Örnek");
        check(a.getStatus() == Prescription.Status.CREATED, "Yeni reçete durumu");
        rejects(() -> center.createPrescription("REC0001", "1001", "Demo", "Örnek"),
                IllegalArgumentException.class, "Tekrarlanan kod reddedilir");
        rejects(() -> center.createPrescription("REC0003", "1001", "Demo", " "),
                IllegalArgumentException.class, "Boş doz reddedilir");
        rejects(() -> pharmacy.acceptPrescription("YOK"), IllegalArgumentException.class,
                "Geçersiz reçete reddedilir");
        pharmacy.acceptPrescription("REC0002");
        check(b.getStatus() == Prescription.Status.AT_PHARMACY, "Eczane kabul durumu");
        rejects(() -> pharmacy.acceptPrescription("REC0002"), IllegalStateException.class,
                "İkinci kez kuyruğa giremez");
        pharmacy.acceptPrescription("REC0001");
        check(pharmacy.deliverNext() == b && pharmacy.deliverNext() == a, "Kabul sırasıyla teslim");
        check(pharmacy.deliverNext() == null, "Boş eczane kuyruğu");
        rejects(() -> pharmacy.acceptPrescription("REC0001"), IllegalStateException.class,
                "Teslimden sonra tekrar kabul edilemez");
        var history = center.getPrescriptionHistory();
        check(history.size() == 2 && history.get(0) == a && history.get(1) == b &&
                history.get(0).getStatus() == Prescription.Status.DELIVERED, "Geçmiş sırası ve durum");
        var chronic = new ChronicCareService();
        var date = LocalDate.now().plusDays(1);
        check(!chronic.hasTasks() && chronic.peekTask() == null && chronic.nextTask() == null,
                "Boş takip kuyruğu");
        rejects(() -> chronic.schedule("1001","A",0,date), IllegalArgumentException.class, "Alt öncelik sınırı");
        rejects(() -> chronic.schedule("1001","A",6,date), IllegalArgumentException.class, "Üst öncelik sınırı");
        chronic.schedule("1001","A",2,date);
        chronic.schedule("1001","B",5,date.plusDays(9));
        chronic.schedule("1001","C",5,date.plusDays(4));
        var first = chronic.peekTask();
        check("C".equals(first.getDescription()) && first == chronic.nextTask(), "Önizleme ve tarih sırası");
        check("B".equals(chronic.nextTask().getDescription()) && "A".equals(chronic.nextTask().getDescription())
                && !chronic.hasTasks(), "Öncelik sırası ve tamamlama");
        var queue = new CustomPriorityQueue<Integer>();
        for (int i = 50; i >= 1; i--) queue.add(i);
        for (int i = 1; i <= 50; i++) if (queue.poll() != i) throw new AssertionError("Heap");
        check(queue.isEmpty(), "Öncelik kuyruğunun kapasite artışı");
        System.out.println(count + " kontrol geçti.");
    }
}
