package com.hackpicktable.clientpicktable.dtos.mappers;

import org.springframework.stereotype.Component;

import com.hackpicktable.clientpicktable.dtos.ReservationRequestDto;
import com.hackpicktable.clientpicktable.dtos.ReservationResponseDto;
import com.hackpicktable.clientpicktable.dtos.ReservationToSaveDto;

@Component
public class ReservationToSaveMapper {

    public ReservationToSaveDto toDto(ReservationRequestDto request, ReservationResponseDto response, String publicIP) {
        var customer = request.getCustomer();
        var reservation = request.getReservation();
        var responseReservation = response.getReservation();
        return ReservationToSaveDto.builder()
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .publicIP(publicIP)
                .establishmentId(request.getEstablishmentId())
                .dateReservation(reservation.getDate())
                .startTime(reservation.getStartTime())
                .tischId(reservation.getTableId() != null ? reservation.getTableId() : reservation.getCombinedTableId())
                .numberOfGuests(reservation.getNumberOfPeople())
                .success(response.getSuccess())
                .httpStatus(response.getHttpStatus())
                .errorMessage(response.getErrorMessage())
                .reservationId(responseReservation == null ? null : responseReservation.getIdReservation())
                .build();
    }
}
