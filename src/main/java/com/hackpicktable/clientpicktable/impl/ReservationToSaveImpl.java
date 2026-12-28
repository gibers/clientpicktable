package com.hackpicktable.clientpicktable.impl;

import static java.util.stream.Collectors.toList;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.ToDoubleFunction;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import com.hackpicktable.clientpicktable.dtos.PreviousReservationDto;
import com.hackpicktable.clientpicktable.dtos.ReservationDetailDto;
import com.hackpicktable.clientpicktable.dtos.ReservationResponseDto;
import com.hackpicktable.clientpicktable.dtos.ReservationToSaveDto;
import com.hackpicktable.clientpicktable.dtos.mappers.PreviousReservationMapper;
import com.hackpicktable.clientpicktable.dtos.mappers.ReservationToSaveMapper;
import com.hackpicktable.clientpicktable.entities.Establishment;
import com.hackpicktable.clientpicktable.entities.Patronymic;
import com.hackpicktable.clientpicktable.entities.PreviousReservation;
import com.hackpicktable.clientpicktable.entities.ReservationResponse;
import com.hackpicktable.clientpicktable.impl.parser.ParseSupabaseResponse;
import com.hackpicktable.clientpicktable.impl.patronymic.InsertPatronymicImpl;
import com.hackpicktable.clientpicktable.repositories.EstablishmentRepository;
import com.hackpicktable.clientpicktable.repositories.PreviousReservationRepository;
import com.hackpicktable.clientpicktable.repositories.ReservationResponseRepository;

