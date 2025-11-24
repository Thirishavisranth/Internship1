package servlet;

import modules.TicketData;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import services.BookingFormService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;

@WebServlet(urlPatterns = "/api/bookings/ticket")
public class TicketServlet extends HttpServlet {

    private final BookingFormService service = new BookingFormService();
    private final SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("booking_id");
        if (idParam == null) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"booking_id is required\"}");
            return;
        }

        int bookingId = Integer.parseInt(idParam);

        try {
            TicketData t = service.getTicketData(bookingId);
            if (t == null) {
                resp.setStatus(404);
                resp.getWriter().write("{\"error\":\"Booking not found\"}");
                return;
            }

            try (PDDocument doc = new PDDocument()) {
                PDPage page = new PDPage(PDRectangle.A4);
                doc.addPage(page);

                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    float x = 50, y = page.getMediaBox().getHeight() - 60;

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA_BOLD, 20);
                    cs.newLineAtOffset(x, y);
                    cs.showText("Hotel Booking Ticket");
                    cs.endText();

                    y -= 10;
                    drawLine(cs, x, y, 500);
                    y -= 20;

                    y = writePair(cs, "Booking ID", String.valueOf(t.booking_id), x, y);
                    y = writePair(cs, "Hotel", t.hotel_name, x, y);
                    y = writePair(cs, "Location", t.location, x, y);
                    y = writePair(cs, "Check-in", df.format(t.check_in_date), x, y);
                    y = writePair(cs, "Check-out", df.format(t.check_out_date), x, y);
                    y = writePair(cs, "Total Members", String.valueOf(t.total_members), x, y);
                    y = writePair(cs, "Status", safe(t.status), x, y);

                    y -= 10;
                    drawLine(cs, x, y, 500);
                    y -= 20;

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                    cs.newLineAtOffset(x, y);
                    cs.showText("Payment Details");
                    cs.endText();
                    y -= 18;

                    y = writePair(cs, "Amount Paid", "Rs. " + String.format("%.2f", t.total_amount), x, y);
                    y = writePair(cs, "Mode", safe(t.payment_mode), x, y);
                    y = writePair(cs, "Transaction ID", safe(t.transaction_id), x, y);
                    y = writePair(cs, "Payment Status", safe(t.payment_status), x, y);

                    y -= 10;
                    drawLine(cs, x, y, 500);
                    y -= 20;

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                    cs.newLineAtOffset(x, y);
                    cs.showText("Guest(s)");
                    cs.endText();
                    cs.moveTo(0,0); 

                    y -= 16;

                    if (t.members != null && !t.members.isEmpty()) {
                        cs.setFont(PDType1Font.HELVETICA, 12);
                        for (int i = 0; i < t.members.size(); i++) {
                            TicketData.Member m = t.members.get(i);
                            String line = String.format("%d) %s  (Age: %s)",
                                    i + 1, safe(m.full_name), m.age == null ? "-" : m.age.toString());
                            y = writeLine(cs, line, x, y);
                            if (y < 80) { 
                                cs.close();
                                page = new PDPage(PDRectangle.A4);
                                doc.addPage(page);
                                y = page.getMediaBox().getHeight() - 60;
                               
                                try (PDPageContentStream cs2 = new PDPageContentStream(doc, page)) {}
                            }
                        }
                    } else {
                        y = writeLine(cs, "No guest details found.", x, y);
                    }

                    y -= 18;
                    drawLine(cs, x, y, 500);
                    y -= 16;

                    // Footer
                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
                    cs.newLineAtOffset(x, y);
                    cs.showText("Thank you for booking with HBS.");
                    cs.endText();
                }

                // stream back
                resp.setContentType("application/pdf");
                resp.setHeader("Content-Disposition", "attachment; filename=Booking_" + bookingId + ".pdf");
                doc.save(resp.getOutputStream());
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private static void drawLine(PDPageContentStream cs, float x, float y, float width) throws IOException {
        cs.moveTo(x, y);
        cs.lineTo(x + width, y);
        cs.stroke();
    }

    private static float writePair(PDPageContentStream cs, String label, String value, float x, float y) throws IOException {
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
        cs.newLineAtOffset(x, y);
        cs.showText(label + ": ");
        cs.endText();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 12);
        cs.newLineAtOffset(x + 120, y);
        cs.showText(safe(value));
        cs.endText();

        return y - 16;
    }

    private static float writeLine(PDPageContentStream cs, String line, float x, float y) throws IOException {
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 12);
        cs.newLineAtOffset(x, y);
        cs.showText(safe(line));
        cs.endText();
        return y - 14;
    }

    private static String safe(String s) { return s == null ? "-" : s; }
}
