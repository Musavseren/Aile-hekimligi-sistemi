package app.ui;

import app.model.*;
import app.service.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.*;
import java.util.Locale;
import static app.ui.Style.*;

/** Aile hekimliği eğitim uygulaması. Ekranlar aynı üç servise bağlıdır. */
public class MainFrame extends JFrame {
    private HealthCenterService center;
    private PharmacyService pharmacy;
    private ChronicCareService chronic;
    private int nextCode;
    private static final Locale TR = new Locale("tr","TR");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd MMM yyyy",TR);
    private static final String[] TITLES = {"Genel bakış","Hastalar","Reçeteler","Eczane","Kronik takip"};
    private static final String[] SUB = {"", "Hasta kayıtlarını ara veya yeni kayıt oluştur.",
        "Reçete geçmişini ve güncel teslim durumunu incele.",
        "Merkez Eczanesi   /   İlk kabul edilen reçete önce teslim edilir.",
        "Önce yüksek öncelik, eşitlikte en erken tarih."};
    private final JPanel main = panel(new BorderLayout(0,16));
    private final Style.Button[] tabs = new Style.Button[5];
    private final JLabel notice = label("",13,true,TEAL);
    private final JLabel mode = label("",13,true,color(0x8CE6CB));
    private final JLabel[] counts = new JLabel[4];
    private final Grid patients = new Grid(new int[]{105,245,165,130},"Hasta no","Ad soyad","Telefon","Kronik");
    private final Grid history = new Grid(new int[]{110,155,128,130,110,135},"Kod","Hasta","İlaç","Doz","Tarih","Durum");
    private final Grid recent = new Grid(new int[]{125,220,175,140,165},"Kod","Hasta","İlaç","Tarih","Durum");
    private final Grid queue = new Grid(new int[]{80,128,215,180,140},"Sıra","Kod","Hasta","İlaç","Doz");
    private final Grid tasks = new Grid(new int[]{134,195,285,155},"Öncelik","Hasta","Takip açıklaması","Tarih");
    private final Grid upcoming = new Grid(new int[]{125,220,315,165},"Öncelik","Hasta","Takip açıklaması","Tarih");
    private final JTextField find = field(""), findRx = field(""), code = field("");
    private final JPanel[] pages = new JPanel[5];

