package iterative_reflection.mvp.identity.internal.repository;

import iterative_reflection.mvp.identity.internal.domain.UserEntity;
import iterative_reflection.mvp.identity.Role;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

	Optional<UserEntity> findByEmail(String email);

	Page<UserEntity> findByRoleOrderByIdDesc(Role role, Pageable pageable);

	@org.springframework.data.jpa.repository.Query("""
			select u.id from UserEntity u where u.role = iterative_reflection.mvp.identity.Role.STUDENT
			  and u.active = true and u.demo = false
			  and (cast(:from as timestamp) is null or u.createdAt >= :from)
			  and (cast(:to as timestamp) is null or u.createdAt < :to)""")
	java.util.Set<Long> pilotStudentIds(@org.springframework.data.repository.query.Param("from") java.time.Instant from,
			@org.springframework.data.repository.query.Param("to") java.time.Instant to);

	@org.springframework.data.jpa.repository.Query("""
			select u from UserEntity u where u.role = iterative_reflection.mvp.identity.Role.STUDENT
			  and (:q = '' or lower(u.displayName) like concat('%', :q, '%') escape '\\'
			       or lower(u.email) like concat('%', :q, '%') escape '\\')
			order by u.id desc""")
	Page<UserEntity> searchStudents(@org.springframework.data.repository.query.Param("q") String lowerQ,
			Pageable pageable);

	@org.springframework.data.jpa.repository.Query("""
			select u.id from UserEntity u where u.role = iterative_reflection.mvp.identity.Role.STUDENT
			  and u.status = iterative_reflection.mvp.identity.StudentStatus.PENDING_DELETION
			  and u.purgeAt <= :now order by u.id""")
	java.util.List<Long> purgeableStudentIds(@org.springframework.data.repository.query.Param("now") java.time.Instant now);

	boolean existsByEmail(String email);

}
