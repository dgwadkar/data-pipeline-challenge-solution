package cloud.celonis.data.pipeline.challenge.orchestrator.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    
    Optional<Job> findById(Long id);
    
    List<Job> findByStatus(JobStatus status);
    
    List<Job> findByClientId(String clientId);
    
    @Query("SELECT j FROM Job j WHERE j.status = :status AND j.clientId = :clientId")
    List<Job> findByStatusAndClientId(@Param("status") JobStatus status, @Param("clientId") String clientId);
    
    @Query("SELECT j FROM Job j WHERE " +
           "(:status IS NULL OR j.status = :status) AND " +
           "(:clientId IS NULL OR j.clientId = :clientId)")
    Page<Job> findByStatusAndClientIdOptional(@Param("status") JobStatus status, 
                                            @Param("clientId") String clientId, 
                                            Pageable pageable);
    
    @Query("SELECT COUNT(j) FROM Job j WHERE j.status = :status")
    long countByStatus(@Param("status") JobStatus status);
}
