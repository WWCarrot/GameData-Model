package com.gameinsight.game.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Game {

    private Long id;
    private String gameCode;
    private String name;
    private Long genreId;
    private String genreName;
    private BigDecimal price;
    private BigDecimal rating;
    private int goodReviewPercent;
    private int mediumReviewPercent;
    private int poorReviewPercent;
    private LocalDate releaseDate;
    private String developer;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGameCode() {
        return gameCode;
    }

    public void setGameCode(String gameCode) {
        this.gameCode = gameCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getGenreId() {
        return genreId;
    }

    public void setGenreId(Long genreId) {
        this.genreId = genreId;
    }

    public String getGenreName() {
        return genreName;
    }

    public void setGenreName(String genreName) {
        this.genreName = genreName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public int getGoodReviewPercent() {
        return goodReviewPercent;
    }

    public void setGoodReviewPercent(int goodReviewPercent) {
        this.goodReviewPercent = goodReviewPercent;
    }

    public int getMediumReviewPercent() {
        return mediumReviewPercent;
    }

    public void setMediumReviewPercent(int mediumReviewPercent) {
        this.mediumReviewPercent = mediumReviewPercent;
    }

    public int getPoorReviewPercent() {
        return poorReviewPercent;
    }

    public void setPoorReviewPercent(int poorReviewPercent) {
        this.poorReviewPercent = poorReviewPercent;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

