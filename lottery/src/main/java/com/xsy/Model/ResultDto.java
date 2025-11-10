package com.xsy.Model;

import com.xsy.Model.dto.LotteryModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultDto {

    private String title;
    private Long lotteryId;
    private List<LotteryModel> lotteryModels;
}
