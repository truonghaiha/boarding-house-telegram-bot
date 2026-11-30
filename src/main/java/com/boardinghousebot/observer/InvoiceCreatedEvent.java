package com.boardinghousebot.observer;

import com.boardinghousebot.domain.invoice.Invoice;

/**
 * Mang hóa đơn vừa tạo đến bộ xử lý thông báo.
 */
public class InvoiceCreatedEvent {
    private final Invoice invoice;

    public InvoiceCreatedEvent(Invoice invoice) {
        this.invoice = invoice;
    }

    public Invoice getInvoice() {
        return invoice;
    }
}
