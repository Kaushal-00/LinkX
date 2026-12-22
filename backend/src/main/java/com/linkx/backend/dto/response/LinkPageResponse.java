package com.linkx.backend.dto.response;

import java.util.List;

public record LinkPageResponse(

        List<LinkResponse> content,

        int page,

        int size,

        long totalElements,

        int totalPages,

        boolean first,

        boolean last

) {
}