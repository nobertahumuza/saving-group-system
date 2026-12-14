package com.sgms.finance;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class SystemSettingService {
    private final SystemSettingRepository repo;
    public SystemSettingService(SystemSettingRepository repo) { this.repo = repo; }

    public String get(String key, String def) {
        return repo.findByKey(key).map(SystemSetting::getValue).orElse(def);
    }

    public BigDecimal getDecimal(String key, String def) {
        return new BigDecimal(get(key, def));
    }

    public int getInt(String key, int def) {
        return Integer.parseInt(get(key, String.valueOf(def)));
    }

    @Transactional
    public SystemSetting set(String key, String value) {
        SystemSetting s = repo.findByKey(key).orElseGet(SystemSetting::new);
        s.setKey(key);
        s.setValue(value);
        s.setUpdatedAt(Instant.now());
        return repo.save(s);
    }
}
