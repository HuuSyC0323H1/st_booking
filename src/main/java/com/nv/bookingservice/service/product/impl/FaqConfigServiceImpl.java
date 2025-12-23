package com.nv.bookingservice.service.product.impl;

import com.nv.bookingservice.api.view.product.FaqConfigActiveView;
import com.nv.bookingservice.model.product.FaqConfig;
import com.nv.bookingservice.repositories.product.FaqConfigRepository;
import com.nv.bookingservice.service.product.FaqConfigService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FaqConfigServiceImpl implements FaqConfigService {

    @Resource
    private FaqConfigRepository faqConfigRepository;
    @Resource
    private ModelMapper modelMapper;

    @Override
    public List<FaqConfigActiveView> getFagActive(String langCode, HttpServletRequest header) {
        List<FaqConfig> faqConfigs = faqConfigRepository.findFaqConfigByIsActiveOrderByDisplayOrderAsc(1);

        Map<Long, List<FaqConfig>> faqConfigMap = faqConfigs.stream().filter(faqConfig -> faqConfig.getParentId() != null)
                .collect(Collectors.groupingBy(FaqConfig::getParentId));
        faqConfigs = faqConfigs.stream().filter(faqConfig -> faqConfig.getParentId() == null).toList();

        return faqConfigs.stream()
                .map(parent -> buildFaqTree(parent, faqConfigMap))
                .toList();
    }

    private FaqConfigActiveView buildFaqTree(
            FaqConfig faq,
            Map<Long, List<FaqConfig>> faqConfigMap
    ) {
        FaqConfigActiveView view = modelMapper.map(faq, FaqConfigActiveView.class);

        List<FaqConfig> childrenEntity =
                faqConfigMap.getOrDefault(faq.getId(), List.of());

        List<FaqConfigActiveView> childrenView = childrenEntity.stream()
                .map(child -> buildFaqTree(child, faqConfigMap))
                .toList();

        view.setChildren(childrenView);
        return view;
    }

}
