package com.demo.ss20_b3.dto;

import java.util.List;

public record OrderSummaryDTO(
        Double total_spent,
        List<String> purchased_items
) {
}
