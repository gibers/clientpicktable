package com.hackpicktable.clientpicktable.impl.secondlevel;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hackpicktable.clientpicktable.entities.PreviousReservation;
import com.hackpicktable.clientpicktable.entities.jsonobjects.ParamReservationState;
import com.hackpicktable.clientpicktable.repositories.PreviousReservationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshStartTimeInPreviousReservation {

	private final ListStartTimeSlotForThatDate listStartTimeSlotForThatDate;
	private final PreviousReservationRepository previousReservationRepository;

	public PreviousReservation refreshStartTime(PreviousReservation previousReservation) {
		// if we have just created the previous_reservation.
		if (previousReservation.getUpdatedAt() == null)
			return previousReservation;
		// if we updated the previous_reservation today.
		LocalDate updatedAt = previousReservation.getUpdatedAt().toLocalDate();
		if (updatedAt.isEqual(LocalDate.now()))
			return previousReservation;

		List<LocalTime> listStartTimeSortedForTomorrow = this.listStartTimeSlotForThatDate.getListStartTimeSorted(
						previousReservation.getEstablishment(), LocalDate.now().plusDays(1));

		previousReservation.setListStartTime(listStartTimeSortedForTomorrow);
		previousReservation.setParamReservationState(new ParamReservationState(0, 0));
		return this.previousReservationRepository.save(previousReservation);
	}

}
