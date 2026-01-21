package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.CartView;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.api.view.bank.BankView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import com.nv.bookingservice.model.Bank;
import com.nv.bookingservice.repositories.BankRepository;
import com.nv.bookingservice.service.BankService;
import com.nv.bookingservice.service.vntrip.ExecuteRequestService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings({"unchecked"})
public class BankServiceImpl implements BankService {

    @Resource
    private BankRepository bankRepository;
    @Resource
    private ApplicationConfig applicationConfig;
    @Resource
    private  ExecuteRequestService executeRequestService;

    @Resource
    private ModelMapper modelMapper;

    private static final String BANK_URL = "/external-api/bank/viet-qr";

    @Override
    public Page<BankView> getAll(String keyword, String langCode, Pageable pageable, HttpServletRequest request) {
        try {
            if (keyword == null) {
                Page<Bank> banks = bankRepository.findAll(pageable);
                return banks.map(bank -> modelMapper.map(bank, BankView.class));
            }
            Page<Bank> banks = bankRepository.findByCode(keyword, pageable);
            return banks.map(bank -> modelMapper.map(bank, BankView.class));

        } catch (Exception e){
            throw new NVException(ErrorCode.ERROR_GET_BANK);
        }

    }


    @Override
    public void sync() {
        try {
            ResponseEntity<ResponseObject> response = executeRequestService
                    .executeGetRequest(applicationConfig.getInternalUrl() + BANK_URL,
                            null, ResponseObject.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                return;
            }

            ResponseObject body = response.getBody();
            if (body == null || body.getData() == null) {
                return;
            }

            List<Map<String, Object>> data = (List<Map<String, Object>>) body.getData();

            if (data.isEmpty()) {
                return;
            }

            Map<Long, Bank> bankMap = bankRepository.findAll().stream()
                    .collect(
                            Collectors.toMap(Bank::getMappingValue, Function.identity())
                    );

            List<Bank> bankList = new ArrayList<>();

            for (Map<String, Object> item : data) {

                Long bankId = ((Number) item.get("id")).longValue();
                Bank bank = bankMap.get(bankId);

                if (bank == null) {
                    bank = Bank.builder()
                            .mappingValue(bankId)
                            .code((String) item.get("code"))
                            .shortName((String) item.get("short_name"))
                            .name((String) item.get("name"))
                            .logo((String) item.get("logo"))
                            .bin((String) item.get("bin"))
                            .swiftCode((String) item.get("swift_code"))
                            .build();
                }

                bank.setCode((String) item.get("code"));
                bank.setShortName((String) item.get("short_name"));
                bank.setName((String) item.get("name"));
                bank.setLogo((String) item.get("logo"));
                bank.setBin((String) item.get("bin"));
                bank.setSwiftCode((String) item.get("swift_code"));

                bankList.add(bank);
            }

            bankRepository.saveAll(bankList);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
