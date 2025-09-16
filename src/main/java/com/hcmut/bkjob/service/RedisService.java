package com.hcmut.bkjob.service;

import java.util.concurrent.TimeUnit;

public interface RedisService {
    public void setValue(String key, String value, long duration, TimeUnit timeUnit);
    public String getValue(String key);
    public void deleteKey(String key);
    public boolean hasKey(String key);
    public Long increment(String key, long delta);
}
