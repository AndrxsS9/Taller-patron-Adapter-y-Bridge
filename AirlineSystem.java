import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

interface BoardingMethod {
    String board(String name, String seat);
    String info();
}

class GateBoarding implements BoardingMethod {
    public String board(String name, String seat) {
        return "[GATE B12] " + name + " → Seat " + seat + " | Walk-on direct access";
    }
    public String info() { return "Direct Gate B12 | Walk-on access"; }
}

class BusBoarding implements BoardingMethod {
    public String board(String name, String seat) {
        return "[BUS #3] " + name + " → Seat " + seat + " | Apron bus, ~8 min transit";
    }
    public String info() { return "Apron Bus #3 | Remote stand transfer"; }
}

class JetbridgeBoarding implements BoardingMethod {
    public String board(String name, String seat) {
        return "[JETBRIDGE J7] " + name + " → Seat " + seat + " | Climate-controlled bridge";
    }
    public String info() { return "Jetbridge J7 | Covered & climate-controlled"; }
}

abstract class Passenger {
    protected String name, seat, flight;
    protected BoardingMethod method;

    Passenger(String name, String seat, String flight, BoardingMethod method) {
        this.name = name;
        this.seat = seat;
        this.flight = flight;
        this.method = method;
    }

    abstract String board();
    abstract String privileges();
    abstract String className();
}

class Economy extends Passenger {
    Economy(String n, String s, String f, BoardingMethod m) { super(n, s, f, m); }

    public String board() {
        return "[ECONOMY] Zone C | " + method.board(name, seat) + " | 1 carry-on";
    }
    public String privileges() { return "Standard seat | 1 carry-on | No lounge"; }
    public String className() { return "Economy Class"; }
}

class Business extends Passenger {
    Business(String n, String s, String f, BoardingMethod m) { super(n, s, f, m); }

    public String board() {
        return "[BUSINESS] Zone A (Priority) | " + method.board(name, seat) + " | 2 bags";
    }
    public String privileges() { return "Lie-flat seat | 2 bags | Lounge access | Priority"; }
    public String className() { return "Business Class"; }
}

class FirstClass extends Passenger {
    FirstClass(String n, String s, String f, BoardingMethod m) { super(n, s, f, m); }

    public String board() {
        return "[FIRST CLASS] Zone VIP | " + method.board(name, seat) + " | 3 bags + golf";
    }
    public String privileges() { return "Private suite | 3 bags | Exclusive lounge | Chauffeur"; }
    public String className() { return "First Class"; }
}

interface CheckIn {
    String doCheckIn(String name, String flight);
    String printPass(String seat);
    String sysInfo();
}

class KioskAPI {
    String scanPassport(String name) {
        return "KIOSK: Passport scanned → " + name + " | Biometric OK | Weight: OK";
    }
    String printKiosk(String seat) {
        return "KIOSK: Pass printed | Seat: " + seat + " | QR generated";
    }
}

class WebPortalAPI {
    String login(String email) {
        return "WEB: Authenticated → " + email + " | Session active | 2FA passed";
    }
    String eTicket(String ref) {
        return "WEB: E-Ticket sent to app | Ref: " + ref;
    }
}

class CounterAPI {
    String verifyDocs(String id) {
        return "COUNTER: Docs verified by agent | ID: " + id + " | Baggage tagged";
    }
    String issuePass(String name) {
        return "COUNTER: Pass issued for " + name + " | Stamp: OK";
    }
}

class KioskAdapter implements CheckIn {
    private KioskAPI k = new KioskAPI();

    public String doCheckIn(String name, String f) { return k.scanPassport(name); }
    public String printPass(String seat) { return k.printKiosk(seat); }
    public String sysInfo() { return "Self-Service Kiosk | Biometric automated"; }
}

class WebAdapter implements CheckIn {
    private WebPortalAPI w = new WebPortalAPI();

    public String doCheckIn(String name, String f) {
        return w.login(name.toLowerCase().replace(" ", ".") + "@mail.com");
    }

    public String printPass(String seat) {
        return w.eTicket("BK" + (1000 + new Random().nextInt(9000)));
    }

    public String sysInfo() { return "Online Web Portal | 24h prior check-in"; }
}

class CounterAdapter implements CheckIn {
    private CounterAPI c = new CounterAPI();

