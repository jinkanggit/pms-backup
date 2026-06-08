package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.service.RssDiscoveryService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rss/discovery")
@Api(tags = "RSS订阅源发现")
public class RssDiscoveryController {

    @Resource
    private RssDiscoveryService rssDiscoveryService;

    @PostMapping("/discover")
    @ApiOperation(value = "发现网站的RSS订阅源")
    public JsonResult<List<RssDiscoveryService.FeedCandidate>> discoverFeeds(@RequestParam String url) {
        try {
            List<RssDiscoveryService.FeedCandidate> candidates = rssDiscoveryService.discoverFeeds(url);
            return JsonResult.success(candidates);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }
}
