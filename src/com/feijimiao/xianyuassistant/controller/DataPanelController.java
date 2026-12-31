/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.feijimiao.xianyuassistant.controller;

import com.feijimiao.xianyuassistant.cache.CacheService;
import com.feijimiao.xianyuassistant.common.ResultObject;
import com.feijimiao.xianyuassistant.controller.dto.DataPanelStatsRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.DataPanelTrendRespDTO;
import com.feijimiao.xianyuassistant.controller.dto.SalesRevenueRespDTO;
import com.feijimiao.xianyuassistant.mapper.XianyuAccountMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsAutoReplyRecordMapper;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsOrderMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/data-panel"})
@CrossOrigin(origins={"*"})
public class DataPanelController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DataPanelController.class);
    @Autowired
    private XianyuGoodsOrderMapper orderMapper;
    @Autowired
    private XianyuGoodsAutoReplyRecordMapper replyRecordMapper;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private XianyuAccountMapper accountMapper;
    private static final long CACHE_TTL_MINUTES = 2L;

    @PostMapping(value={"/stats"})
    public ResultObject<DataPanelStatsRespDTO> getDataPanelStats(@RequestBody(required=false) StatsReq req) {
        try {
            DataPanelStatsRespDTO cached;
            Long accountId;
            Long l = accountId = req == null ? null : req.getXianyuAccountId();
            if (!this.accountExistsOrAll(accountId)) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            String date = req != null && req.getDate() != null && !req.getDate().isEmpty() ? req.getDate() : LocalDate.now().minusDays(1L).format(DateTimeFormatter.ISO_LOCAL_DATE);
            boolean isToday = date.equals(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
            String cacheKey = "dataPanelStats:" + this.accountCachePart(accountId) + ":" + date;
            if (!isToday && (cached = this.cacheService.get(cacheKey, DataPanelStatsRespDTO.class)) != null) {
                return ResultObject.success(cached);
            }
            DataPanelStatsRespDTO respDTO = new DataPanelStatsRespDTO();
            respDTO.setOrderCount(this.orderMapper.countOrdersByDate(date, accountId));
            respDTO.setDeliverySuccessCount(this.orderMapper.countDeliverySuccessByDate(date, accountId));
            respDTO.setDeliveryFailCount(this.orderMapper.countDeliveryFailByDate(date, accountId));
            respDTO.setAiReplyCount(this.replyRecordMapper.countAiRepliesByDate(date, accountId));
            respDTO.setHasData(this.orderMapper.countAllOrders(accountId) > 0 || this.replyRecordMapper.countAllReplies(accountId) > 0);
            if (!isToday) {
                this.cacheService.put(cacheKey, respDTO, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u6570\u636e\u9762\u677f\u7edf\u8ba1\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u6570\u636e\u9762\u677f\u7edf\u8ba1\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/trend"})
    public ResultObject<DataPanelTrendRespDTO> getDataPanelTrend(@RequestBody(required=false) TrendReq req) {
        try {
            Long accountId;
            Long l = accountId = req == null ? null : req.getXianyuAccountId();
            if (!this.accountExistsOrAll(accountId)) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            String cacheKey = "dataPanelTrend:" + this.accountCachePart(accountId) + ":" + String.valueOf(LocalDate.now());
            DataPanelTrendRespDTO cached = this.cacheService.get(cacheKey, DataPanelTrendRespDTO.class);
            if (cached != null) {
                return ResultObject.success(cached);
            }
            DataPanelTrendRespDTO respDTO = new DataPanelTrendRespDTO();
            ArrayList<String> dates = new ArrayList<String>();
            ArrayList<Integer> deliverySuccess = new ArrayList<Integer>();
            ArrayList<Integer> deliveryFail = new ArrayList<Integer>();
            ArrayList<Integer> aiReplies = new ArrayList<Integer>();
            LocalDate today = LocalDate.now();
            DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
            for (int i = 7; i >= 1; --i) {
                LocalDate d = today.minusDays(i);
                String dateStr = d.format(fmt);
                dates.add(d.getMonthValue() + "/" + d.getDayOfMonth());
                deliverySuccess.add(this.orderMapper.countDeliverySuccessByDate(dateStr, accountId));
                deliveryFail.add(this.orderMapper.countDeliveryFailByDate(dateStr, accountId));
                aiReplies.add(this.replyRecordMapper.countAiRepliesByDate(dateStr, accountId));
            }
            respDTO.setDates(dates);
            respDTO.setDeliverySuccess(deliverySuccess);
            respDTO.setDeliveryFail(deliveryFail);
            respDTO.setAiReplies(aiReplies);
            this.cacheService.put(cacheKey, respDTO, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u6570\u636e\u9762\u677f\u8d8b\u52bf\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u6570\u636e\u9762\u677f\u8d8b\u52bf\u5931\u8d25: " + e.getMessage());
        }
    }

    @GetMapping(value={"/realtimeRevenue"})
    public ResultObject<Double> getRealtimeRevenue(@RequestParam(value="xianyuAccountId", required=false) Long xianyuAccountId) {
        try {
            if (!this.accountExistsOrAll(xianyuAccountId)) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            double amount = this.round2(this.orderMapper.sumDeliverySuccessAmount(xianyuAccountId));
            return ResultObject.success(amount);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u5b9e\u65f6\u9500\u552e\u989d\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u5b9e\u65f6\u9500\u552e\u989d\u5931\u8d25: " + e.getMessage());
        }
    }

    @PostMapping(value={"/salesRevenue"})
    public ResultObject<SalesRevenueRespDTO> getSalesRevenue(@RequestBody SalesRevenueReq req) {
        try {
            SalesRevenueRespDTO cached;
            LocalDate endDate;
            if (!this.accountExistsOrAll(req.getXianyuAccountId())) {
                return ResultObject.validateFailed("\u95f2\u9c7c\u8d26\u53f7\u4e0d\u5b58\u5728");
            }
            String dimension = req.getDimension() != null ? req.getDimension() : "day";
            String startDateStr = req.getStartDate();
            String endDateStr = req.getEndDate();
            DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
            endDate = endDateStr != null && !endDateStr.isEmpty() ? LocalDate.parse(endDateStr, fmt) : LocalDate.now();
            LocalDate startDate = startDateStr != null && !startDateStr.isEmpty() ? LocalDate.parse(startDateStr, fmt) : endDate.minusDays(9L);
            if (startDate.isAfter(endDate)) {
                return ResultObject.validateFailed("\u5f00\u59cb\u65e5\u671f\u4e0d\u80fd\u665a\u4e8e\u7ed3\u675f\u65e5\u671f");
            }
            if (ChronoUnit.DAYS.between(startDate, endDate) > 366L) {
                return ResultObject.validateFailed("\u65e5\u671f\u8de8\u5ea6\u4e0d\u80fd\u8d85\u8fc7366\u5929");
            }
            boolean isToday = !endDate.isBefore(LocalDate.now());
            String cacheKey = "salesRevenue:" + this.accountCachePart(req.getXianyuAccountId()) + ":" + dimension + ":" + String.valueOf(startDate) + ":" + String.valueOf(endDate);
            if (!isToday && (cached = this.cacheService.get(cacheKey, SalesRevenueRespDTO.class)) != null) {
                log.debug("\u9500\u552e\u989d\u8d8b\u52bf\u547d\u4e2d\u7f13\u5b58: {}", (Object)cacheKey);
                return ResultObject.success(cached);
            }
            SalesRevenueRespDTO respDTO = new SalesRevenueRespDTO();
            ArrayList<String> labels = new ArrayList<String>();
            ArrayList<Double> values = new ArrayList<Double>();
            switch (dimension) {
                case "week": {
                    this.buildWeeklyData(startDate, endDate, labels, values, req.getXianyuAccountId());
                    break;
                }
                case "month": {
                    this.buildMonthlyData(startDate, endDate, labels, values, req.getXianyuAccountId());
                    break;
                }
                case "quarter": {
                    this.buildQuarterlyData(startDate, endDate, labels, values, req.getXianyuAccountId());
                    break;
                }
                default: {
                    this.buildDailyData(startDate, endDate, labels, values, req.getXianyuAccountId());
                }
            }
            respDTO.setLabels(labels);
            respDTO.setValues(values);
            if (!isToday) {
                this.cacheService.put(cacheKey, respDTO, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
            }
            return ResultObject.success(respDTO);
        }
        catch (Exception e) {
            log.error("\u83b7\u53d6\u9500\u552e\u989d\u8d8b\u52bf\u5931\u8d25", (Throwable)e);
            return ResultObject.failed("\u83b7\u53d6\u9500\u552e\u989d\u8d8b\u52bf\u5931\u8d25: " + e.getMessage());
        }
    }

    private void buildDailyData(LocalDate startDate, LocalDate endDate, List<String> labels, List<Double> values, Long accountId) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("M/d");
        LocalDate d = startDate;
        while (!d.isAfter(endDate)) {
            labels.add(d.format(labelFmt));
            values.add(this.round2(this.orderMapper.sumDeliverySuccessAmountByDate(d.format(fmt), accountId)));
            d = d.plusDays(1L);
        }
    }

    private void buildWeeklyData(LocalDate startDate, LocalDate endDate, List<String> labels, List<Double> values, Long accountId) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        LocalDate weekStart = startDate;
        int weekNum = 1;
        while (!weekStart.isAfter(endDate)) {
            LocalDate weekEnd = weekStart.plusDays(6L);
            if (weekEnd.isAfter(endDate)) {
                weekEnd = endDate;
            }
            labels.add("\u7b2c" + weekNum + "\u5468");
            values.add(this.round2(this.orderMapper.sumDeliverySuccessAmountByDateRange(weekStart.format(fmt), weekEnd.format(fmt), accountId)));
            weekStart = weekEnd.plusDays(1L);
            ++weekNum;
        }
    }

    private void buildMonthlyData(LocalDate startDate, LocalDate endDate, List<String> labels, List<Double> values, Long accountId) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        LocalDate monthStart = startDate.withDayOfMonth(1);
        while (!monthStart.isAfter(endDate)) {
            LocalDate monthEnd = monthStart.plusMonths(1L).minusDays(1L);
            if (monthEnd.isAfter(endDate)) {
                monthEnd = endDate;
            }
            LocalDate actualStart = monthStart.isBefore(startDate) ? startDate : monthStart;
            labels.add(monthStart.getYear() + "/" + monthStart.getMonthValue());
            values.add(this.round2(this.orderMapper.sumDeliverySuccessAmountByDateRange(actualStart.format(fmt), monthEnd.format(fmt), accountId)));
            monthStart = monthStart.plusMonths(1L);
        }
    }

    private void buildQuarterlyData(LocalDate startDate, LocalDate endDate, List<String> labels, List<Double> values, Long accountId) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        int startQuarter = (startDate.getMonthValue() - 1) / 3 + 1;
        LocalDate quarterStart = startDate.withMonth((startQuarter - 1) * 3 + 1).withDayOfMonth(1);
        while (!quarterStart.isAfter(endDate)) {
            int quarter = (quarterStart.getMonthValue() - 1) / 3 + 1;
            LocalDate quarterEnd = quarterStart.plusMonths(3L).minusDays(1L);
            if (quarterEnd.isAfter(endDate)) {
                quarterEnd = endDate;
            }
            LocalDate actualStart = quarterStart.isBefore(startDate) ? startDate : quarterStart;
            labels.add(quarterStart.getYear() + "Q" + quarter);
            values.add(this.round2(this.orderMapper.sumDeliverySuccessAmountByDateRange(actualStart.format(fmt), quarterEnd.format(fmt), accountId)));
            quarterStart = quarterStart.plusMonths(3L);
        }
    }

    private double round2(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private boolean accountExistsOrAll(Long accountId) {
        return accountId == null || accountId > 0L && this.accountMapper.selectById(accountId) != null;
    }

    private String accountCachePart(Long accountId) {
        return accountId == null ? "all" : accountId.toString();
    }

    public static class StatsReq {
        private String date;
        private Long xianyuAccountId;

        @Generated
        public StatsReq() {
        }

        @Generated
        public String getDate() {
            return this.date;
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setDate(String date) {
            this.date = date;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof StatsReq)) {
                return false;
            }
            StatsReq other = (StatsReq)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            String this$date = this.getDate();
            String other$date = other.getDate();
            return !(this$date == null ? other$date != null : !this$date.equals(other$date));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof StatsReq;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            String $date = this.getDate();
            result = result * 59 + ($date == null ? 43 : $date.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "DataPanelController.StatsReq(date=" + this.getDate() + ", xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class TrendReq {
        private Long xianyuAccountId;

        @Generated
        public TrendReq() {
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof TrendReq)) {
                return false;
            }
            TrendReq other = (TrendReq)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            return !(this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof TrendReq;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "DataPanelController.TrendReq(xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }

    public static class SalesRevenueReq {
        private String dimension;
        private String startDate;
        private String endDate;
        private Long xianyuAccountId;

        @Generated
        public SalesRevenueReq() {
        }

        @Generated
        public String getDimension() {
            return this.dimension;
        }

        @Generated
        public String getStartDate() {
            return this.startDate;
        }

        @Generated
        public String getEndDate() {
            return this.endDate;
        }

        @Generated
        public Long getXianyuAccountId() {
            return this.xianyuAccountId;
        }

        @Generated
        public void setDimension(String dimension) {
            this.dimension = dimension;
        }

        @Generated
        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        @Generated
        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        @Generated
        public void setXianyuAccountId(Long xianyuAccountId) {
            this.xianyuAccountId = xianyuAccountId;
        }

        @Generated
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof SalesRevenueReq)) {
                return false;
            }
            SalesRevenueReq other = (SalesRevenueReq)o;
            if (!other.canEqual(this)) {
                return false;
            }
            Long this$xianyuAccountId = this.getXianyuAccountId();
            Long other$xianyuAccountId = other.getXianyuAccountId();
            if (this$xianyuAccountId == null ? other$xianyuAccountId != null : !((Object)this$xianyuAccountId).equals(other$xianyuAccountId)) {
                return false;
            }
            String this$dimension = this.getDimension();
            String other$dimension = other.getDimension();
            if (this$dimension == null ? other$dimension != null : !this$dimension.equals(other$dimension)) {
                return false;
            }
            String this$startDate = this.getStartDate();
            String other$startDate = other.getStartDate();
            if (this$startDate == null ? other$startDate != null : !this$startDate.equals(other$startDate)) {
                return false;
            }
            String this$endDate = this.getEndDate();
            String other$endDate = other.getEndDate();
            return !(this$endDate == null ? other$endDate != null : !this$endDate.equals(other$endDate));
        }

        @Generated
        protected boolean canEqual(Object other) {
            return other instanceof SalesRevenueReq;
        }

        @Generated
        public int hashCode() {
            int PRIME = 59;
            int result = 1;
            Long $xianyuAccountId = this.getXianyuAccountId();
            result = result * 59 + ($xianyuAccountId == null ? 43 : ((Object)$xianyuAccountId).hashCode());
            String $dimension = this.getDimension();
            result = result * 59 + ($dimension == null ? 43 : $dimension.hashCode());
            String $startDate = this.getStartDate();
            result = result * 59 + ($startDate == null ? 43 : $startDate.hashCode());
            String $endDate = this.getEndDate();
            result = result * 59 + ($endDate == null ? 43 : $endDate.hashCode());
            return result;
        }

        @Generated
        public String toString() {
            return "DataPanelController.SalesRevenueReq(dimension=" + this.getDimension() + ", startDate=" + this.getStartDate() + ", endDate=" + this.getEndDate() + ", xianyuAccountId=" + this.getXianyuAccountId() + ")";
        }
    }
}

