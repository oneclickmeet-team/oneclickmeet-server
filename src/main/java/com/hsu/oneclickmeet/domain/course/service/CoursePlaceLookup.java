package com.hsu.oneclickmeet.domain.course.service;

import java.util.Optional;

@FunctionalInterface
public interface CoursePlaceLookup {
	/** Resolves the original place ID only when the member may use it. */
	Optional<Place> findPlace(long memberId, long placeId);

	default Optional<String> findPlaceName(long memberId, long placeId) {
		return findPlace(memberId, placeId).map(Place::name);
	}

	record Place(String name, String provider, String providerPlaceId, String address, double latitude, double longitude) {
	}
}
