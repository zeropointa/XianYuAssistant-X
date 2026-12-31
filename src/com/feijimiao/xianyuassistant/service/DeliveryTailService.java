package com.feijimiao.xianyuassistant.service;

import com.feijimiao.xianyuassistant.entity.XianyuGoodsInfo;
import com.feijimiao.xianyuassistant.mapper.XianyuGoodsInfoMapper;
import com.feijimiao.xianyuassistant.service.bo.SaveSettingReqBO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 自动发货「收货小尾巴」：在所有自动发货内容末尾追加可配置的尾巴文案。
 * 支持全局默认尾巴 + 按商品标题关键词匹配的分组尾巴（不同品类用不同文案）。
 * 配置存放在 xianyu_sys_setting：auto_delivery_tail_default / auto_delivery_tail_groups。
 */
@Service
public class DeliveryTailService {
    private static final Logger log = LoggerFactory.getLogger(DeliveryTailService.class);
    public static final String KEY_DEFAULT = "auto_delivery_tail_default";
    public static final String KEY_GROUPS = "auto_delivery_tail_groups";
    public static final String DEFAULT_TAIL =
            "--感谢购买 链接永久有效 如遇失效或其他问题看到就会回复 请耐心等待能力范围内的问题都会解答 如需更新联系一下即可 拍下支持永久更新及补发\n"
            + "没有百度网盘也支持邮箱或提供网页下载链接\n"
            + "店内买三送一 多买多送 关注享粉丝价 打包购买更优惠";

    @Autowired
    private SysSettingService sysSettingService;
    @Autowired(required = false)
    private XianyuGoodsInfoMapper goodsInfoMapper;

    private final Gson gson = new Gson();

    /* ---------------- 配置读写 ---------------- */

    public Map<String, Object> getSettings() {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        String raw = this.sysSettingService.getSettingValue(KEY_DEFAULT);
        out.put("defaultTail", raw == null ? DEFAULT_TAIL : raw);
        out.put("configured", raw != null);
        out.put("groups", this.parseGroups(this.sysSettingService.getSettingValue(KEY_GROUPS)));
        return out;
    }

    public Map<String, Object> saveSettings(String defaultTail, List<Map<String, Object>> groups) {
        if (defaultTail != null) {
            this.saveSetting(KEY_DEFAULT, defaultTail, "自动发货默认收货小尾巴（末尾追加）");
        }
        if (groups != null) {
            List<Map<String, Object>> cleaned = new ArrayList<Map<String, Object>>();
            for (Map<String, Object> g : groups) {
                if (g == null) continue;
                String name = this.str(g.get("name")).trim();
                String keywords = this.str(g.get("keywords")).trim();
                String tail = this.str(g.get("tail"));
                if (name.isEmpty() && keywords.isEmpty() && tail.trim().isEmpty()) continue;
                Map<String, Object> c = new LinkedHashMap<String, Object>();
                c.put("name", name);
                c.put("keywords", keywords);
                c.put("tail", tail);
                cleaned.add(c);
            }
            this.saveSetting(KEY_GROUPS, this.gson.toJson(cleaned), "自动发货小尾巴分组（按商品标题关键词匹配）");
        }
        return this.getSettings();
    }

    private void saveSetting(String key, String value, String desc) {
        SaveSettingReqBO req = new SaveSettingReqBO();
        req.setSettingKey(key);
        req.setSettingValue(value == null ? "" : value);
        req.setSettingDesc(desc);
        this.sysSettingService.saveSetting(req);
    }

    private List<Map<String, Object>> parseGroups(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<Map<String, Object>>();
        }
        try {
            Type type = new TypeToken<List<Map<String, Object>>>() {}.getType();
            List<Map<String, Object>> list = this.gson.fromJson(json, type);
            return list == null ? new ArrayList<Map<String, Object>>() : list;
        } catch (Exception e) {
            log.warn("[DeliveryTail] 解析分组配置失败: {}", e.getMessage());
            return new ArrayList<Map<String, Object>>();
        }
    }

    private String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    /* ---------------- 尾巴解析 ---------------- */

    /**
     * 解析该商品应使用的尾巴。
     * 返回空串表示不追加尾巴（分组被显式配置为空尾巴时）；未配置任何设置时使用内置默认尾巴。
     */
    public String resolveTail(Long accountId, String xyGoodsId, String goodsTitleHint) {
        String title = goodsTitleHint;
        if (title == null || title.trim().isEmpty()) {
            title = this.lookupTitle(accountId, xyGoodsId);
        }
        List<Map<String, Object>> groups = this.parseGroups(this.sysSettingService.getSettingValue(KEY_GROUPS));
        if (title != null && !title.trim().isEmpty() && !groups.isEmpty()) {
            for (Map<String, Object> g : groups) {
                if (g == null) continue;
                String kws = this.str(g.get("keywords"));
                if (kws.trim().isEmpty()) continue;
                for (String kw : kws.split("[,，、;；\\n\\r]+")) {
                    String k = kw.trim();
                    if (k.isEmpty()) continue;
                    if (title.toLowerCase(Locale.ROOT).contains(k.toLowerCase(Locale.ROOT))) {
                        return this.str(g.get("tail"));
                    }
                }
            }
        }
        String raw = this.sysSettingService.getSettingValue(KEY_DEFAULT);
        if (raw == null) {
            return DEFAULT_TAIL;
        }
        return raw;
    }

    /** 把尾巴追加到发货内容末尾；content 为空或尾巴为空时原样返回。已包含相同尾巴时不重复追加。 */
    public String applyTail(String content, Long accountId, String xyGoodsId, String goodsTitleHint) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        String tail = this.resolveTail(accountId, xyGoodsId, goodsTitleHint);
        if (tail == null) {
            tail = "";
        }
        tail = tail.trim();
        if (tail.isEmpty()) {
            return content;
        }
        if (content.trim().endsWith(tail)) {
            return content;
        }
        if (content.endsWith("\n")) {
            return content + tail;
        }
        return content + "\n" + tail;
    }

    private String lookupTitle(Long accountId, String xyGoodsId) {
        if (this.goodsInfoMapper == null || xyGoodsId == null || xyGoodsId.trim().isEmpty()) {
            return null;
        }
        try {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<XianyuGoodsInfo> w =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<XianyuGoodsInfo>();
            w.eq(XianyuGoodsInfo::getXyGoodId, xyGoodsId.trim());
            if (accountId != null) {
                w.eq(XianyuGoodsInfo::getXianyuAccountId, accountId);
            }
            w.last("limit 1");
            XianyuGoodsInfo goods = this.goodsInfoMapper.selectOne(w);
            return goods != null ? goods.getTitle() : null;
        } catch (Exception e) {
            log.warn("[DeliveryTail] 查询商品标题失败: xyGoodsId={}, err={}", xyGoodsId, e.getMessage());
            return null;
        }
    }
}
