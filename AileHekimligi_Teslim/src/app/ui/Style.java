package app.ui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/** Swing bileşenleri için ortak tipografi, renkler ve küçük vektör simgeler. */
final class Style {
    static final Color BG = color(0xF3F6FA), NAV = color(0x122A41), INK = color(0x17334C),
            MUTED = color(0x566F85), LINE = color(0xDFE7EF), TEAL = color(0x08796F),
            WHITE = Color.WHITE, BLUE = color(0x315EAE), AMBER = color(0x985600);
    static Color color(int v) { return new Color(v); }
    static Font font(int s, boolean bold) { return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, s); }
    static Border pad(int t,int l,int b,int r) {return new EmptyBorder(t,l,b,r);}
    static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout); p.setOpaque(false); return p;
    }
    static JLabel label(String s,int size,boolean bold,Color color) {
        JLabel l = new JLabel(s); l.setFont(font(size,bold)); l.setForeground(color); return l;
    }
    static Graphics2D smooth(Graphics g) {
        Graphics2D d = (Graphics2D)g.create();
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        return d;
    }
    static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D d = smooth(g);
                d.setColor(WHITE); d.fillRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                d.setColor(LINE); d.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18); d.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false); p.setBorder(pad(2,2,2,2)); return p;
    }

    static class Symbol implements Icon {
        final int id, size;
        final Color fg, bg;
        Symbol(int id, int size, Color fg, Color bg) {this.id=id;this.size=size;this.fg=fg;this.bg=bg;}
        public int getIconWidth(){return size;}
        public int getIconHeight(){return size;}
        public void paintIcon(Component c,Graphics g,int x,int y) {
            Graphics2D d=smooth(g);
            d.translate(x,y);
            if (bg != null) {
                d.setColor(bg); d.fillRoundRect(0,0,size,size,Math.max(10,size/3),Math.max(10,size/3));
                d.translate(size*.21,size*.21); d.scale(size*.58/24,size*.58/24);
            } else d.scale(size/24.0,size/24.0);
            d.setStroke(new BasicStroke(1.85f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            d.setColor(fg);
            switch(id) {
                case 0:
                    for(int i=0;i<4;i++)d.drawRoundRect(3+11*(i%2),3+11*(i/2),7,7,2,2); break;
                case 1:
                    d.drawOval(5,3,8,8); d.draw(new Arc2D.Double(2,14,14,12,0,180,Arc2D.OPEN));
                    d.drawArc(12,4,7,7,-65,130);d.drawArc(12,14,10,12,0,65);break;
                case 2:
                    d.drawRoundRect(5,3,14,18,3,3); d.setColor(bg==null ? NAV : bg);
                    d.fillRect(9,2,6,4); d.setColor(fg);d.drawRoundRect(9,2,6,4,2,2);
                    d.drawLine(9,11,15,11);d.drawLine(9,16,13,16); break;
                case 3:
                    d.rotate(Math.PI/4,12,12);d.drawRoundRect(7,1,10,22,10,10);d.drawLine(7,12,17,12);break;
                case 4:
                    d.drawRoundRect(3,5,18,16,4,4);d.drawLine(7,3,7,7);d.drawLine(17,3,17,7);
                    d.drawLine(3,10,21,10);d.drawLine(9,15,11,17);d.drawLine(11,17,15,13);break;
                case 5:
                    d.fillRoundRect(8,1,8,22,3,3);d.fillRoundRect(1,8,22,8,3,3);break;
                case 6:
                    d.drawLine(4,12,20,12);d.drawLine(12,4,12,20);break;
                case 7:
                    d.drawArc(3,3,18,18,170,300);d.drawLine(3,4,3,11);d.drawLine(3,11,10,11);break;
                case 8:
                    d.drawOval(3,3,13,13); d.drawLine(14,14,21,21);break;
                case 9:
                    d.drawLine(4,12,10,18);d.drawLine(10,18,20,6);break;
            }
            d.dispose();
        }
    }

    static class Button extends JButton {
        final int kind;
        Button(String text,int kind,int symbol) {
            super(text); this.kind=kind;
            setFont(font(kind==2?15:14,true));
            setContentAreaFilled(false);setOpaque(false);setFocusPainted(false);
            setBorder(pad(9,kind==2?15:14,9,14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(kind==0?WHITE:kind==2?color(0xDFEDF8):TEAL);
            if (symbol>=0) {
                setIcon(new Symbol(symbol,kind==2?20:17,getForeground(),null));
                setIconTextGap(kind==2?13:7);
            }
            if(kind==2)setHorizontalAlignment(LEFT);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D d=smooth(g);
            boolean hover=getModel().isRollover()||getModel().isPressed();
            Color fill=kind==2 ? (isSelected()?color(0x156862):hover?color(0x25455E):NAV)
                    :kind==0 ? (hover?color(0x075E58):TEAL):hover?color(0xE8F5F3):WHITE;
            if(!isEnabled())fill=color(0xE2E9EF);
            d.setColor(fill); d.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
            if(kind==1 || hasFocus()){
                d.setColor(hasFocus()?color(0x6AB9AC):color(0xC9DDD9));
                d.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
            }
            d.dispose();super.paintComponent(g);
        }
    }

    static JTextField field(String value) {
        JTextField f=new JTextField(value);
        f.setFont(font(14,false));f.setForeground(INK);
        f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(color(0xC4D3DE)),pad(7,10,7,10)));
        return f;
    }
    static class Grid extends JTable {
        final DefaultTableModel data;
        Grid(int[] widths, String... headers) {
            super(new DefaultTableModel(headers,0) {
                public boolean isCellEditable(int row,int col){return false;}
            });
            data=(DefaultTableModel)getModel();
            setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            setShowGrid(false); setIntercellSpacing(new Dimension(0,0)); setRowHeight(43);
            setBackground(WHITE);setFillsViewportHeight(true);
            getTableHeader().setReorderingAllowed(false);
            getTableHeader().setPreferredSize(new Dimension(0,34));
            getTableHeader().setDefaultRenderer((t,v,s,f,r,k)-> {
                JLabel l=label("  "+v,12,true,MUTED); l.setOpaque(true);
                l.setBorder(pad(0,10,0,4));l.setBackground(color(0xF4F7FA));return l;
            });
            for(int k=0;k<widths.length;k++)getColumnModel().getColumn(k).setPreferredWidth(widths[k]);
            setDefaultRenderer(Object.class,(t,v,s,f,r,k)->{
                String val=String.valueOf(v);
                JLabel l=label(val,14,k==0,INK);
                l.setToolTipText(val); l.setOpaque(true);
                l.setBackground(s?color(0xE2F3F0):WHITE);
                l.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0,0,1,0,color(0xEDF1F5)),pad(0,16,0,5)));
                String col=getColumnName(k);
                if(col.equals("Durum") || col.equals("Öncelik") || col.equals("Kronik")) {
                    boolean warn=val.equals("Eczanede") || val.startsWith("4") || val.startsWith("5");
                    boolean good=val.equals("Teslim edildi") || val.equals("Evet");
                    Color fg=warn?AMBER:good?TEAL:BLUE;
                    Color bg=warn?color(0xFFF2D9):good?color(0xDAF5EB):color(0xEAF1FF);
                    JPanel p=new JPanel(new GridBagLayout());
                    p.setBackground(l.getBackground());p.setBorder(l.getBorder());p.setToolTipText(val);
                    JLabel pill=new JLabel(val) {
                        protected void paintComponent(Graphics g){
                            Graphics2D d=smooth(g);d.setColor(bg);
                            d.fillRoundRect(0,0,getWidth(),getHeight(),20,20);d.dispose();
                            super.paintComponent(g);
                        }
                    };
                    pill.setBorder(pad(3,10,3,10));pill.setForeground(fg);pill.setFont(font(12,true));
                    GridBagConstraints c=new GridBagConstraints();c.weightx=1;c.anchor=GridBagConstraints.WEST;
                    p.add(pill,c);return p;
                }
                return l;
            });
        }
        JScrollPane scroll() {
            JScrollPane s=new JScrollPane(this);
            s.getViewport().setBackground(WHITE);s.setBorder(pad(0,0,0,0)); return s;
        }
    }
}
