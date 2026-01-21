package com.nv.bookingservice.service.impl;
import com.nv.bookingservice.api.view.ReasonConfigView;
import com.nv.bookingservice.model.ReasonConfig;
import com.nv.bookingservice.repositories.ReasonConfigRepository;
import com.nv.bookingservice.service.ReasonConfigService;
import jakarta.annotation.Resource;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class ReasonConfigServiceImpl implements ReasonConfigService {

    @Resource
    private ReasonConfigRepository reasonConfigRepository;

    @Resource
    private ModelMapper modelMapper;

    @Override
    public List<ReasonConfigView> getAll() {
        List<ReasonConfig> reasons = reasonConfigRepository.findAll();
        return reasons.stream() .map(reason -> modelMapper.map(reason, ReasonConfigView.class)) .collect(Collectors.toList());
    }
}