    public String doCheckIn(String name, String f) {
        return c.verifyDocs("ID-" + name.substring(0, Math.min(3, name.length())).toUpperCase()
                + new Random().nextInt(900));
    }

    public String printPass(String seat) { return c.issuePass(name); }

    public String sysInfo() { return "Counter Agent | Human-assisted check-in"; }
}

public class AirlineSystem extends JFrame {

    private static final Color BG = new Color(10,14,26);
    private static final Color CARD = new Color(22,30,52);
    private static final Color BLUE = new Color(56,152,236);
    private static final Color GOLD = new Color(230,180,60);
    private static final Color GREEN = new Color(72,199,142);
    private static final Color PURP = new Color(154,117,234);
    private static final Color TEXT = new Color(220,228,240);
    private static final Color SUBT = new Color(140,155,180);

    private JTextArea log;
    private JTextField nameF, flightF, seatF;
    private JComboBox<String> checkInBox, classBox, boardBox;
    private JLabel statusLbl, boardInfoLbl;

    public AirlineSystem() {
        super("AeroPattern Airlines — Adapter & Bridge");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960,660);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(header(),BorderLayout.NORTH);
        add(center(),BorderLayout.CENTER);
        add(statusBar(),BorderLayout.SOUTH);
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(6,9,18));
        p.setBorder(BorderFactory.createEmptyBorder(14,22,14,22));

        JPanel left = new JPanel(new GridLayout(2,1));
        left.setOpaque(false);

        JLabel title = new JLabel("✈  AeroPattern Airlines");
        title.setFont(new Font("Segoe UI",Font.BOLD,20));
        title.setForeground(BLUE);

        JLabel sub = new JLabel("Adapter (Check-in)  +  Bridge (Boarding)");
        sub.setFont(new Font("Segoe UI",Font.PLAIN,12));
        sub.setForeground(SUBT);

        left.add(title);
        left.add(sub);

        JLabel op = new JLabel("🟢  All systems operational");
        op.setFont(new Font("Segoe UI",Font.PLAIN,12));
        op.setForeground(GREEN);

        p.add(left,BorderLayout.WEST);
        p.add(op,BorderLayout.EAST);

        return p;
    }

    private JPanel center() {
        JPanel p = new JPanel(new BorderLayout(12,0));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));

        p.add(controls(),BorderLayout.WEST);
        p.add(logPanel(),BorderLayout.CENTER);

        return p;
    }

    private JPanel controls() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(BG);
        p.setPreferredSize(new Dimension(340,0));

        p.add(passengerCard());
        p.add(Box.createVerticalStrut(8));
        p.add(adapterCard());
        p.add(Box.createVerticalStrut(8));
        p.add(bridgeCard());
        p.add(Box.createVerticalStrut(8));
        p.add(buttonsCard());

        return p;
    }

    private JPanel passengerCard() {
        JPanel c = card();
        c.setLayout(new GridLayout(4,2,6,6));

        c.add(secLbl("Passenger Data",TEXT));
        c.add(new JLabel());

        c.add(lbl("Name:"));
        nameF = field("Carlos Ruiz");
        c.add(nameF);

        c.add(lbl("Flight:"));
        flightF = field("AP-2047");
        c.add(flightF);

        c.add(lbl("Seat:"));
        seatF = field("12A");
        c.add(seatF);

        return c;
    }

    private JPanel adapterCard() {
        JPanel c = card();
        c.setLayout(new GridLayout(2,2,6,6));

        c.add(secLbl("ADAPTER — Check-in",BLUE));
        c.add(new JLabel());

        c.add(lbl("System:"));
        checkInBox = combo("Self-Service Kiosk","Online Web Portal","Counter Agent");
        c.add(checkInBox);

        return c;
    }

    private JPanel bridgeCard() {
        JPanel c = card();
        c.setLayout(new GridLayout(4,2,6,6));

        c.add(secLbl("BRIDGE — Boarding",GOLD));
        c.add(new JLabel());

        c.add(lbl("Class:"));
        classBox = combo("Economy","Business","First Class");
        c.add(classBox);

        c.add(lbl("Board via:"));
        boardBox = combo("Gate B12","Apron Bus #3","Jetbridge J7");
        boardBox.addActionListener(e -> updateBoardInfo());
        c.add(boardBox);

        c.add(lbl("Info:"));
        boardInfoLbl = new JLabel("Direct Gate B12 | Walk-on access");
        boardInfoLbl.setForeground(GREEN);
        c.add(boardInfoLbl);

        return c;
    }

    private JPanel buttonsCard() {
        JPanel c = card();
        c.setLayout(new GridLayout(3,1,0,7));

        JButton b1 = btn("Check-In",BLUE);
        b1.addActionListener(e -> runCheckIn());

        JButton b2 = btn("Boarding",PURP);
        b2.addActionListener(e -> runBoarding());

        JButton b3 = btn("Full Process",GOLD);
        b3.addActionListener(e -> { runCheckIn(); runBoarding(); });

        c.add(b1);
        c.add(b2);
        c.add(b3);

        return c;
    }

    private JScrollPane logPanel() {
        log = new JTextArea();
        log.setEditable(false);
        log.setFont(new Font("Consolas",Font.PLAIN,12));
        log.setBackground(new Color(6,9,18));
        log.setForeground(new Color(160,210,255));

        JScrollPane sp = new JScrollPane(log);

        return sp;
    }

    private JPanel statusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));

        p.setBackground(new Color(6,9,18));

        statusLbl = new JLabel("Ready");
        statusLbl.setForeground(SUBT);

        p.add(statusLbl);

        return p;
    }

    private void runCheckIn() {

        String name = nameF.getText().trim();
        String flight = flightF.getText().trim();
        String seat = seatF.getText().trim();

        CheckIn ci;

        switch((String)checkInBox.getSelectedItem()) {
            case "Online Web Portal":
                ci = new WebAdapter();
                break;
            case "Counter Agent":
                ci = new CounterAdapter();
                break;
            default:
                ci = new KioskAdapter();
        }

        appendLog("CHECK-IN\n");
        appendLog(ci.sysInfo()+"\n");
        appendLog(ci.doCheckIn(name,flight)+"\n");
        appendLog(ci.printPass(seat)+"\n\n");

        status("Check-in OK",GREEN);
    }

    private void runBoarding() {

        String name = nameF.getText().trim();
        String flight = flightF.getText().trim();
        String seat = seatF.getText().trim();

        BoardingMethod bm;

        switch((String)boardBox.getSelectedItem()) {
            case "Apron Bus #3":
                bm = new BusBoarding();
                break;
            case "Jetbridge J7":
                bm = new JetbridgeBoarding();
                break;
            default:
                bm = new GateBoarding();
        }

        Passenger px;

        switch((String)classBox.getSelectedItem()) {
            case "Business":
                px = new Business(name,seat,flight,bm);
                break;
            case "First Class":
                px = new FirstClass(name,seat,flight,bm);
                break;
            default:
                px = new Economy(name,seat,flight,bm);
        }

        appendLog("BOARDING\n");
        appendLog(px.className()+"\n");
        appendLog(px.privileges()+"\n");
        appendLog(bm.info()+"\n");
        appendLog(px.board()+"\n\n");

        status("Boarding OK",GOLD);
    }

    private void updateBoardInfo() {

        BoardingMethod tmp;

        switch((String)boardBox.getSelectedItem()) {
            case "Apron Bus #3":
                tmp = new BusBoarding();
                break;
            case "Jetbridge J7":
                tmp = new JetbridgeBoarding();
                break;
            default:
                tmp = new GateBoarding();
        }

        boardInfoLbl.setText(tmp.info());
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createLineBorder(new Color(40,58,100)));
        return p;
    }

    private JLabel secLbl(String t, Color c) {
        JLabel l = new JLabel(t);
        l.setForeground(c);
        return l;
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(TEXT);
        return l;
    }

    private JTextField field(String def) {
        JTextField f = new JTextField(def);
        f.setBackground(new Color(14,20,38));
        f.setForeground(TEXT);
        return f;
    }

    private JComboBox<String> combo(String... items) {
        return new JComboBox<>(items);
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        return b;
    }

    private void appendLog(String t) {
        log.append(t);
    }

    private void status(String msg, Color c) {
        statusLbl.setText(msg);
        statusLbl.setForeground(c);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AirlineSystem().setVisible(true));
    }
}