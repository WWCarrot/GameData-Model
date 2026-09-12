package com.gameinsight.game.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class GameQueryRequest {

    @Size(max = 100, message = "keyword must not exceed 100 characters")
    private String keyword;

    @Size(max = 50, message = "genre must not exceed 50 characters")
    private String genre;

    @Size(max = 50, message = "platform must not exceed 50 characters")
    private String platform;

    @Size(max = 50, message = "tag must not exceed 50 characters")
    private String tag;

    @DecimalMin(value = "0.0", message = "priceMin must not be negative")
    private BigDecimal priceMin;

    @DecimalMin(value = "0.0", message = "priceMax must not be negative")
    private BigDecimal priceMax;

    @Min(value = 1, message = "page must be at least 1")
    @Max(value = 100000, message = "page is too large")
    private int page = 1;

    @Min(value = 1, message = "size must be at least 1")
    @Max(value = 100, message = "size must not exceed 100")
    private int size = 20;

    @Pattern(
            regexp = "rating_desc|price_asc|name_asc|release_date_desc",
            message = "sort must be rating_desc, price_asc, name_asc or release_date_desc"
    )
    private String sort = "rating_desc";

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = normalize(keyword);
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = normalize(genre);
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = normalize(platform);
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = normalize(tag);
    }

    public BigDecimal getPriceMin() {
        return priceMin;
    }

    public void setPriceMin(BigDecimal priceMin) {
        this.priceMin = priceMin;
    }

    public BigDecimal getPriceMax() {
        return priceMax;
    }

    public void setPriceMax(BigDecimal priceMax) {
        this.priceMax = priceMax;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = normalize(sort);
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}

