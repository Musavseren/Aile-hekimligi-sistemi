package app.ui;
import app.model.*;import app.service.*;import javax.swing.*;import java.awt.*;import java.time.LocalDate;
public class MainFrame extends JFrame{
 private final HealthCenterService center=new HealthCenterService();private final PharmacyService pharmacy=new PharmacyService(center);private final ChronicCareService chronic=new ChronicCareService();private final JTextArea output=new JTextArea(18,65);
 public MainFrame(){super("Aile Hekimliği - Dijital Reçete ve Takip Sistemi");setDefaultCloseOperation(EXIT_ON_CLOSE);setLayout(new BorderLayout(8,8));output.setEditable(false);add(new JScrollPane(output),BorderLayout.CENTER);JPanel p=new JPanel(new GridLayout(2,3,6,6));button(p,"Demo verisi yükle",this::loadDemo);button(p,"Reçete oluştur",this::createPrescription);button(p,"Eczaneye kabul",this::accept);button(p,"Sıradaki ilacı teslim et",this::deliver);button(p,"Kronik takip ekle",this::addFollowUp);button(p,"Sonraki takip görevi",this::nextFollowUp);add(p,BorderLayout.NORTH);pack();setLocationRelativeTo(null);log("Başlamak için Demo verisi yükle seçeneğine basın.");}
 private void button(JPanel p,String name,Runnable r){JButton b=new JButton(name);b.addActionListener(e->{try{r.run();}catch(Exception x){JOptionPane.showMessageDialog(this,x.getMessage());}});p.add(b);}
 private void loadDemo(){center.addPatient(new Patient("1001","Deneme Hasta","05000000000",true));center.addPharmacy(new Pharmacy("E01","Merkez Eczanesi","Merkez"));log("Demo hasta ve eczane eklendi. Hasta no: 1001");}
 private void createPrescription(){String m=JOptionPane.showInputDialog(this,"Örnek ilaç adı:");if(m==null||m.isBlank())return;String d=JOptionPane.showInputDialog(this,"Örnek doz bilgisi:");if(d==null)return;String code="REC"+(System.currentTimeMillis()%1000000);log("Oluşturuldu: "+center.createPrescription(code,"1001",m,d));}
 private void accept(){String c=JOptionPane.showInputDialog(this,"Reçete kodu:");if(c!=null)log("Eczaneye kabul: "+pharmacy.acceptPrescription(c));}
 private void deliver(){Prescription p=pharmacy.deliverNext();log(p==null?"Eczane kuyruğu boş.":"Teslim edildi: "+p);}
 private void addFollowUp(){chronic.schedule("1001","Rutin kronik hasta kontrolü",3,LocalDate.now().plusDays(30));log("1001 için 30 gün sonrasına takip görevi eklendi.");}
 private void nextFollowUp(){FollowUpTask t=chronic.nextTask();log(t==null?"Bekleyen takip yok.":"Takip: "+t);}private void log(String s){output.append(s+"\n");}
}
