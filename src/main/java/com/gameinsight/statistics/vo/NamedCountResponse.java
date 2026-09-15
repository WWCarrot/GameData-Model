package com.gameinsight.statistics.vo;

import java.io.Serializable;

public record NamedCountResponse(String name, long count) implements Serializable {
}
