package com.hackpicktable.clientpicktable.impl.patronymic;

import java.text.Normalizer;

import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.hackpicktable.clientpicktable.config.CustomizedProperties;
import com.hackpicktable.clientpicktable.dtos.LastUsedFirstAndLastName;
import com.hackpicktable.clientpicktable.entities.Patronymic;
import com.hackpicktable.clientpicktable.entities.ReservationResponse;
import com.hackpicktable.clientpicktable.repositories.ReservationResponseRepository;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class GenerateOrGetPatronymicImpl {

	private final ReservationResponseRepository reservationResponseRepository;
	private final ChatClient.Builder builder;
	private final CustomizedProperties customizedProperties;

	public @Nonnull LastUsedFirstAndLastName getLastUsedFirstLastNameImpl() {
		if (customizedProperties.forceNewName()) {
			log.debug("We force new name because property forceNewName is true");
			return this.useOpenAIToGenerateFirstLastName();
		}
		LastUsedFirstAndLastName lastUsedFromDB = this.getLastUsedPatronymicFromDB();
		if (lastUsedFromDB != null) {
			log.info("We use the previous patronymic used in table previous_reservation: {}", lastUsedFromDB);
			return lastUsedFromDB;
		}
		return this.useOpenAIToGenerateFirstLastName();
	}

	private @NonNull LastUsedFirstAndLastName useOpenAIToGenerateFirstLastName() {
		ChatClient chatClient = builder.build();
		String response =
				chatClient.prompt("give me a ramdom first name and Last name of French, English, German, Italian, or Arabic origin."
						+ " Don't hesitate do generate name that does not exist, be creative. "
						+ "Return only the first name and last name, separated by a space."
						+ " Don't use these following last names: Rossi, Dubois, Bianchi, Vauclerc"
						+ " Don't use these following first names: Giulia, Maëlle"
						+ " ").call().content();
		log.debug("ChatGPT response: {}", response);
		assert response != null;
		assert response.split(" ").length == 2;
		String firstName = response.split(" ")[0];
		String lastName = response.split(" ")[1];
		String email = generateEmail(firstName, lastName);
		return new LastUsedFirstAndLastName(firstName, lastName, email);
	}

	private static @NonNull String generateEmail(String firstname, String lastname) {
		String firstNameWithoutAccents = Normalizer.normalize(firstname, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "");
		String lastNameWithoutAccents = Normalizer.normalize(lastname, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "");
		//		return firstNameWithoutAccents + '.' + lastNameWithoutAccents + "@gmail.com";
		return firstNameWithoutAccents + '.' + lastNameWithoutAccents + "@outlook.com";
	}

	/**
	 * @return null if the last used patronymic has at least one success reservation, which means that the patronymic is not available anymore.
	 * LastUsedFirstAndLastName if no success reservation found with that patronymic, we will use it again for the next reservation.
	 */
	private @Nullable LastUsedFirstAndLastName getLastUsedPatronymicFromDB() {
		Patronymic patronymic = getLastPatronymicUsed();
		// if no entry in table reservationResponse
		if (patronymic == null) {
			return null;
		}
		boolean existAtLeastOneSuccess =
				this.reservationResponseRepository.existsBySuccessTrueAndPatronymic(patronymic);
		if (existAtLeastOneSuccess) {
			return null;
		}
		// no success reservation found with that patronymic, we will use it again.
		return getLastUsedWithNotSuccess(patronymic);
	}

	private Patronymic getLastPatronymicUsed() {
		ReservationResponse reservationResponse = this.reservationResponseRepository.findFirstByOrderByIdDesc().orElse(null);
		return reservationResponse == null ? null : reservationResponse.getPatronymic();
	}

	private static LastUsedFirstAndLastName getLastUsedWithNotSuccess(Patronymic patronymic) {
		LastUsedFirstAndLastName.LastUsedFirstAndLastNameBuilder builder = LastUsedFirstAndLastName.builder();
		builder.firstName(patronymic.getFirstname());
		builder.lastName(patronymic.getName());
		builder.email(patronymic.getEmail());
		return builder.build();
	}

}
