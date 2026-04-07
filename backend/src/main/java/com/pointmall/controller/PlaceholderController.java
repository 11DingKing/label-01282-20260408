package com.pointmall.controller;

import com.pointmall.entity.Product;
import com.pointmall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/placeholder")
@RequiredArgsConstructor
public class PlaceholderController {

    private final ProductMapper productMapper;

    private static final String[][] THEMES = {
        {"#FF6B35", "#FF9A5C"},  // 1-电子产品
        {"#4ECDC4", "#7EDDD6"},  // 2-家居用品
        {"#E84393", "#F8A5C2"},  // 3-美妆护肤
        {"#F39C12", "#F7DC6F"},  // 4-食品饮料
        {"#27AE60", "#58D68D"},  // 5-户外出行
        {"#3498DB", "#85C1E9"},  // 6-日用百货
        {"#8E44AD", "#BB8FCE"},
        {"#E74C3C", "#F1948A"},
        {"#1ABC9C", "#76D7C4"},
        {"#D35400", "#E59866"},
    };

    private static final String[] ICONS = {"📱","🏠","💄","🍜","🏕","🧹"};

    private static final int[] SUB_TO_PARENT = new int[30];
    static {
        SUB_TO_PARENT[7]=1; SUB_TO_PARENT[8]=1; SUB_TO_PARENT[9]=1;
        SUB_TO_PARENT[10]=2; SUB_TO_PARENT[11]=2; SUB_TO_PARENT[12]=2;
        SUB_TO_PARENT[13]=3; SUB_TO_PARENT[14]=3; SUB_TO_PARENT[15]=3;
        SUB_TO_PARENT[16]=4; SUB_TO_PARENT[17]=4; SUB_TO_PARENT[18]=4;
        SUB_TO_PARENT[19]=5; SUB_TO_PARENT[20]=5; SUB_TO_PARENT[21]=5;
        SUB_TO_PARENT[22]=6; SUB_TO_PARENT[23]=6; SUB_TO_PARENT[24]=6;
    }

    /** 根据商品ID生成占位图 */
    @GetMapping(value = "/product/{id}", produces = "image/svg+xml;charset=UTF-8")
    public String productImage(@PathVariable Long id) {
        Product p = productMapper.selectById(id);
        String name = (p != null) ? p.getName() : "商品";
        int cid = (p != null && p.getCategoryId() != null) ? p.getCategoryId().intValue() : 0;
        return buildSvg(400, 400, name, cid, (int)(long)id);
    }

    /** 通用占位图（纯ASCII参数，不传中文） */
    @GetMapping(value = "/img/{seed}", produces = "image/svg+xml;charset=UTF-8")
    public String genericImage(@PathVariable int seed,
                               @RequestParam(defaultValue = "0") int cid,
                               @RequestParam(defaultValue = "") String t) {
        String text = t.isEmpty() ? "图片" : t;
        return buildSvg(400, 400, text, cid, seed);
    }

    private String buildSvg(int w, int h, String text, int cid, int seed) {
        int parentId = (cid > 0 && cid < SUB_TO_PARENT.length) ? SUB_TO_PARENT[cid] : 0;
        if (parentId == 0 && cid >= 1 && cid <= 6) parentId = cid;
        int ci = parentId > 0 ? (parentId - 1) % THEMES.length : Math.abs(seed) % THEMES.length;
        String c1 = THEMES[ci][0], c2 = THEMES[ci][1];
        String icon = (parentId > 0 && parentId <= ICONS.length) ? ICONS[parentId - 1] : "\uD83C\uDF81";
        int iconSz = Math.min(w, h) / 3; if (iconSz > 100) iconSz = 100;
        int nameSz = Math.min(w, h) / 8; if (nameSz < 14) nameSz = 14; if (nameSz > 36) nameSz = 36;
        String display = text.length() > 6 ? text.substring(0, 6) + "..." : text;

        return String.format(
            "<svg xmlns='http://www.w3.org/2000/svg' width='%d' height='%d' viewBox='0 0 %d %d'>" +
            "<defs><linearGradient id='g' x1='0%%' y1='0%%' x2='100%%' y2='100%%'>" +
            "<stop offset='0%%' stop-color='%s'/><stop offset='100%%' stop-color='%s'/>" +
            "</linearGradient></defs>" +
            "<rect width='100%%' height='100%%' rx='12' fill='url(#g)'/>" +
            "<text x='50%%' y='38%%' font-size='%d' text-anchor='middle' dominant-baseline='central'>%s</text>" +
            "<text x='50%%' y='66%%' font-family='PingFang SC,Microsoft YaHei,sans-serif' " +
            "font-size='%d' font-weight='600' fill='white' text-anchor='middle' dominant-baseline='central'>%s</text>" +
            "</svg>",
            w, h, w, h, c1, c2, iconSz, icon, nameSz, esc(display));
    }

    private String esc(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("'","&apos;").replace("\"","&quot;");
    }
}
