package com.jinkang.blogservice.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Api(tags = "控制台统计")
@RestController
@RequestMapping("/control")
public class ControlStatController {

    @Resource
    ArticleService articleService;

    @Resource
    CategoryService categoryService;

    @Resource
    TagService tagService;

    @Resource
    ConsoleStatisticsService consoleStatisticsService;

    @Resource
    WeatherService weatherService;

    @Resource
    EntityManager entityManager;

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
     * 获取词云数据
     *
     * @return
     */
    @ApiOperation(value = "获取词云数据")
    @GetMapping("/getWordCloud")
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

    @ApiOperation(value = "事务完成趋势")
    @GetMapping("/trend/events")
    public JsonResult<Object> getEventTrend(@RequestParam(defaultValue = "30") Integer days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");

        // 按日统计新增、完成、逾期
        String sql = "SELECT DATE(create_time) as d, " +
                "COUNT(*) as created, " +
                "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) as completed, " +
                "SUM(CASE WHEN status = 'OVERDUE' THEN 1 ELSE 0 END) as overdue " +
                "FROM person_event WHERE is_deleted = 0 AND DATE(create_time) BETWEEN :start AND :end " +
                "GROUP BY DATE(create_time) ORDER BY d";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("start", startDate);
        query.setParameter("end", endDate);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        Map<String, Map<String, Number>> dataMap = new HashMap<>();
        for (Object[] row : rows) {
            String dateKey = ((java.sql.Date) row[0]).toLocalDate().format(fmt);
            Map<String, Number> val = new HashMap<>();
            val.put("created", ((Number) row[1]).intValue());
            val.put("completed", ((Number) row[2]).intValue());
            val.put("overdue", ((Number) row[3]).intValue());
            dataMap.put(dateKey, val);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = startDate.plusDays(i);
            String dateKey = d.format(fmt);
            Map<String, Object> item = new HashMap<>();
            item.put("date", dateKey);
            Map<String, Number> val = dataMap.getOrDefault(dateKey, Map.of("created", 0, "completed", 0, "overdue", 0));
            item.put("created", val.get("created"));
            item.put("completed", val.get("completed"));
            item.put("overdue", val.get("overdue"));
            result.add(item);
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "文章发布趋势")
    @GetMapping("/trend/articles")
    public JsonResult<Object> getArticleTrend(@RequestParam(defaultValue = "30") Integer days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");

        String sql = "SELECT DATE(create_time) as d, " +
                "COUNT(*) as published, " +
                "COALESCE(SUM(views), 0) as views " +
                "FROM person_article WHERE DATE(create_time) BETWEEN :start AND :end " +
                "GROUP BY DATE(create_time) ORDER BY d";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("start", startDate);
        query.setParameter("end", endDate);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        Map<String, Map<String, Number>> dataMap = new HashMap<>();
        for (Object[] row : rows) {
            String dateKey = ((java.sql.Date) row[0]).toLocalDate().format(fmt);
            Map<String, Number> val = new HashMap<>();
            val.put("published", ((Number) row[1]).intValue());
            val.put("views", ((Number) row[2]).longValue());
            dataMap.put(dateKey, val);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = startDate.plusDays(i);
            String dateKey = d.format(fmt);
            Map<String, Object> item = new HashMap<>();
            item.put("date", dateKey);
            Map<String, Number> val = dataMap.getOrDefault(dateKey, Map.of("published", 0, "views", 0L));
            item.put("published", val.get("published"));
            item.put("views", val.get("views"));
            result.add(item);
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "导出统计数据Excel")
    @GetMapping("/export/excel")
    public void exportExcel(@RequestParam(defaultValue = "all") String type, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=statistics_" + LocalDate.now() + ".xlsx");

        try (Workbook workbook = new XSSFWorkbook()) {
            // 事务统计Sheet
            if ("all".equals(type) || "events".equals(type)) {
                Sheet sheet = workbook.createSheet("事务统计");
                Row header = sheet.createRow(0);
                String[] headers = {"日期", "新增事务", "完成事务", "逾期事务"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = header.createCell(i);
                    cell.setCellValue(headers[i]);
                    CellStyle style = workbook.createCellStyle();
                    Font font = workbook.createFont();
                    font.setBold(true);
                    style.setFont(font);
                    cell.setCellStyle(style);
                }
                String sql = "SELECT DATE(create_time), COUNT(*), " +
                        "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END), " +
                        "SUM(CASE WHEN status = 'OVERDUE' THEN 1 ELSE 0 END) " +
                        "FROM person_event WHERE is_deleted = 0 GROUP BY DATE(create_time) ORDER BY DATE(create_time) DESC LIMIT 90";
                Query query = entityManager.createNativeQuery(sql);
                @SuppressWarnings("unchecked")
                List<Object[]> rows = query.getResultList();
                int rowIdx = 1;
                for (Object[] row : rows) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(row[0].toString());
                    r.createCell(1).setCellValue(((Number) row[1]).intValue());
                    r.createCell(2).setCellValue(((Number) row[2]).intValue());
                    r.createCell(3).setCellValue(((Number) row[3]).intValue());
                }
                for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            }

            // 文章统计Sheet
            if ("all".equals(type) || "articles".equals(type)) {
                Sheet sheet = workbook.createSheet("文章统计");
                Row header = sheet.createRow(0);
                String[] headers = {"日期", "发布数量", "总阅读量"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = header.createCell(i);
                    cell.setCellValue(headers[i]);
                    CellStyle style = workbook.createCellStyle();
                    Font font = workbook.createFont();
                    font.setBold(true);
                    style.setFont(font);
                    cell.setCellStyle(style);
                }
                String sql = "SELECT DATE(create_time), COUNT(*), COALESCE(SUM(views), 0) " +
                        "FROM person_article GROUP BY DATE(create_time) ORDER BY DATE(create_time) DESC LIMIT 90";
                Query query = entityManager.createNativeQuery(sql);
                @SuppressWarnings("unchecked")
                List<Object[]> rows = query.getResultList();
                int rowIdx = 1;
                for (Object[] row : rows) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(row[0].toString());
                    r.createCell(1).setCellValue(((Number) row[1]).intValue());
                    r.createCell(2).setCellValue(((Number) row[2]).longValue());
                }
                for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            }

            workbook.write(response.getOutputStream());
        }
    }

}
