package fr.acc.api.match;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ScoreRequest(@NotNull @Min(0) Integer score) {
}
