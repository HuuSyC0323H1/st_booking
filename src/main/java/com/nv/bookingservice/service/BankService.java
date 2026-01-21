package com.nv.bookingservice.service;

import com.nv.bookingservice.api.view.bank.BankView;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BankService {
    Page<BankView> getAll(String keyword, String langCode, Pageable pageable, HttpServletRequest request);
    void sync();


}
