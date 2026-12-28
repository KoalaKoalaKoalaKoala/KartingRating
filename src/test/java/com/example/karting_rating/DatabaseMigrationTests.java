package com.example.karting_rating;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DatabaseMigrationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void baselineMigrationIsApplied() {
		String description = jdbcTemplate.queryForObject("SELECT description FROM schema_info WHERE id = 1",
				String.class);

		assertThat(description).isEqualTo("KartingRating baseline");
	}

}
