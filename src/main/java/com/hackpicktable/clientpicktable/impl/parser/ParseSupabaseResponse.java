package com.hackpicktable.clientpicktable.impl.parser;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.hackpicktable.clientpicktable.dtos.ReservationResponseDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParseSupabaseResponse {

	private final ObjectMapper objectMapper;
	private record ReservationResponseError(String error, String code) {}

	public ReservationResponseDto parseReservationResponse(String responseFromSupbase, Integer responseStatus) {
		if (responseFromSupbase == null || responseStatus == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Response JSON and HTTP status are required");
		}
		try {
			ReservationResponseDto response;
			try {
				response = objectMapper.readerFor(ReservationResponseDto.class)
						.with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).readValue(responseFromSupbase);
			} catch (UnrecognizedPropertyException exception) {
				ReservationResponseError error = objectMapper.readValue(responseFromSupbase, ReservationResponseError.class);
				return ReservationResponseDto.builder().httpStatus(responseStatus)
						.success(false).errorMessage(error.error()).build();
			}
			if (response == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Response JSON must be an object");
			}
			if (response.getReservation() == null) {
				response.setHttpStatus(400);
				response.setSuccess(false);
			} else {
				response.setHttpStatus(responseStatus);
			}
			return response;
		} catch (JacksonException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid reservation response JSON", exception);
		}
	}

}
