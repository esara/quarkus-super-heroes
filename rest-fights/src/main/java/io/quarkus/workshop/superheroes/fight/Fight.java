package io.quarkus.workshop.superheroes.fight;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * JPA entity class for a Fight. Re-used in the API layer
 */
@Entity
@Schema(description = "Each fight has a winner, a loser, and a location")
public class Fight {
	@Id
	@GeneratedValue
	private Long id;
	@NotNull
	public Instant fightDate;

	@NotEmpty
	public String winnerName;

	@NotNull
	public Integer winnerLevel;

	@NotEmpty
	@Column(columnDefinition = "text")
	public String winnerPowers;

	@NotEmpty
	@Column(columnDefinition = "text")
	public String winnerPicture;

	@NotEmpty
	public String loserName;

	@NotNull
	public Integer loserLevel;

	@NotEmpty
	@Column(columnDefinition = "text")
	public String loserPowers;

	@NotEmpty
	@Column(columnDefinition = "text")
	public String loserPicture;

	@NotEmpty
	public String winnerTeam;

	@NotEmpty
	public String loserTeam;

	@Embedded
	public FightLocation location = new FightLocation();

	@JsonSerialize(using = ToStringSerializer.class)
	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

  @Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Fight fight = (Fight) o;
		return Objects.equals(this.id, fight.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.id);
	}

	@Override
	public String toString() {
		return "Fight{" +
			"fightDate=" + this.fightDate +
			", id=" + this.id +
			", winnerName='" + this.winnerName + '\'' +
			", winnerLevel=" + this.winnerLevel +
      ", winnerPowers='" + this.winnerPowers + '\'' +
			", winnerPicture='" + this.winnerPicture + '\'' +
			", loserName='" + this.loserName + '\'' +
			", loserLevel=" + this.loserLevel +
      ", loserPowers='" + this.loserPowers + '\'' +
			", loserPicture='" + this.loserPicture + '\'' +
			", winnerTeam='" + this.winnerTeam + '\'' +
			", loserTeam='" + this.loserTeam + '\'' +
			", location=" + this.location +
			'}';
	}
}
