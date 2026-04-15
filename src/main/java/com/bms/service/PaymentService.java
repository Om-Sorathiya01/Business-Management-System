package com.bms.service;

import com.bms.dao.PaymentDAO;
import com.bms.model.Payment;

import java.util.List;

public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    public boolean makePayment(int orderId, int customerId, double amount, String method) {
        if (orderId <= 0)  throw new IllegalArgumentException("Invalid order ID.");
        if (customerId <= 0) throw new IllegalArgumentException("Invalid customer.");
        if (amount <= 0)   throw new IllegalArgumentException("Amount must be greater than 0.");
        if (method == null || method.isBlank())
            throw new IllegalArgumentException("Please select a payment method.");
        if (paymentDAO.isOrderPaid(orderId))
            throw new IllegalArgumentException("This order has already been paid.");
        return paymentDAO.makePayment(orderId, customerId, amount, method);
    }

    public boolean isOrderPaid(int orderId) {
        return paymentDAO.isOrderPaid(orderId);
    }

    public List<Payment> getPaymentsByCustomer(int customerId) {
        return paymentDAO.getPaymentsByCustomer(customerId);
    }

    public List<Payment> getAllPayments() {
        return paymentDAO.getAllPayments();
    }

    public Payment getPaymentByOrder(int orderId) {
        return paymentDAO.getPaymentByOrder(orderId);
    }

    public double getTotalRevenue() {
        return paymentDAO.getTotalRevenue();
    }

    public int getPaidCount() {
        return paymentDAO.getPaidCount();
    }
}