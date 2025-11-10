package com.xsy.Parameter;


import lombok.Data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Data
public class ParameterConfig {


    @Value("${Param.maxUserLottery}")
    private int MaxUserLottery;

    @Value("${Param.maxIPLottery}")
    private int MaxIPLottery;
    @Value("${Param.timeUnit}")
    private TimeUnit timeUnit;


}
