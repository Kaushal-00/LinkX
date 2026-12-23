package com.linkx.backend.dto.response;

import java.time.LocalDate;

public record DailyClickResponse(

        LocalDate date,

        long clicks

) {
}