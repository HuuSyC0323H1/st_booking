package com.nv.bookingservice.repositories.nosql;
import com.nv.bookingservice.model.document.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InvoiceRepository extends MongoRepository<Invoice,String> {


    Invoice findByOrderCode(String orderCode);
    Page<Invoice> findByOrderCode (String orderCode,Pageable pageable);



}
