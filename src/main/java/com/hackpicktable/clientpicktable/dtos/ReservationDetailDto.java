package com.hackpicktable.clientpicktable.dtos;

public record ReservationDetailDto(ReservationRequestDto requestSendToSupabase,
                                   String responseFromSupabase,
                                   Integer responseStatus,
                                   String publicIP) {
}
