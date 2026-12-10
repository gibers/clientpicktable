package com.hackpicktable.clientpicktable.impl.patronymic;

import org.springframework.stereotype.Service;

import com.hackpicktable.clientpicktable.entities.Patronymic;
import com.hackpicktable.clientpicktable.repositories.PatronymicRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class InsertPatronymicImpl {

	private final PatronymicRepository patronymicRepository;

	public Patronymic selectOrInsertNewPatronymicInDb(String firstName, String lastName, String email) {
		return this.patronymicRepository.findByFirstnameAndNameAndEmail(firstName, lastName, email)
				.stream().findFirst().orElseGet (() -> {
					Patronymic patronymic = Patronymic.builder()
							.firstname(firstName)
							.name(lastName)
							.email(email)
							.build();
					return patronymicRepository.save(patronymic);
				});
	}

}
