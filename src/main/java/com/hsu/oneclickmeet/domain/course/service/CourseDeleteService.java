package com.hsu.oneclickmeet.domain.course.service;

import com.hsu.oneclickmeet.domain.activity.entity.ActivityType;
import com.hsu.oneclickmeet.domain.activity.service.ActivityEvent;
import com.hsu.oneclickmeet.domain.activity.service.ActivityRecorder;
import com.hsu.oneclickmeet.domain.course.exception.CourseErrorCode;
import com.hsu.oneclickmeet.domain.course.repository.CourseLibraryRepository;
import com.hsu.oneclickmeet.domain.course.repository.CourseRepository;
import com.hsu.oneclickmeet.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseDeleteService {

	private final CourseRepository courseRepository;
	private final CourseLibraryRepository courseLibraryRepository;
	private final ActivityRecorder activityRecorder;

	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void delete(long memberId, long courseId) {
		courseRepository.findOwnedCourseForUpdate(memberId, courseId)
				.orElseThrow(() -> new BusinessException(CourseErrorCode.NOT_FOUND));
		// Close personal access through its ownership links. Retention of course and memo data is separate.
		if (courseLibraryRepository.deleteOwnedLinks(memberId, courseId) == 0) {
			throw new BusinessException(CourseErrorCode.NOT_FOUND);
		}
		activityRecorder.record(new ActivityEvent(memberId, null, ActivityType.COURSE_DELETED,
				"COURSE", courseId, "개인 보관함에서 코스를 삭제했어요"));
	}
}
