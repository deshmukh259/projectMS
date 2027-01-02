package com.pd.boot_order_service.web.exception;

import java.util.function.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
public class Ignore4xxPredicate implements Predicate<Throwable> {
    @Override
    public boolean test(Throwable throwable) {
        if (throwable instanceof HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            return status == 429 || status == 408;
        }
        return true;
    }
}
