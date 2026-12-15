package com.hackpicktable.clientpicktable.dtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ReservationRequestDto {
	@JsonProperty("website")
	private String website;

	@JsonProperty("turnstileToken")
	private String turnstileToken;

	@JsonProperty("formElapsedMs")
	private Long formElapsedMs;

	@JsonProperty("slug")
	private String slug;

	@JsonProperty("establishmentId")
	private UUID establishmentId;

	@JsonProperty("customer")
	private Customer customer;

	@JsonProperty("reservation")
	private Reservation reservation;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	@ToString
	public static class Customer {
		@JsonProperty("email")
		private String email;

		@JsonProperty("firstName")
		private String firstName;

		@JsonProperty("lastName")
		private String lastName;

		@JsonProperty("phone")
		private String phone;

		@JsonProperty("marketingConsent")
		private Boolean marketingConsent;

		@JsonProperty("smsConsent")
		private Boolean smsConsent;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	@ToString
	public static class Reservation {
		@JsonProperty("date")
		private LocalDate date;

		@JsonProperty("startTime")
		private LocalTime startTime;

		@JsonProperty("tableId")
		private UUID tableId;

		@JsonProperty("combinedTableId")
		private UUID combinedTableId;

		@JsonProperty("numberOfPeople")
		private Integer numberOfPeople;

		@JsonProperty("numberOfChildren")
		private Integer numberOfChildren;

		@JsonProperty("hasStroller")
		private Boolean hasStroller;

		@JsonProperty("terracePreference")
		private String terracePreference;

		@JsonProperty("zonePreference")
		private List<UUID> zonePreference;

		@JsonProperty("customAnswers")
		private CustomAnswers customAnswers;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Builder
	@ToString
	public static class CustomAnswers {
		@JsonProperty("question")
		private String question;

		@JsonProperty("answers")
		private List<String> answers;
	}
}
