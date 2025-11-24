package services;

import dao.PaymentDao;
import modules.Payment;

public class PaymentService {
    private final PaymentDao dao = new PaymentDao();

    public int createPayment(Payment p) throws Exception {
        return dao.createPayment(p);
    }

    public void linkPaymentAndConfirmBooking(int bookingId, int paymentId, Integer roomId) throws Exception {
        dao.updateBookingWithPayment(bookingId, paymentId);
        if (roomId != null) {
            dao.markRoomBooked(roomId);
        }
    }
}
