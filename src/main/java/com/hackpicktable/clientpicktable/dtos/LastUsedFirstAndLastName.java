package com.hackpicktable.clientpicktable.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class LastUsedFirstAndLastName {

	private String firstName;
	private String lastName;
	private String email;

}
