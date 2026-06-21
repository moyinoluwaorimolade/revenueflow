package com.moyin.revenueflow.invoice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.moyin.revenueflow.invoice.entity.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long>{
	
	Optional<Invoice> findByInvoiceNumber(String invoiceNumber);


}