import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.MultiGauge;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.TimeGauge;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationToSaveImpl {

	private final EstablishmentRepository establishmentRepository;
	private final ReservationResponseRepository reservationResponseRepository;
	private final PreviousReservationRepository previousReservationRepository;
	private final PreviousReservationMapper previousReservationMapper;
	private final MeterRegistry registry;
	private final InsertPatronymicImpl insertPatronymicImpl;
	private final ParseSupabaseResponse parseSupabaseResponse;
	private final ReservationToSaveMapper reservationToSaveMapper;

	public void saveReservationDetail(ReservationDetailDto detail) {
		ReservationResponseDto response = parseSupabaseResponse.parseReservationResponse(
				detail.responseFromSupabase(), detail.responseStatus());
		ReservationToSaveDto dto = reservationToSaveMapper.toDto(
				detail.requestSendToSupabase(), response, detail.publicIP());
		this.saveReservation(dto);
	}

	@Transactional
	public void saveReservation(ReservationToSaveDto reservationToSaveDto) {
		// 1. save customer data:
		Patronymic patronymicSaved = insertPatronymicImpl.selectOrInsertNewPatronymicInDb(
				reservationToSaveDto.getFirstName(), reservationToSaveDto.getLastName(), reservationToSaveDto.getEmail());
		// 2. save reservation data:
		insertNewReservationResponseInDb(reservationToSaveDto, patronymicSaved);
		// 3. update previous_reservation
		updatePreviousReservation(reservationToSaveDto);
	}

	private void updatePreviousReservation(ReservationToSaveDto reservationToSaveDto) {
		checkMatchBetweenPreviousReservationAndNewReservation(reservationToSaveDto.getEstablishmentId() );
		var previousReservation = getPreviousReservationOrThrow();
		previousReservation.setPreviousHttpStatus(reservationToSaveDto.getHttpStatus());
		previousReservation.setSuccess(reservationToSaveDto.getSuccess());
		previousReservationRepository.save(previousReservation);
	}

	private void checkMatchBetweenPreviousReservationAndNewReservation(UUID establishmentId) {
		var previousReservation = getPreviousReservationOrThrow();
		if (previousReservation.getEstablishmentId().equals(establishmentId)) {
			return; // match between previous reservation and new reservation, it is ok.
		}
		Establishment establishmentToSave = this.establishmentRepository.findById(establishmentId).orElseThrow();
		log.error("Previous reservation: {} does not match with the establishment_id you are trying to save: {}",
				previousReservation.getEstablishment().getSlug(), establishmentToSave.getSlug());
		throw new IllegalArgumentException("Previous reservation does not match with the establishment_id from reservationToSaveDto");
	}

	/**
	 * Returns the single entry expected in the previous_reservation table.
	 * On the first application launch,
	 * {@link com.hackpicktable.clientpicktable.controllers.ReservationController#getNextEstablishmentToBookOn()}
	 * creates this entry. It must therefore be called before
	 * {@link com.hackpicktable.clientpicktable.controllers.ReservationController#saveResa(ReservationToSaveDto)}.
	 *
	 * @return the previous reservation
	 * @throws IllegalStateException if the table does not contain exactly one entry
	 */
	private @NonNull PreviousReservation getPreviousReservationOrThrow() {
		if (this.previousReservationRepository.findAll().size() != 1) {
			throw new IllegalStateException("we should have exactly one entry in table previous_reservation");
		}
		return this.previousReservationRepository.findAll().getFirst();
	}

	private void insertNewReservationResponseInDb(ReservationToSaveDto reservationToSaveDto, Patronymic patronymicSaved) {
		Establishment establishment = this.establishmentRepository.findById(reservationToSaveDto.getEstablishmentId()).orElseThrow();
		ReservationResponse build = ReservationResponse.builder()
				.reservationId(reservationToSaveDto.getReservationId())
				.establishment(establishment)
				.patronymic(patronymicSaved)
				.tischId(reservationToSaveDto.getTischId())
				.date(reservationToSaveDto.getDateReservation())
				.startTime(reservationToSaveDto.getStartTime())
				.numberOfPeople(reservationToSaveDto.getNumberOfGuests())
				.success(reservationToSaveDto.getSuccess())
				.httpStatus(reservationToSaveDto.getHttpStatus())
				.publicIp(reservationToSaveDto.getPublicIP())
				.errorMessage(reservationToSaveDto.getErrorMessage())
				.build();
		this.reservationResponseRepository.save(build);
	}

	private ToDoubleFunction<List<String>> gaugeFunction = List::size;
	private final ToDoubleFunction<PreviousReservation> gaugeFunction1 = previousReservation -> previousReservation.getListStartTime().size();

	@Timed
	public @NonNull PreviousReservationDto getLastReservationImpl() {
		//		CompositeMeterRegistry compositeMeterRegistry = new CompositeMeterRegistry();
		//		compositeMeterRegistry.add(registry);
		//		Counter counter = Metrics.counter("reservation.last", "last reservation", "last reservation");
		//
		//		registry.config().namingConvention(NamingConvention.camelCase);
		//		registry.config().commonTags("stack", "prod", "region", "us-east-1");
		//
		//		ValueResolver valueResolver = parameter -> "Value from myCustomTagValueResolver [" + parameter + "]";
		//		ValueExpressionResolver valueExpressionResolver = new CustomValueExpressionResolver();

		List<Object> objects = Collections.emptyList();
		List<String> l1 = registry.gauge("reservation.last", new ArrayList<>(), gaugeFunction);

		PreviousReservation previousReservation = this.previousReservationRepository.findAll().stream().findFirst().orElseThrow();

		List<LocalTime> listStartTime = previousReservation.getListStartTime();
		PreviousReservation l2 = registry.gauge("reservation.last1", previousReservation, gaugeFunction1);

		TimeGauge timeGauge = TimeGauge.builder("toto1", new AtomicInteger(200), TimeUnit.MILLISECONDS,
				AtomicInteger::get).register(registry);

		MultiGauge statuses = MultiGauge.builder("statuses")
				.tag("job", "dirty")
				.description("The number of widgets in various statuses")
				.baseUnit("widgets")
				.register(registry);

		Map<String, Integer> map = new HashMap<>();
		statuses.register(
				map.entrySet().stream()
						.map(entry -> MultiGauge.Row.of(Tags.of("status", entry.getKey()), entry.getValue()))
						.collect(toList()),
				true);

		return this.previousReservationMapper.toDto(previousReservation);
	}

}