    public MainFrame() {
        super("Aile Hekimliği | Reçete ve hasta takibi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());
        add(sidebar(),BorderLayout.WEST);
        main.setBorder(pad(20,24,10,24));
        add(main,BorderLayout.CENTER);
        pages[0]=dashboard();
        pages[1]=patientPage();
        pages[2]=prescriptionPage();
        pages[3]=pharmacyPage();
        pages[4]=followUpPage();
        main.add(notice,BorderLayout.SOUTH);
        start(true);
        Rectangle screen=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(994,screen.width),Math.min(650,screen.height)));
        setSize(Math.min(1240,screen.width),Math.min(830,screen.height));
        setLocationRelativeTo(null);
    }

    private Style.Button button(String title,int type,int icon,Runnable action) {
        Style.Button b=new Style.Button(title,type,icon);
        b.addActionListener(e -> runAction(action));
        return b;
    }
    private void runAction(Runnable action) {
        try { action.run(); }
        catch(IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"İşlem yapılamadı",JOptionPane.WARNING_MESSAGE);
        }
    }
    private JPanel sidebar() {
        JPanel side=new JPanel(new BorderLayout());
        side.setBackground(NAV); side.setPreferredSize(new Dimension(205,0)); side.setBorder(pad(24,14,20,14));
        JPanel top=panel(new BorderLayout(0,10));
        JLabel logo=label("Aile Hekimliği",18,true,WHITE);
        logo.setIcon(new Symbol(5,35,WHITE,color(0x10A08C)));logo.setIconTextGap(10);
        logo.setBorder(pad(0,4,0,0)); top.add(logo,BorderLayout.NORTH);
        JLabel head=label("ÇALIŞMA ALANI",11,true,color(0x90AABF));
        head.setBorder(pad(18,13,2,0));top.add(head,BorderLayout.CENTER);
        JPanel nav=panel(new GridLayout(5,1,0,5));nav.setPreferredSize(new Dimension(170,244));
        for(int i=0;i<5;i++){
            final int page=i;
            tabs[i]=button(TITLES[i],2,i,()->open(page)); nav.add(tabs[i]);
        }
        top.add(nav,BorderLayout.SOUTH);side.add(top,BorderLayout.NORTH);
        JPanel footer=panel(new BorderLayout(0,8));
        footer.add(button("Yeni oturum",2,7,this::reset),BorderLayout.NORTH);
        mode.setBorder(pad(9,13,0,0));footer.add(mode,BorderLayout.CENTER);
        JLabel note=label("<html>Eğitim simülasyonu<br>Kayıtlar geçicidir.</html>",12,false,color(0xAAC1D3));
        note.setBorder(pad(0,13,0,0));footer.add(note,BorderLayout.SOUTH);
        side.add(footer,BorderLayout.SOUTH);
        return side;
    }
    private void open(int page) {

        for(int i=0;i<5;i++){
            tabs[i].setSelected(i==page); main.remove(pages[i]);
        }
        BorderLayout layout=(BorderLayout)main.getLayout();
        Component old=layout.getLayoutComponent(BorderLayout.NORTH);
        if(old!=null)main.remove(old);
        JPanel header=panel(new BorderLayout()), words=panel(new GridLayout(0,1));
        String subtitle=page==0 ? LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE",TR)):SUB[page];
        words.setLayout(new BorderLayout(0,4));
        words.add(label(TITLES[page],28,true,INK),BorderLayout.NORTH);
        words.add(label(subtitle,14,false,MUTED),BorderLayout.SOUTH);
        header.add(words,BorderLayout.CENTER);
        JPanel buttons=panel(new FlowLayout(FlowLayout.RIGHT,0,10));
        if(page==1)buttons.add(button("Hasta ekle",0,6,this::addPatient));
        else if(page==3)buttons.add(button("Sıradakini teslim et",0,9,this::deliver));
        else if(page==4)buttons.add(button("Takip ekle",0,6,()->addTask(null)));
        else buttons.add(button("Yeni reçete",0,6,()->prescribe(null)));
        header.add(buttons,BorderLayout.EAST);
        main.add(header,BorderLayout.NORTH); main.add(pages[page],BorderLayout.CENTER);
        main.revalidate(); main.repaint();
    }
    private JPanel dashboard(){
        JPanel page=panel(new BorderLayout(0,16));
        JPanel stats=panel(new GridLayout(1,4,12,0));stats.setPreferredSize(new Dimension(0,92));
        String[] names={"Kayıtlı hasta","Toplam reçete","Eczane sırası","Bekleyen takip"};
        int[] fg={0x08796F,0x315EAE,0xB46114,0x7951AE}, bg={0xDCF6F0,0xE6EFFF,0xFFF0DD,0xF0EAFF};
        for(int i=0;i<4;i++){
            JPanel box=card(new BorderLayout(11,0));box.setBorder(pad(12,14,12,9));
            box.add(new JLabel(new Symbol(i+1,38,color(fg[i]),color(bg[i]))),BorderLayout.WEST);
            JPanel numbers=panel(new BorderLayout());
            numbers.add(label(names[i],13,true,MUTED),BorderLayout.NORTH);
            counts[i]=label("0",27,true,INK);
            numbers.add(counts[i],BorderLayout.CENTER);box.add(numbers);stats.add(box);
        }
        page.add(stats,BorderLayout.NORTH);
        JPanel body=panel(new GridLayout(2,1,0,14));
        body.add(section("Son reçeteler",recent,"Tüm reçeteler",()->open(2)));
        body.add(section("Sıradaki takipler",upcoming,"Takipleri aç",()->open(4)));
        page.add(body);return page;
    }
    private JPanel section(String name,Grid grid,String action,Runnable click) {
        JPanel box=card(new BorderLayout());
        JPanel bar=panel(new BorderLayout());bar.setBorder(pad(8,15,8,12));
        bar.add(label(name,17,true,INK));
        Style.Button b=button(action,1,-1,click);b.setBorder(pad(5,12,5,12));b.setFont(font(13,true));
        bar.add(b,BorderLayout.EAST);box.add(bar,BorderLayout.NORTH);
        JScrollPane scroll=grid.scroll();
        box.add(scroll);box.setBorder(pad(1,1,6,1));
        grid.addComponentListener(new ComponentAdapter(){
            public void componentResized(ComponentEvent e){
                int h=scroll.getViewport().getHeight();
                grid.setRowHeight(Math.max(30,Math.min(52,h/3)));
            }
        });
        return box;
    }
    private JPanel listPage(Grid grid, JPanel tools) {
        JPanel p=card(new BorderLayout()); tools.setBorder(pad(15,14,15,14));
        p.setBorder(pad(1,1,9,1));p.add(tools,BorderLayout.NORTH);p.add(grid.scroll());
        return p;
    }
    private JPanel searchBar(JTextField field,String title,Runnable refresh){
        JPanel p=panel(new BorderLayout(10,0));
        JLabel hint=label(title,14,true,MUTED);hint.setIcon(new Symbol(8,17,MUTED,null));hint.setIconTextGap(8);
        p.add(hint,BorderLayout.WEST);p.add(field);
        field.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){refresh.run();}
            public void removeUpdate(DocumentEvent e){refresh.run();}
            public void changedUpdate(DocumentEvent e){refresh.run();}
        });return p;
    }
    private JPanel patientPage(){
        JPanel tools=searchBar(find,"Hasta ara",this::refreshPatients);
        find.setToolTipText("Hasta no, ad soyad veya telefon");
        JPanel actions=panel(new GridLayout(1,2,8,0));
        actions.add(button("Reçete oluştur",1,6,()->prescribe(selectedPatient())));
        actions.add(button("Takip ekle",1,6,()->addTask(selectedPatient())));
        tools.add(actions,BorderLayout.EAST);
        return listPage(patients,tools);
    }
    private Patient selectedPatient(){
        int row=patients.getSelectedRow();
        if(row<0)throw new IllegalArgumentException("Tablodan bir hasta seçin.");
        return center.findPatient((String)patients.getValueAt(row,0));
    }
    private JPanel prescriptionPage(){
        JPanel tools=searchBar(findRx,"Reçete ara",this::refreshHistory);
        findRx.setToolTipText("Reçete kodu, hasta adı, numarası veya ilaç");
        tools.add(button("Seçileni eczaneye kabul et",1,-1,()->{
            int row=history.getSelectedRow();
            if(row<0)throw new IllegalArgumentException("Önce bir reçete seçin.");
            accept((String)history.getValueAt(row,0));
        }),BorderLayout.EAST);
        return listPage(history,tools);
    }
    private JPanel pharmacyPage(){
        JPanel tools=panel(new BorderLayout(12,0));tools.add(label("Reçete kodu",14,true,INK),BorderLayout.WEST);
        tools.add(code);Runnable submit=()->accept(code.getText().trim().toUpperCase(Locale.ROOT));
        code.addActionListener(e->runAction(submit));
        tools.add(button("Eczaneye kabul et",1,6,submit),BorderLayout.EAST);
        return listPage(queue,tools);
    }
    private JPanel followUpPage(){
        JPanel tools=panel(new BorderLayout(10,0));
        tools.add(label("İlk satır sıradaki görevdir. En yüksek öncelik 5.",14,true,MUTED));
        tools.add(button("İlk görevi tamamla",1,9,this::complete),BorderLayout.EAST);
        return listPage(tasks,tools);
    }

    private void start(boolean demo){
        center=new HealthCenterService();pharmacy=new PharmacyService(center);chronic=new ChronicCareService();
        nextCode=1;
        center.addPharmacy(new Pharmacy("E01","Merkez Eczanesi","Merkez"));
        if(demo){
            center.addPatient(new Patient("1001","Deneme Hasta","05000000000",true));
            center.addPatient(new Patient("1002","Elif Örnek","05000000001",true));
            center.addPatient(new Patient("1003","Can Örnek","05000000002",false));
            center.addPatient(new Patient("1004","Derya Örnek","05000000003",true));
            center.createPrescription(newCode(),"1002","Demo A","Örnek doz");
            center.createPrescription(newCode(),"1003","Demo B","Örnek doz");
            center.createPrescription(newCode(),"1001","Demo C","Örnek doz");
            pharmacy.acceptPrescription("REC0001");pharmacy.deliverNext();
            pharmacy.acceptPrescription("REC0002");
            LocalDate day=LocalDate.now();
            chronic.schedule("1001","Rutin kontrol",3,day.plusDays(7));
            chronic.schedule("1004","Kontrol hatırlatması",5,day.plusDays(5));
            chronic.schedule("1002","Takip görüşmesi",5,day.plusDays(2));
        }
        mode.setText(demo?"Örnek veriler yüklü":"Yeni oturum");
        find.setText("");findRx.setText("");code.setText("");open(0);
        refresh(demo?"Örnek oturum açıldı. Eczanede REC0003 kodunu kullanabilirsiniz.":"Boş oturum açıldı. Hastalar ekranından örnek hasta ekleyin.");
    }
    private void reset(){
        int selection=JOptionPane.showOptionDialog(this,"Mevcut oturumdaki kayıtlar silinecek. Nasıl başlamak istersiniz?",
            "Yeni oturum",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,
            new String[]{"Örnek verilerle başla","Boş başla","Vazgeç"},"Vazgeç");
        if(selection==0 || selection==1)start(selection==0);
    }
    private String newCode(){
        String value;
        do{value=String.format(Locale.ROOT,"REC%04d",nextCode++);}while(center.findPrescription(value)!=null);
        return value;
    }
    private String patientName(String id){return center.findPatient(id).getFullName();}
    private static String status(Prescription p){
        switch(p.getStatus()){
            case CREATED:return "Oluşturuldu";
            case AT_PHARMACY:return "Eczanede";
            case DELIVERED:return "Teslim edildi";
            default:return "Kısmi teslim";
        }
    }
    private boolean matches(JTextField field,String text) {
        return text.toLowerCase(TR).contains(field.getText().trim().toLowerCase(TR));
    }
    private void refreshPatients(){
        patients.data.setRowCount(0);
        center.forEachPatient(p->{
            if(matches(find,p.toString()+" "+p.getPhone()))patients.data.addRow(new Object[]{
                    p.getId(),p.getFullName(),p.getPhone(),p.hasChronicCondition()?"Evet":"Hayır"});
        });
    }
    private void refreshHistory(){
        history.data.setRowCount(0);
        center.getPrescriptionHistory().forEach(p->{
            String name=patientName(p.getPatientId());
            if(matches(findRx,p.getCode()+" "+name+" "+p.getPatientId()+" "+p.getMedicine()))
                history.data.insertRow(0,new Object[]{p.getCode(),name,p.getMedicine(),p.getDosage(),
                        DAY.format(p.getCreatedAt()),status(p)});
        });
    }
    private void refresh(String message){
        refreshPatients();refreshHistory();
        recent.data.setRowCount(0);queue.data.setRowCount(0);
        tasks.data.setRowCount(0);upcoming.data.setRowCount(0);
        int n=center.getPrescriptionHistory().size();
        for(int i=n-1;i>=Math.max(0,n-3);i--){
            Prescription p=center.getPrescriptionHistory().get(i);
            recent.data.addRow(new Object[]{p.getCode(),patientName(p.getPatientId()),p.getMedicine(),
                DAY.format(p.getCreatedAt()),status(p)});
        }
        pharmacy.forEachWaiting(p->queue.data.addRow(new Object[]{queue.getRowCount()+1,p.getCode(),
                patientName(p.getPatientId()),p.getMedicine(),p.getDosage()}));
        chronic.forEachTask(t->{
            Object[] row={t.getPriority()+" / 5",patientName(t.getPatientId()),t.getDescription(),DAY.format(t.getDueDate())};
            tasks.data.addRow(row);if(upcoming.getRowCount()<3)upcoming.data.addRow(row);
        });
        final int[] count={0};center.forEachPatient(p->count[0]++);
        counts[0].setText(""+count[0]);counts[1].setText(""+n);
        counts[2].setText(""+queue.getRowCount());counts[3].setText(""+tasks.getRowCount());
        notice.setText(message);notice.setToolTipText(message);
    }

    /** Alanları tek bir formda toplar. Hata varsa verileri kaybetmeden düzeltmeye izin verir. */
    private void form(String title, String submit, Runnable save, Object... fields) {
        JDialog dialog=new JDialog(this,title,true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel content=new JPanel(new BorderLayout(0,14));
        content.setBackground(WHITE); content.setBorder(pad(20,24,22,24));
        content.add(label(title,21,true,INK),BorderLayout.NORTH);
        JPanel body=panel(new GridLayout(fields.length/2,1,0,10));
        for(int i=0;i<fields.length;i+=2){
            JPanel row=panel(new BorderLayout(0,5));
            JComponent input=(JComponent)fields[i+1];
            input.setFont(font(14,false));input.setPreferredSize(new Dimension(355,36));
            JLabel text=label((String)fields[i],13,true,MUTED);
            text.setLabelFor(input);row.add(text,BorderLayout.NORTH);row.add(input);body.add(row);
        }
        content.add(body);
        JPanel bottom=panel(new BorderLayout(0,10));
        JLabel error=label(" ",13,true,color(0xAA3B32));
        bottom.add(error,BorderLayout.NORTH);
        JPanel actions=panel(new GridLayout(1,2,10,0));
        actions.add(button("Vazgeç",1,-1,dialog::dispose));
        JButton apply=button(submit,0,-1,()->{
            try{save.run();dialog.dispose();}
            catch(IllegalArgumentException | IllegalStateException ex){error.setText(ex.getMessage());}
        });
        actions.add(apply);bottom.add(actions);content.add(bottom,BorderLayout.SOUTH);
        dialog.setContentPane(content);dialog.getRootPane().setDefaultButton(apply);
        dialog.getRootPane().registerKeyboardAction(e->dialog.dispose(),KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack(); dialog.setResizable(false); dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }
    private String text(JTextField field,String title){
        String value=field.getText().trim();
        if(value.isEmpty())throw new IllegalArgumentException(title+" boş bırakılamaz.");
        return value;
    }
    private void addPatient(){
        JTextField id=field(""),name=field(""),phone=field("");
        JCheckBox ch=new JCheckBox("Kronik hasta");ch.setOpaque(false);
        form("Hasta ekle","Kaydet",()->{
            String patientId=text(id,"Hasta numarası");
            if(center.findPatient(patientId)!=null)throw new IllegalArgumentException("Bu hasta numarası zaten kayıtlı.");
            Patient p=new Patient(patientId,text(name,"Ad soyad"),text(phone,"Telefon"),ch.isSelected());
            center.addPatient(p);find.setText("");refresh("Hasta eklendi • "+p);
            for(int i=0;i<patients.getRowCount();i++)if(patientId.equals(patients.getValueAt(i,0))){
                patients.setRowSelectionInterval(i,i);patients.scrollRectToVisible(patients.getCellRect(i,0,true));break;
            }
        },"Hasta no (örnek veri)",id,"Ad soyad",name,"Telefon",phone,"Takip durumu",ch);
    }
    private JComboBox<Patient> patientPicker(Patient choice, boolean chronicOnly) {
        JComboBox<Patient> box=new JComboBox<>();
        center.forEachPatient(p->{if(!chronicOnly || p.hasChronicCondition())box.addItem(p);});
        if(box.getItemCount()==0)throw new IllegalStateException(chronicOnly?
                "Önce kronik hasta kaydı ekleyin.":"Önce Hastalar ekranında bir hasta ekleyin.");
        if(choice!=null)box.setSelectedItem(choice);
        else if(center.findPatient("1001")!=null)box.setSelectedItem(center.findPatient("1001"));
        return box;
    }
    private void prescribe(Patient choice){
        JComboBox<Patient> patient=patientPicker(choice,false);
        JTextField medicine=field(""),dose=field("");
        form("Yeni reçete","Reçete oluştur",()->{
            String drug=text(medicine,"İlaç adı"),doseText=text(dose,"Doz bilgisi");
            Patient p=(Patient)patient.getSelectedItem();
            Prescription rx=center.createPrescription(newCode(),p.getId(),drug,doseText);
            findRx.setText("");open(2);refresh("Reçete oluşturuldu • "+rx.getCode()+"   /   "+p.getFullName());
            history.setRowSelectionInterval(0,0);history.scrollRectToVisible(history.getCellRect(0,0,true));
        },"Hasta",patient,"Örnek ilaç adı",medicine,"Örnek doz bilgisi",dose);
    }
    private void accept(String rxCode){
        if(rxCode.isEmpty())throw new IllegalArgumentException("Reçete kodunu girin.");
        Prescription p=pharmacy.acceptPrescription(rxCode);code.setText("");open(3);
        refresh("Eczaneye kabul edildi • "+p.getCode()+"   /   Sıra "+(queue.getRowCount()+1));
    }
    private void deliver(){
        Prescription p=pharmacy.deliverNext();
        refresh(p==null?"Eczane kuyruğu boş.":"Teslim edildi • "+p.getCode()+"   /   "+patientName(p.getPatientId()));
    }
    private void addTask(Patient choice){
        if(choice!=null&&!choice.hasChronicCondition())throw new IllegalArgumentException("Seçilen hasta kronik hasta olarak kayıtlı değil.");
        JComboBox<Patient> patient=patientPicker(choice,true);
        JTextField details=field("Rutin kronik hasta kontrolü");
        JComboBox<Integer> priority=new JComboBox<>(new Integer[]{1,2,3,4,5});
        priority.setSelectedItem(3);
        JTextField date=field(LocalDate.now().plusDays(30).toString());
        form("Kronik takip ekle","Takip ekle",()->{
            Patient p=(Patient)patient.getSelectedItem();
            LocalDate due;
            try{due=LocalDate.parse(date.getText().trim());}
            catch(DateTimeParseException ex){throw new IllegalArgumentException("Tarih YYYY-AA-GG biçiminde olmalı.");}
            if(due.isBefore(LocalDate.now()))throw new IllegalArgumentException("Takip tarihi geçmişte olamaz.");
            chronic.schedule(p.getId(),text(details,"Açıklama"),(Integer)priority.getSelectedItem(),due);
            open(4);refresh("Takip eklendi • "+p.getFullName()+"   /   "+DAY.format(due));
        },"Kronik hasta",patient,"Takip açıklaması",details,"Öncelik (5 en yüksek)",priority,"Tarih (YYYY-AA-GG)",date);
    }
    private void complete(){
        FollowUpTask t=chronic.nextTask();
        refresh(t==null?"Bekleyen takip yok.":"Takip tamamlandı • "+patientName(t.getPatientId())+"   /   "+t.getDescription());
    }
}
