package bill;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.DeflaterOutputStream;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class BillPdf {

    private static final int PAGE_WIDTH = 654;
    private static final int PAGE_HEIGHT = 934;

    public static class BillData {
        public String customerName;
        public String customerAddress;
        public String phone;
        public String gstin;
        public String billNumber;
        public String billName;
        public LocalDate billDate;
        public String hsnCode;
        public double total;
        public double cgst;
        public double sgst;
        public double grandTotal;
        public DefaultTableModel items;
    }

    public static BufferedImage render(BillData bill) throws IOException {
        File template = home.AppResources.getFile("images/invoice_template.png");
        BufferedImage image = ImageIO.read(template);
        if (image == null) {
            throw new IOException("The invoice template image could not be read: " + template.getAbsolutePath());
        }

        BufferedImage page = new BufferedImage(PAGE_WIDTH, PAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = page.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.drawImage(image, 0, 0, PAGE_WIDTH, PAGE_HEIGHT, null);
        drawBillValues(graphics, bill);
        graphics.dispose();
        return page;
    }

    private static void drawBillValues(Graphics2D graphics, BillData bill) throws IOException {
        graphics.setColor(Color.WHITE);
        graphics.fillRect(493, 65, 134, 80);
        graphics.fillRect(136, 178, 280, 62);
        graphics.fillRect(419, 192, 207, 15);
        graphics.fillRect(419, 224, 207, 16);
        graphics.fillRect(22, 280, 606, 343);
        graphics.fillRect(565, 624, 62, 68);
        graphics.fillRect(207, 703, 420, 20);
        graphics.fillRect(308, 741, 319, 19);

        graphics.setColor(Color.BLACK);
        graphics.drawLine(493, 83, 627, 83);
        graphics.drawLine(493, 103, 627, 103);
        graphics.drawLine(493, 124, 627, 124);
        graphics.drawLine(493, 145, 627, 145);
        graphics.drawLine(492, 64, 492, 145);
        graphics.setFont(new Font("Arial", Font.PLAIN, 12));
        drawText(graphics, formatDate(bill.billDate), 502, 78);
        drawText(graphics, "33DYPPS9551R1ZV", 500, 98);
        drawText(graphics, bill.billNumber, 514, 118);
        graphics.setFont(new Font("Arial", Font.BOLD, 13));
        drawText(graphics, "9677791858", 506, 139);

        graphics.setFont(new Font("Arial", Font.PLAIN, 11));
        List<String> customerLines = new ArrayList<>();
        addWrappedLines(graphics, bill.customerName, 278, customerLines);
        addWrappedLines(graphics, bill.customerAddress, 278, customerLines);
        for (int i = 0; i < customerLines.size() && i < 4; i++) {
            drawText(graphics, customerLines.get(i), 138, 188 + i * 15);
        }
        drawCentered(graphics, emptyAsDash(bill.gstin), 417, 627, 204);
        drawCentered(graphics, emptyAsDash(bill.phone), 417, 627, 237);

        drawItemTable(graphics, bill.items);
        graphics.setFont(new Font("Arial", Font.BOLD, 11));
        drawRight(graphics, formatAmount(bill.total), 625, 635);
        drawRight(graphics, formatAmount(bill.cgst), 625, 653);
        drawRight(graphics, formatAmount(bill.sgst), 625, 670);
        drawRight(graphics, formatAmount(bill.grandTotal), 625, 687);
        graphics.drawLine(563, 639, 627, 639);
        graphics.drawLine(563, 657, 627, 657);
        graphics.drawLine(563, 674, 627, 674);
        graphics.drawLine(563, 692, 627, 692);

        graphics.setFont(new Font("Arial", Font.PLAIN, 11));
        drawText(graphics, numberToWords(Math.round(bill.grandTotal)), 209, 719);
        graphics.drawLine(22, 723, 628, 723);
        graphics.setFont(new Font("Arial", Font.BOLD, 13));
        drawCentered(graphics, emptyAsDash(bill.hsnCode), 308, 627, 756);
    }

    private static void drawItemTable(Graphics2D graphics, DefaultTableModel model) throws IOException {
        int count = model == null ? 0 : model.getRowCount();
        if (count > 28) {
            throw new IOException("The invoice template supports up to 28 items per page.");
        }

        int rowHeight = count == 0 ? 20 : Math.min(22, 330 / count);
        Font itemFont = new Font("Arial", Font.PLAIN, count > 18 ? 9 : 12);
        graphics.setFont(itemFont);
        graphics.setColor(Color.BLACK);
        graphics.drawRect(22, 280, 605, 342);
        graphics.drawLine(79, 280, 79, 622);
        graphics.drawLine(418, 280, 418, 622);
        graphics.drawLine(492, 280, 492, 622);
        graphics.drawLine(563, 280, 563, 622);

        FontMetrics metrics = graphics.getFontMetrics();
        for (int i = 0; i < count; i++) {
            int baseline = 297 + i * rowHeight;
            String serial = String.valueOf(model.getValueAt(i, 0));
            String itemName = String.valueOf(model.getValueAt(i, 1));
            String description = String.valueOf(model.getValueAt(i, 2));
            String itemDescription = itemName;
            if (!description.trim().isEmpty()) {
                itemDescription += " " + description;
            }
            String quantity = formatAmount(Double.parseDouble(String.valueOf(model.getValueAt(i, 3))));
            String amount = formatAmount(Double.parseDouble(String.valueOf(model.getValueAt(i, 4))));
            String itemTotal = formatAmount(Double.parseDouble(String.valueOf(model.getValueAt(i, 5))));

            drawRight(graphics, serial, 76, baseline);
            String trimmedDescription = trimToWidth(itemDescription, metrics, 328);
            drawText(graphics, trimmedDescription, 81, baseline);
            drawRight(graphics, quantity, 489, baseline);
            drawRight(graphics, amount, 560, baseline);
            drawRight(graphics, itemTotal, 625, baseline);
        }
    }

    private static void addWrappedLines(Graphics2D graphics, String text, int width, List<String> lines) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        FontMetrics metrics = graphics.getFontMetrics();
        for (String paragraph : text.split("\\r?\\n")) {
            String current = "";
            for (String word : paragraph.split("\\s+")) {
                String next = current.isEmpty() ? word : current + " " + word;
                if (!current.isEmpty() && metrics.stringWidth(next) > width) {
                    lines.add(current);
                    current = word;
                } else {
                    current = next;
                }
            }
            if (!current.isEmpty()) {
                lines.add(current);
            }
        }
    }

    private static String trimToWidth(String text, FontMetrics metrics, int width) {
        String result = text;
        while (!result.isEmpty() && metrics.stringWidth(result) > width) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static void drawText(Graphics2D graphics, String text, int x, int baseline) {
        graphics.drawString(text == null ? "" : text, x, baseline);
    }

    private static void drawRight(Graphics2D graphics, String text, int right, int baseline) {
        FontMetrics metrics = graphics.getFontMetrics();
        drawText(graphics, text, right - metrics.stringWidth(text), baseline);
    }

    private static void drawCentered(Graphics2D graphics, String text, int left, int right, int baseline) {
        FontMetrics metrics = graphics.getFontMetrics();
        drawText(graphics, text, left + (right - left - metrics.stringWidth(text)) / 2, baseline);
    }

    private static String emptyAsDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value.trim();
    }

    private static String formatDate(LocalDate billDate) {
        LocalDate date = billDate == null ? LocalDate.now() : billDate;
        return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    private static String formatAmount(double amount) {
        return new DecimalFormat("0.##").format(amount);
    }

    private static String numberToWords(long value) {
        if (value == 0) {
            return "Zero";
        }
        if (value < 0 || value > 999999999) {
            return formatAmount(value);
        }
        String[] small = { "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
                "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
                "Eighteen", "Nineteen" };
        String[] tens = { "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety" };
        StringBuilder words = new StringBuilder();
        appendScale(words, value / 10000000, "Crore", small, tens);
        value %= 10000000;
        appendScale(words, value / 100000, "Lakh", small, tens);
        value %= 100000;
        appendScale(words, value / 1000, "Thousand", small, tens);
        value %= 1000;
        appendScale(words, value / 100, "Hundred", small, tens);
        value %= 100;
        if (value > 0) {
            appendNumber(words, (int) value, small, tens);
        }
        return words.toString().trim();
    }

    private static void appendScale(StringBuilder words, long value, String scale,
            String[] small, String[] tens) {
        if (value > 0) {
            appendNumber(words, (int) value, small, tens);
            words.append(scale).append(' ');
        }
    }

    private static void appendNumber(StringBuilder words, int value, String[] small, String[] tens) {
        if (value >= 100) {
            words.append(small[value / 100]).append(" Hundred ");
            value %= 100;
        }
        if (value >= 20) {
            words.append(tens[value / 10]).append(' ');
            value %= 10;
        }
        if (value > 0) {
            words.append(small[value]).append(' ');
        }
    }

    public static void save(BufferedImage page, File destination) throws IOException {
        byte[] imageBytes = compressImage(page);
        byte[] content = ("q\n595 0 0 850 0 0 cm\n/Im0 Do\nQ\n").getBytes(StandardCharsets.US_ASCII);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(output, "%PDF-1.4\n");

        writeObject(output, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        writeObject(output, offsets, 2, "<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        writeObject(output, offsets, 3, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 850] "
                + "/Resources << /XObject << /Im0 4 0 R >> >> /Contents 5 0 R >>");

        offsets.add(output.size());
        writeAscii(output, "4 0 obj\n<< /Type /XObject /Subtype /Image /Width " + page.getWidth()
                + " /Height " + page.getHeight()
                + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /FlateDecode /Length "
                + imageBytes.length + " >>\nstream\n");
        output.write(imageBytes);
        writeAscii(output, "\nendstream\nendobj\n");

        offsets.add(output.size());
        writeAscii(output, "5 0 obj\n<< /Length " + content.length + " >>\nstream\n");
        output.write(content);
        writeAscii(output, "endstream\nendobj\n");

        int xrefOffset = output.size();
        writeAscii(output, "xref\n0 6\n0000000000 65535 f \n");
        for (Integer offset : offsets) {
            writeAscii(output, String.format("%010d 00000 n \n", offset));
        }
        writeAscii(output, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");

        try (FileOutputStream file = new FileOutputStream(destination)) {
            output.writeTo(file);
        }
    }

    private static byte[] compressImage(BufferedImage image) throws IOException {
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        try (DeflaterOutputStream deflater = new DeflaterOutputStream(compressed)) {
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int rgb = image.getRGB(x, y);
                    deflater.write((rgb >> 16) & 0xff);
                    deflater.write((rgb >> 8) & 0xff);
                    deflater.write(rgb & 0xff);
                }
            }
        }
        return compressed.toByteArray();
    }

    private static void writeObject(ByteArrayOutputStream output, List<Integer> offsets,
            int objectNumber, String object) throws IOException {
        offsets.add(output.size());
        writeAscii(output, objectNumber + " 0 obj\n" + object + "\nendobj\n");
    }

    private static void writeAscii(ByteArrayOutputStream output, String text) throws IOException {
        output.write(text.getBytes(StandardCharsets.US_ASCII));
    }

    public static void preview(JFrame owner, BillData bill) throws IOException {
        BufferedImage page = render(bill);
        JFrame preview = new JFrame("Bill PDF Preview");
        home.FrameIcon.setIcon(preview, "images/bill.png");
        JLabel image = new JLabel(new ImageIcon(page));
        image.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        preview.setLayout(new BorderLayout());
        preview.add(new JScrollPane(image), BorderLayout.CENTER);

        File[] savedPdf = { null };
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton saveButton = new JButton("Save as PDF");
        saveButton.addActionListener(e -> {
            try {
                savedPdf[0] = chooseAndSavePdf(preview, bill, page);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(preview, "Error saving bill PDF: " + ex.getMessage(),
                        "PDF Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton printButton = new JButton("Print Bill");
        printButton.addActionListener(e -> {
            try {
                printPage(preview, bill, page);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(preview, "Error printing bill: " + ex.getMessage(),
                        "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(saveButton);
        buttons.add(printButton);
        preview.add(buttons, BorderLayout.SOUTH);
        preview.setSize(740, 1000);
        preview.setLocationRelativeTo(owner);
        preview.setVisible(true);
    }

    public static void print(JFrame owner, BillData bill) throws IOException, PrinterException {
        BufferedImage page = render(bill);
        printPage(owner, bill, page);
    }

    private static void printPage(JFrame owner, BillData bill, BufferedImage page) throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Cool Planet Bill " + bill.billNumber);
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D drawing = (Graphics2D) graphics;
            double scale = Math.min(pageFormat.getImageableWidth() / page.getWidth(),
                    pageFormat.getImageableHeight() / page.getHeight());
            drawing.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            drawing.scale(scale, scale);
            drawing.drawImage(page, 0, 0, null);
            return Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            job.print();
        }
    }

    private static File chooseAndSavePdf(JFrame owner, BillData bill, BufferedImage page) throws IOException {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(safeFileName(bill.billName) + ".pdf"));
        if (chooser.showSaveDialog(owner) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File destination = chooser.getSelectedFile();
        if (!destination.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            destination = new File(destination.getParentFile(), destination.getName() + ".pdf");
        }
        if (destination.exists()
                && JOptionPane.showConfirmDialog(owner, "Replace the existing PDF?",
                        "Confirm Overwrite", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        save(page, destination);
        JOptionPane.showMessageDialog(owner, "Bill saved as PDF successfully.");
        return destination;
    }

    private static String safeFileName(String fileName) {
        String safeName = fileName == null ? "" : fileName.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        while (safeName.endsWith(".")) {
            safeName = safeName.substring(0, safeName.length() - 1);
        }
        return safeName.isEmpty() ? "Bill" : safeName;
    }

}
