package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.annotation.OperationLogSys;
import com.jinkang.blogservice.annotation.OperationType;
import com.jinkang.blogservice.entity.Notice;
import com.jinkang.blogservice.model.WeatherVO;
import com.jinkang.blogservice.service.WeatherService;
import com.jinkang.blogservice.model.ConsoleTotalStatModel;
import com.jinkang.blogservice.model.StatisticsWordCloudVO;
import com.jinkang.blogservice.service.*;
import com.jinkang.blogservice.service.Impl.CategoryServiceImp;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Api(tags = "控制台统计")
@RestController
@RequestMapping("/control")
public class ControlStatController {

    @Resource
    ArticleService articleService;

    @Resource
    CategoryService categoryService;

    @Resource
    NoticeService noticeService;

    @Resource
    TagService tagService;

    @Resource
    ConsoleStatisticsService consoleStatisticsService;

    @Resource
    WeatherService weatherService;

    /**
     * 总数统计
     */
    @ApiOperation(value = "总数统计")
    @GetMapping("/totalNumber")
    public JsonResult<Object> getTotalNumber() {
        ConsoleTotalStatModel totalList = consoleStatisticsService.getTotalStat();
        return JsonResult.success(totalList);
    }

    /**
     * 近7天文章数量集合
     */
    @ApiOperation(value = "近7天文章数量集合")
    @GetMapping("/articleTotalInLastWeek")
    public JsonResult<Object> getArticleTotalInLastWeek() {
        List<Map<String, Integer>> lineChartData = articleService.getArticleInLastWeek();
        return JsonResult.success(lineChartData);
    }

    /**
     * 近7天文章数量集合
     */
    @ApiOperation(value = "分类占比")
    @GetMapping("/proportionOfCategories")
    public JsonResult<Object> getProportionOfCategories() {
        List<CategoryServiceImp.ProportionOfCategories> lineChartData = categoryService.getProportionOfCategories();
        return JsonResult.success(lineChartData);
    }

    /**
     * 最近五条公告
     */
    @ApiOperation(value = "最近五条公告")
    @GetMapping("/getLastFiveNotice")
    public JsonResult<Object> getLastFiveNotice() {
        List<Notice> result = noticeService.getLastFiveNotice();
        return JsonResult.success(result);
    }

    /**
     * 获取词云数据
     *
     * @return
     */
    @ApiOperation(value = "获取词云数据")
    @GetMapping("/getWordCloud")
    @OperationLogSys(desc = "获取词云数据", operationType = OperationType.SELECT)
    public JsonResult<Object> getWordCloud() {
        List<StatisticsWordCloudVO> wordCloud = tagService.getWordCloud();
        return JsonResult.success(wordCloud);
    }

    @ApiOperation(value = "获取当前天气")
    @GetMapping("/getCurrentWeather")
    public JsonResult<Object> getCurrentWeather() {
        WeatherVO weather = weatherService.getCurrentWeather();
        return JsonResult.success(weather);
    }

}
