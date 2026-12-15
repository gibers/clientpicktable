package com.hackpicktable.clientpicktable.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hackpicktable.clientpicktable.dtos.BookATableRequestDto;
import com.hackpicktable.clientpicktable.dtos.LastUsedFirstAndLastName;
import com.hackpicktable.clientpicktable.dtos.PreviousReservationDto;
import com.hackpicktable.clientpicktable.dtos.ReservationDetailDto;
import com.hackpicktable.clientpicktable.dtos.ReservationToSaveDto;
import com.hackpicktable.clientpicktable.dtos.mappers.ReservationToSaveMapper;
import com.hackpicktable.clientpicktable.entities.ReservationResponse;
import com.hackpicktable.clientpicktable.impl.ReservationAddImpl;
import com.hackpicktable.clientpicktable.impl.ReservationToSaveImpl;
import com.hackpicktable.clientpicktable.impl.patronymic.GenerateOrGetPatronymicImpl;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reservation")
@Slf4j
public class ReservationController {

	private final ReservationAddImpl reservationAddImpl;
	private final ReservationToSaveImpl reservationToSaveImpl;
	private final ReservationToSaveMapper reservationToSaveMapper;
	private final GenerateOrGetPatronymicImpl generateOrGetPatronymicImpl;

	@PostMapping(value = "/book/{establishmentName}")
	public ReservationResponse addAReservation(@PathVariable String establishmentName, @RequestBody BookATableRequestDto request) {
		return reservationAddImpl.bookAReservation(establishmentName);
	}

	@PostMapping(value = "/book-all")
	public List<ReservationResponse> bookOneReservationInAllEstablishment() {
		return reservationAddImpl.bookAReservationForAllEstablishment();
	}

	// called by MakeAReservation
	@GetMapping("/nextEstablishment")
	public PreviousReservationDto getNextEstablishmentToBookOn() {
		return reservationAddImpl.getNextEstablishmentToBookOnImpl();
	}

	// called by MakeAReservation
	@GetMapping("/listStartTime/{establishmentName}/{date}")
	public List<LocalTime> getListStartTimeForThatDay(@PathVariable String establishmentName, @PathVariable LocalDate date) {
		return reservationAddImpl.getListStartTimeForThatDayImpl(establishmentName, date);
	}

	// called by MakeAReservation
	@GetMapping("/firstLastName/")
	public @Nullable LastUsedFirstAndLastName getLastUsedFirstLastName() {
		return generateOrGetPatronymicImpl.getLastUsedFirstLastNameImpl();
	}

	// called by MakeAReservation
	@PostMapping("/saveResa")
	public void saveResa(@RequestBody ReservationToSaveDto request) {
		reservationToSaveImpl.saveReservation(request);
	}

	// called by ChatGPT
	@PostMapping("/saveResaDetail")
	public void saveResaDetail(@RequestBody ReservationDetailDto detail) {
		reservationToSaveImpl.saveReservationDetail(detail);
	}

	@GetMapping("/lastResa")
	public @NonNull PreviousReservationDto getLastReservation() {
		return reservationToSaveImpl.getLastReservationImpl();
	}

	@PostMapping(value = "/book-test")
	public List<ReservationResponse> bookTestForPreviousReservation() {
		return Collections.singletonList(reservationAddImpl.bookAReservationByScheduling());
	}

}
